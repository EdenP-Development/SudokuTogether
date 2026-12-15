package com.playereden.sudokutogether.core

import java.net.Socket
import java.net.ServerSocket
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.junit.Assert.*
import org.junit.Test

class V1ContentSocketTest {
    private val hostName = "Stargazing Orbit Astronaut"
    private val guestName = "Adventurous Cloverfield Duck"
    private val astronaut = Appearance(portrait = "space_astronaut")
    private val duck = Appearance(portrait = "farm_duck")
    private val expandedSummary = MultiplayerProfileSummary(0, 0, 0, 0, 0, 0, 0, 107)
    private fun game() = GameSession.create(fixture(), hostName = hostName, requireCode = false)
    private fun <T> await(queue: LinkedBlockingQueue<T>, predicate: (T) -> Boolean): T {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (System.nanoTime() < deadline) {
            val event = queue.poll(100, TimeUnit.MILLISECONDS) ?: continue
            if (predicate(event)) return event
        }
        throw AssertionError("Expected event did not arrive")
    }

    @Test fun expandedPeersExchangeNamesPortraitsAndFullProfile() {
        val events = LinkedBlockingQueue<ClientEvent>()
        val hosts = LinkedBlockingQueue<HostEvent>()
        HostServer(game(), hosts::offer).use { host ->
            host.setHostAppearance(astronaut)
            host.configureProfileSummary(expandedSummary)
            GuestClient(listener = events::offer).use { guest ->
                guest.connect("127.0.0.1", host.start(), "", guestName, appearance = duck, profileSummary = expandedSummary)
                val initial = await(events) { it.token != null }.snapshot!!
                assertEquals(hostName, initial.hostName)
                assertEquals(astronaut, initial.hostAppearance)
                assertEquals(expandedSummary, await(events) { it.profileReceived }.peerProfile)
                val updated = await(events) { it.snapshot?.guestName == guestName && it.snapshot?.guestAppearance == duck }.snapshot!!
                assertEquals(guestName, updated.guestName)
                assertEquals(duck, updated.guestAppearance)
                assertEquals(expandedSummary, await(hosts) { it.profileReceived }.peerProfile)
                assertEquals(guestName, host.session.snapshot().guestName)
            }
        }
    }

    @Test fun oldGiftGuestReceivesSafeNamesPortraitsAndSummary() {
        HostServer(game()).use { host ->
            host.setHostAppearance(astronaut)
            host.configureProfileSummary(expandedSummary)
            Socket("127.0.0.1", host.start()).use { socket ->
                socket.soTimeout = 5000
                Protocol.write(socket.getOutputStream(), Message("hello", name = "Lucky Otter",
                    text = ProfileExchange.CAPABILITY, cell = RoomCapabilities.HELLO_GIFT_MARKER))
                val welcome = Protocol.read(socket.getInputStream())
                assertEquals(RoomCapabilities.CURRENT, welcome.text)
                assertEquals("Friendly Fox", welcome.snapshot!!.hostName)
                assertEquals("woodland_fox", welcome.snapshot!!.hostAppearance.portrait)
                assertEquals(91, ProfileExchange.decode(Protocol.read(socket.getInputStream()))!!.cosmetics)
                assertEquals(hostName, host.session.snapshot().hostName)
                assertEquals(astronaut, host.session.snapshot().hostAppearance)
            }
        }
    }

    @Test fun expandedGuestPreservesOldGiftHandshakeAndDoesNotSendExpandedName() {
        val frames = LinkedBlockingQueue<Message>()
        val session = GameSession.create(fixture(), hostName = "Happy Bear", requireCode = false)
        val identity = session.admitCanonicalGuest("Friendly Fox")
        val gift = Appearance(portrait = "gift_pigeon_friend")
        ServerSocket(0).use { server ->
            val worker = thread(isDaemon = true) {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    val hello = Protocol.read(socket.getInputStream())
                    frames.offer(hello)
                    // Simulate the exact older host gift-capability predicate.
                    val gifts = hello.text == ProfileExchange.CAPABILITY && hello.cell == -2
                    Protocol.write(socket.getOutputStream(), Message("welcome", snapshot = session.snapshotForGuest(),
                        status = RoomStatus(true, true, true), token = identity.token,
                        text = if (gifts) RoomCapabilities.CURRENT else ProfileExchange.CAPABILITY))
                    frames.offer(Protocol.read(socket.getInputStream()))
                    frames.offer(Protocol.read(socket.getInputStream()))
                }
            }
            GuestClient().use { guest ->
                guest.connect("127.0.0.1", server.localPort, "", guestName, appearance = gift, profileSummary = expandedSummary)
                val hello = await(frames) { true }
                assertEquals("Friendly Fox", hello.name)
                assertEquals(-2, hello.cell)
                assertEquals(91, ProfileExchange.decode(await(frames) { true })!!.cosmetics)
                val style = await(frames) { true }
                assertEquals("style", style.type)
                assertEquals(gift, style.appearance)
            }
            worker.join(5000)
        }
    }
}
