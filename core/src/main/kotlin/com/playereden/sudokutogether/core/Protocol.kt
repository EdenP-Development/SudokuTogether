package com.playereden.sudokutogether.core

import kotlinx.serialization.Serializable
import java.io.InputStream
import java.io.OutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.Socket
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.ThreadFactory
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

const val WIRE_PROTOCOL_VERSION = 11

@Serializable data class RoomStatus(val hostActive: Boolean = true, val guestActive: Boolean = false, val reserved: Boolean = false) {
    val paused: Boolean get() = !hostActive || (reserved && !guestActive)
}
@Serializable data class PartnerPing(val sessionId: String, val epoch: String, val cell: Int) {
    fun matches(snapshot: Snapshot): Boolean = snapshot.mode == COOP && !snapshot.completed &&
        sessionId == snapshot.sessionId && epoch == snapshot.epoch && cell in 0..80
    companion object { const val DISPLAY_MS = 4000L; const val MIN_INTERVAL_MS = 1500L }
}
@Serializable data class Message(
    val type: String, val version: Int = WIRE_PROTOCOL_VERSION, val code: String = "", val name: String = "", val token: String? = null,
    val snapshot: Snapshot? = null, val status: RoomStatus? = null, val operation: Operation? = null,
    val outcome: Outcome? = null, val cell: Int = -1, val active: Boolean = true, val text: String = "",
    val appearance: Appearance = Appearance(), val line: ChatLine? = null, val lines: List<ChatLine> = emptyList(), val partnerPing: PartnerPing? = null
)
data class HostEvent(val snapshot: Snapshot, val status: RoomStatus, val partnerCell: Int = -1, val outcome: Outcome? = null, val error: String? = null, val chat: ChatLine? = null, val partnerPing: PartnerPing? = null, val peerProfile: MultiplayerProfileSummary? = null, val profileReceived: Boolean = false, val peerConnected: Boolean = false)
data class ClientEvent(val snapshot: Snapshot? = null, val status: RoomStatus? = null, val token: String? = null, val selected: Int? = null, val outcome: Outcome? = null, val disconnected: Boolean = false, val message: String? = null,
    val chat: ChatLine? = null, val history: List<ChatLine>? = null, val partnerPing: PartnerPing? = null, val peerProfile: MultiplayerProfileSummary? = null, val profileReceived: Boolean = false)
/** Opt-in capability in existing hello/welcome text; v11 peers ignore this field there. */
internal object ProfileExchange {
    const val CAPABILITY = "profile-summary-v1"
    private val json = Json { encodeDefaults = true }
    fun message(summary: MultiplayerProfileSummary?): Message {
        require(summary == null || summary.isValid())
        return Message("profile_summary", text = json.encodeToString(summary))
    }
    fun decode(message: Message): MultiplayerProfileSummary? {
        if (message.type != "profile_summary" || message.text.length > 1024)
            throw IOException("Invalid profile summary")
        return try {
            json.decodeFromString<MultiplayerProfileSummary?>(message.text).also {
                if (it != null && !it.isValid()) throw IOException("Invalid profile summary")
            }
        } catch (e: Exception) { throw IOException("Invalid profile summary", e) }
    }
}
/** Explicit, versioned capability advertisements within the existing handshake text.
 * Unknown advertisements do not enable new behavior. Older peers remain supported.
 */
internal object RoomCapabilities {
    // The hello cell field is unused by historical v11 hosts. Preserve their exact profile text.
    const val HELLO_GIFT_MARKER = -2
    const val GIFT_APPEARANCE = "gift-appearance-v1"
    const val CURRENT = ProfileExchange.CAPABILITY + "," + GIFT_APPEARANCE
    // Keep the original gift marker for Beta 4.1; hello.active was unused by v11 hosts.
    // New peers opt in using active=false only in the hello frame.
    const val EXPANDED = CURRENT + ",content-v1"
    fun supportsContent(text: String) = text == EXPANDED
    fun supportsGuestContent(hello: Message) = hello.type == "hello" && hello.text == ProfileExchange.CAPABILITY && hello.cell == HELLO_GIFT_MARKER && !hello.active
    fun summary(summary: MultiplayerProfileSummary?, content: Boolean) = if (content) summary else summary?.copy(cosmetics = summary.cosmetics.coerceAtMost(91))

