package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.io.*

class ProtocolTest {
    @Test fun roundTripReadsSeparateFramesWithoutConsumingTheNext() {
        val bytes = ByteArrayOutputStream()
        Protocol.write(bytes, Message("select", cell = 4)); Protocol.write(bytes, Message("ping"))
        val input = ByteArrayInputStream(bytes.toByteArray())
        assertEquals(4, Protocol.read(input).cell); assertEquals("ping", Protocol.read(input).type)
    }
    @Test fun rejectsMalformedChatHistoryInsteadOfDisplayingUntrustedText() {
        fun read(message: Message): Message {
            val encoded = ByteArrayOutputStream()
            Protocol.write(encoded, message)
            return Protocol.read(ByteArrayInputStream(encoded.toByteArray()))
        }
        val correct = ChatLine("valid", HOST, "Good game!", 1234L)
        assertEquals(correct, read(Message("chat", line = correct)).line)
        for (invalid in listOf(
            correct.copy(player = "intruder"),
            correct.copy(text = "Arbitrary text"),
            correct.copy(text = " Good game! "),
            correct.copy(text = "untrusted" + 0.toChar() + "text"),
            correct.copy(text = "x".repeat(ChatRules.MAX_LENGTH + 1)),
            correct.copy(atMs = -1L),
            correct.copy(id = "")
        )) {
            assertThrows(IOException::class.java) { read(Message("welcome", lines = listOf(invalid))) }
            assertThrows(IOException::class.java) { read(Message("chat", line = invalid)) }
        }
        assertThrows(IOException::class.java) {
            read(Message("welcome", lines = List(ChatRules.HISTORY_LIMIT + 1) { correct.copy(id = "m$" + it) }))
        }
    }

    @Test fun acceptsOnlyExactApprovedChatRequests() {
        fun read(text: String): Message {
            val encoded = ByteArrayOutputStream()
            Protocol.write(encoded, Message("chat", text = text))
            return Protocol.read(ByteArrayInputStream(encoded.toByteArray()))
        }
        for (phrase in QuickChat.phrases) assertEquals(phrase, read(phrase).text)
        for (invalid in listOf("Hello there", " Yes", "yes", "", "Yes\n")) {
            assertThrows(IOException::class.java) { read(invalid) }
        }
    }

    @Test fun emoteCatalogRoundTripsAndRejectsUnknownIds() {
        fun read(message: Message): Message {
            val encoded = ByteArrayOutputStream()
            Protocol.write(encoded, message)
            return Protocol.read(ByteArrayInputStream(encoded.toByteArray()))
        }
        assertEquals(12, GridMatesEmote.entries.size)
        assertEquals(12, GridMatesEmote.entries.map { it.id }.toSet().size)
        for (emote in GridMatesEmote.entries) {
            assertEquals(emote, GridMatesEmote.fromWire(emote.wireValue))
            assertEquals(emote.wireValue, read(Message("chat", text = emote.wireValue)).text)
            val line = ChatLine("reaction", HOST, emote.wireValue, 1234L)
            assertEquals(line, read(Message("chat", line = line)).line)
            assertEquals(listOf(line), read(Message("welcome", lines = listOf(line))).lines)
        }
        for (invalid in listOf("emote:unknown", "emote:Happy", "emote:happy ", "😊", "emote:")) {
            assertNull(GridMatesEmote.fromWire(invalid))
            assertThrows(IOException::class.java) { read(Message("chat", text = invalid)) }
            val line = ChatLine("reaction", HOST, invalid, 1234L)
            assertThrows(IOException::class.java) { read(Message("chat", line = line)) }
            assertThrows(IOException::class.java) { read(Message("welcome", lines = listOf(line))) }
        }
    }

    @Test fun companionExpansionPreservesVersionElevenAndOriginalWireCatalog() {
        assertEquals(11, WIRE_PROTOCOL_VERSION)
        val original = listOf("happy", "approve", "disapprove", "appreciation", "thinking",
            "celebration", "oops", "greeting", "confused", "applause", "break", "ready")
        assertEquals(original.toSet(), GridMatesEmote.entries.map { it.id }.toSet())
        for (portrait in listOf("woodland_fox", "woodland_owl", "ocean_octopus", "garden_honeybee", "farm_cow")) {
            for (id in original) {
                val appearance = Appearance(portrait = portrait)
                val hello = Message("hello", version = 11, appearance = appearance)
                val encoded = ByteArrayOutputStream()
                Protocol.write(encoded, hello)
                Protocol.write(encoded, Message("chat", version = 11, text = "emote:$id"))
                val input = ByteArrayInputStream(encoded.toByteArray())
                assertEquals(appearance, Protocol.read(input).appearance)
                val chat = Protocol.read(input)
                assertEquals(11, chat.version)
                assertEquals("emote:$id", chat.text)
                assertEquals(id, GridMatesEmote.fromWire(chat.text)?.id)
            }
        }
        assertEquals(650L, ChatRules.MIN_INTERVAL_MS)
        assertEquals(30, ChatRules.HISTORY_LIMIT)
    }

    @Test fun rejectsNegativeOversizedTruncatedAndMalformedFrames() {
        for (length in listOf(-1, 0, 131073)) {
            val bytes = ByteArrayOutputStream().also { DataOutputStream(it).writeInt(length) }
            assertThrows(IOException::class.java) { Protocol.read(ByteArrayInputStream(bytes.toByteArray())) }
        }
        val truncated = ByteArrayOutputStream().also { DataOutputStream(it).apply { writeInt(5); writeByte(1) } }
        assertThrows(IOException::class.java) { Protocol.read(ByteArrayInputStream(truncated.toByteArray())) }
        val malformed = ByteArrayOutputStream().also { DataOutputStream(it).apply { writeInt(1); writeByte(123) } }
        assertThrows(IOException::class.java) { Protocol.read(ByteArrayInputStream(malformed.toByteArray())) }
    }

    @Test fun rejectsMalformedUtf8RatherThanReplacingBytesInsideValidJson() {
        val payload = """{"type":"hello","name":"X"}""".encodeToByteArray()
        val index = payload.indexOf('X'.code.toByte())
        assertTrue(index >= 0)
        payload[index] = 0xff.toByte()
        val frame = ByteArrayOutputStream().also {
            DataOutputStream(it).apply { writeInt(payload.size); write(payload) }
        }
        assertThrows(IOException::class.java) {
            Protocol.read(ByteArrayInputStream(frame.toByteArray()))
        }
        val valid = ByteArrayOutputStream()
        Protocol.write(valid, Message("hello", name = "Puzzle 😊"))
        assertEquals("Puzzle 😊", Protocol.read(ByteArrayInputStream(valid.toByteArray())).name)
    }
}
