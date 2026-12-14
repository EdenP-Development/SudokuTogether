package com.playereden.sudokutogether.core

import java.net.Socket
import java.net.ServerSocket
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.junit.Assert.*
import org.junit.Test

class ProfileExchangeSocketTest {
    private val summary = requireNotNull(MultiplayerProfileSummary.from(LocalPlayerData(), true))
    private fun game() = GameSession.create(fixture(), hostName = "Happy Bear", requireCode = false)
    private fun <T> await(queue: LinkedBlockingQueue<T>, predicate: (T) -> Boolean): T {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (System.nanoTime() < deadline) {
            val event = queue.poll(100, TimeUnit.MILLISECONDS) ?: continue
            if (predicate(event)) return event
        }
        throw AssertionError("Expected event did not arrive")
    }

    @Test fun mutuallyCapablePeersExchangeAfterAdmissionAndClearOnDisconnect() {
        val hosts = LinkedBlockingQueue<HostEvent>()
        val guests = LinkedBlockingQueue<ClientEvent>()
        HostServer(game(), hosts::offer).use { host ->
            host.configureProfileSummary(summary)
            val port = host.start()
            GuestClient(listener = guests::offer).use { guest ->
                guest.connect("127.0.0.1", port, "", "Lucky Otter", profileSummary = summary)
                assertNotNull(await(guests) { it.snapshot != null }.token)
                assertEquals(summary, await(guests) { it.profileReceived }.peerProfile)
                val received = await(hosts) { it.profileReceived }
                assertEquals(summary, received.peerProfile)
                assertTrue(received.peerConnected)
                guest.setForeground(false)
                assertTrue(await(hosts) { !it.status.guestActive }.peerConnected)
            }
            assertFalse(await(hosts) { !it.peerConnected }.peerConnected)
        }
    }

    @Test fun legacyGuestDoesNotReceiveNewMessage() {
        HostServer(game()).use { host ->
            host.configureProfileSummary(summary)
            Socket("127.0.0.1", host.start()).use { socket ->
                socket.soTimeout = 5000
                Protocol.write(socket.getOutputStream(), Message("hello", name = "Lucky Otter"))
                val welcome = Protocol.read(socket.getInputStream())
                assertEquals("welcome", welcome.type)
                assertEquals("", welcome.text)
                assertEquals("ping", Protocol.read(socket.getInputStream()).type)
            }
        }
    }