    fun supportsProfile(text: String): Boolean =
        text == ProfileExchange.CAPABILITY || text == CURRENT || text == EXPANDED

    fun supportsGifts(text: String): Boolean = text == CURRENT || text == EXPANDED

    fun supportsGuestGifts(hello: Message): Boolean = hello.type == "hello" &&
        hello.text == ProfileExchange.CAPABILITY && hello.cell == HELLO_GIFT_MARKER

    fun replyTo(hello: Message): String = when {
        supportsGuestContent(hello) -> EXPANDED
        supportsGuestGifts(hello) -> CURRENT
        supportsProfile(hello.text) -> ProfileExchange.CAPABILITY
        else -> ""
    }

    // Daily emblems retain their established room fallback, even on new clients.
    fun appearance(look: Appearance, giftCapable: Boolean, content: Boolean = false): Appearance =
        if (content) look.copy(emblem = if (Cosmetics.dailyEmblems.any { it.id == look.emblem }) "tile" else look.emblem)
        else if (!giftCapable) Cosmetics.roomAppearance(look)
        else Cosmetics.legacyPortrait(look.copy(emblem = if (Cosmetics.dailyEmblems.any { it.id == look.emblem }) "tile" else look.emblem))

    fun snapshot(snapshot: Snapshot, giftCapable: Boolean, content: Boolean = false): Snapshot = snapshot.copy(
        hostName = if (content) snapshot.hostName else NameCollection.legacyRoomName(snapshot.hostName),
        guestName = snapshot.guestName?.let { if (content) it else NameCollection.legacyRoomName(it) },
        hostAppearance = appearance(snapshot.hostAppearance, giftCapable, content),
        guestAppearance = appearance(snapshot.guestAppearance, giftCapable, content)
    )
}

object Protocol {
    private val json = Json { encodeDefaults = true }
    fun read(input: InputStream): Message {
        try {
            val data = DataInputStream(input); val size = data.readInt()
            if (size !in 1..131072) throw IOException("Invalid message size")
            val bytes = ByteArray(size); data.readFully(bytes)
            return json.decodeFromString<Message>(bytes.decodeToString(throwOnInvalidSequence = true)).also {
                fun validLine(line: ChatLine): Boolean =
                    line.id.length in 1..128 && line.player in listOf(HOST, GUEST) &&
                        line.atMs > 0 && line.text.isNotBlank() &&
                        line.text.length <= ChatRules.MAX_LENGTH &&
                        QuickChat.isPreset(line.text)
                val marker = it.partnerPing
                if ((it.type == "partner_ping") != (marker != null) ||
                    (marker != null && (marker.sessionId.length !in 1..128 || marker.epoch.length !in 1..128 || marker.cell !in 0..80))) throw IOException("Invalid partner marker")
                if (it.type.length !in 1..24 || it.name.length > 100 || it.code.length > 32 ||
                    (it.token?.length ?: 0) > 128 || it.text.length > 1024 ||
                    (it.type == "chat" && it.line == null && !QuickChat.isPreset(it.text)) ||
                    it.lines.size > ChatRules.HISTORY_LIMIT || !Cosmetics.valid(it.appearance) ||
                    (it.line != null && !validLine(it.line)) || it.lines.any { line -> !validLine(line) }
                ) throw IOException("Invalid message")
            }
        } catch (e: IOException) { throw e } catch (e: Exception) { throw IOException("Unreadable game message", e) }
    }
    fun write(output: OutputStream, message: Message) {
        val bytes = json.encodeToString(message).toByteArray(Charsets.UTF_8)
        if (bytes.size !in 1..131072) throw IOException("Game message is too large")
        DataOutputStream(output).apply { writeInt(bytes.size); write(bytes); flush() }
    }
}

internal fun threads(name: String) = ThreadFactory { runnable -> Thread(runnable, name).apply { isDaemon = true } }
internal class Link(val socket: Socket, private val failed: (Link) -> Unit) : AutoCloseable {
    @Volatile var lastRead = System.nanoTime()
    private val writer = ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, ArrayBlockingQueue(32), threads("sudoku-output"))
    fun send(message: Message) {
        try { writer.execute { try { Protocol.write(socket.getOutputStream(), message) } catch (_: Exception) { failed(this) } } }
        catch (_: java.util.concurrent.RejectedExecutionException) { failed(this) }
    }
    override fun close() { runCatching { socket.close() }; writer.shutdownNow() }
}