    @Test fun legacyHostDoesNotReceiveProfileFrame() {
        val frames = LinkedBlockingQueue<Message>()
        val session = game()
        val identity = session.admitCanonicalGuest("Lucky Otter")
        ServerSocket(0).use { server ->
            val worker = thread(isDaemon = true) {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    frames.offer(Protocol.read(socket.getInputStream()))
                    Protocol.write(socket.getOutputStream(), Message("welcome",
                        snapshot = session.snapshotForGuest(), status = RoomStatus(true, true, true), token = identity.token))
                    Protocol.write(socket.getOutputStream(), Message("ping"))
                    frames.offer(Protocol.read(socket.getInputStream()))
                }
            }
            GuestClient().use { guest ->
                guest.connect("127.0.0.1", server.localPort, "", "Lucky Otter", profileSummary = summary)
                assertEquals("hello", await(frames) { true }.type)
                assertEquals("pong", await(frames) { true }.type)
            }
            worker.join(5000)
        }
    }

    @Test fun malformedOrDuplicateSummaryDisconnectsWithoutPublishingInvalidData() {
        for (duplicate in listOf(false, true)) {
            val events = LinkedBlockingQueue<HostEvent>()
            HostServer(game(), events::offer).use { host ->
                Socket("127.0.0.1", host.start()).use { socket ->
                    socket.soTimeout = 5000
                    Protocol.write(socket.getOutputStream(), Message("hello", name = "Lucky Otter", text = ProfileExchange.CAPABILITY))
                    assertEquals("welcome", Protocol.read(socket.getInputStream()).type)
                    assertEquals("profile_summary", Protocol.read(socket.getInputStream()).type)
                    if (duplicate) {
                        Protocol.write(socket.getOutputStream(), ProfileExchange.message(summary))
                        assertEquals(summary, await(events) { it.profileReceived }.peerProfile)
                    } else await(events) { it.peerConnected }
                    Protocol.write(socket.getOutputStream(), if (duplicate) ProfileExchange.message(summary)
                        else Message("profile_summary", text = "{invalid"))
                    assertFalse(await(events) { !it.peerConnected && it.status.reserved }.peerConnected)
                    assertFalse(events.any { it.profileReceived })
                }
            }
        }
    }
    @Test fun giftCapablePeersExchangeActualStylesAndProfiles() {
        val hosts = LinkedBlockingQueue<HostEvent>()
        val guests = LinkedBlockingQueue<ClientEvent>()
        val pigeon = Appearance(portrait = "gift_pigeon_friend")
        val heart = Appearance(emblem = "gift_cozy_heart")
        HostServer(game(), hosts::offer).use { host ->
            host.setHostAppearance(pigeon)
            host.configureProfileSummary(summary)
            GuestClient(listener = guests::offer).use { guest ->
                guest.connect("127.0.0.1", host.start(), "", "Lucky Otter",
                    appearance = heart, profileSummary = summary)
                assertEquals(pigeon, await(guests) { it.token != null }.snapshot!!.hostAppearance)
                assertEquals(summary, await(guests) { it.profileReceived }.peerProfile)
                assertEquals(heart, await(hosts) { it.snapshot.guestAppearance == heart }.snapshot.guestAppearance)
                assertEquals(heart, await(guests) { it.snapshot?.guestAppearance == heart }.snapshot!!.guestAppearance)
                guest.changeAppearance(pigeon)
                assertEquals(pigeon, await(guests) { it.snapshot?.guestAppearance == pigeon }.snapshot!!.guestAppearance)
                host.setHostAppearance(heart)
                assertEquals(heart, await(guests) { it.snapshot?.hostAppearance == heart }.snapshot!!.hostAppearance)
            }
        }
    }

    @Test fun legacyGuestReceivesFallbackAndReconnectNegotiatesAgain() {
        val hosts = LinkedBlockingQueue<HostEvent>()
        val pigeon = Appearance(portrait = "gift_pigeon_friend")
        val heart = Appearance(emblem = "gift_cozy_heart")
        HostServer(game(), hosts::offer).use { host ->
            host.setHostAppearance(pigeon)
            val port = host.start()
            val token = Socket("127.0.0.1", port).use { socket ->
                socket.soTimeout = 5000
                Protocol.write(socket.getOutputStream(), Message("hello", name = "Lucky Otter",
                    text = ProfileExchange.CAPABILITY))
                val welcome = Protocol.read(socket.getInputStream())
                assertEquals(ProfileExchange.CAPABILITY, welcome.text)
                assertEquals(Cosmetics.roomAppearance(pigeon), welcome.snapshot!!.hostAppearance)
                assertEquals("profile_summary", Protocol.read(socket.getInputStream()).type)
                host.setHostAppearance(heart)
                var message = Protocol.read(socket.getInputStream())
                while (message.type == "ping") {
                    Protocol.write(socket.getOutputStream(), Message("pong"))
                    message = Protocol.read(socket.getInputStream())
                }
                assertEquals("state", message.type)
                assertEquals(Cosmetics.roomAppearance(heart), message.snapshot!!.hostAppearance)
                assertEquals(heart, host.session.snapshot().hostAppearance)
                requireNotNull(welcome.token)
            }
            await(hosts) { !it.peerConnected && it.status.reserved }
            val guests = LinkedBlockingQueue<ClientEvent>()
            GuestClient(listener = guests::offer).use { guest ->
                guest.connect("127.0.0.1", port, "", "Lucky Otter", resumeToken = token, appearance = pigeon)
                assertEquals(heart, await(guests) { it.token != null }.snapshot!!.hostAppearance)
                assertEquals(pigeon, await(guests) { it.snapshot?.guestAppearance == pigeon }.snapshot!!.guestAppearance)
            }
        }
    }

    @Test fun legacyHostReceivesOnlyCompatibleGiftStyles() {
        val frames = LinkedBlockingQueue<Message>()
        val session = game()
        val identity = session.admitCanonicalGuest("Lucky Otter")
        val pigeon = Appearance(portrait = "gift_pigeon_friend")
        val heart = Appearance(emblem = "gift_cozy_heart")
        ServerSocket(0).use { server ->
            val worker = thread(isDaemon = true) {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    frames.offer(Protocol.read(socket.getInputStream()))
                    Protocol.write(socket.getOutputStream(), Message("welcome",
                        snapshot = session.snapshotForGuest(), status = RoomStatus(true, true, true), token = identity.token))
                    frames.offer(Protocol.read(socket.getInputStream()))
                }
            }
            GuestClient().use { guest ->
                guest.connect("127.0.0.1", server.localPort, "", "Lucky Otter", appearance = pigeon)
                val hello = await(frames) { true }
                assertEquals("hello", hello.type)
                assertEquals(Cosmetics.roomAppearance(pigeon), hello.appearance)
                guest.changeAppearance(heart)
                val style = await(frames) { true }
                assertEquals("style", style.type)
                assertEquals(Cosmetics.roomAppearance(heart), style.appearance)
            }
            worker.join(5000)
        }
    }
    @Test fun historicalProfileHostStillExchangesSummaryWithUpdatedGiftGuest() {
        val frames = LinkedBlockingQueue<Message>()
        val guests = LinkedBlockingQueue<ClientEvent>()
        val session = game()
        val identity = session.admitCanonicalGuest("Lucky Otter")
        val pigeon = Appearance(portrait = "gift_pigeon_friend")
        ServerSocket(0).use { server ->
            val worker = thread(isDaemon = true) {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    val hello = Protocol.read(socket.getInputStream())
                    frames.offer(hello)
                    val capable = hello.text == ProfileExchange.CAPABILITY
                    Protocol.write(socket.getOutputStream(), Message("welcome",
                        snapshot = session.snapshotForGuest(), status = RoomStatus(true, true, true),
                        token = identity.token, text = if (capable) ProfileExchange.CAPABILITY else ""))
                    if (capable) {
                        Protocol.write(socket.getOutputStream(), ProfileExchange.message(summary))
                        frames.offer(Protocol.read(socket.getInputStream()))
                        frames.offer(Protocol.read(socket.getInputStream()))
                    }
                }
            }
            GuestClient(listener = guests::offer).use { guest ->
                guest.connect("127.0.0.1", server.localPort, "", "Lucky Otter",
                    appearance = pigeon, profileSummary = summary)
                val hello = await(frames) { true }
                assertEquals(ProfileExchange.CAPABILITY, hello.text)
                assertEquals(Cosmetics.roomAppearance(pigeon), hello.appearance)
                assertEquals(summary, await(guests) { it.profileReceived }.peerProfile)
                assertEquals(summary, ProfileExchange.decode(await(frames) { true }))
                guest.changeAppearance(pigeon)
                val style = await(frames) { true }
                assertEquals("style", style.type)
                assertEquals(Cosmetics.roomAppearance(pigeon), style.appearance)
            }
            worker.join(5000)
        }
    }
}
