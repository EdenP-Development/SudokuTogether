package com.playereden.sudokutogether.core

import java.io.IOException
import java.net.Socket
import java.net.ServerSocket
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.junit.Assert.*
import org.junit.Test

class VersionNoticeSocketTest {
    @Test fun waitingHostNotifiedOnceAndRoomRemainsJoinable() {
        val events = LinkedBlockingQueue<HostEvent>()
        val game = GameSession.create(fixture(), hostName = "Happy Bear", requireCode = false)
        HostServer(game, events::offer).use { host ->
            val port = host.start()
            for (version in listOf(WIRE_PROTOCOL_VERSION - 1, WIRE_PROTOCOL_VERSION + 1)) {
                Socket("127.0.0.1", port).use { socket ->
                    socket.soTimeout = 5000
                    Protocol.write(socket.getOutputStream(), Message("hello", version = version, name = "Lucky Otter"))
                    val reply = Protocol.read(socket.getInputStream())
                    assertEquals("error", reply.type)
                    assertEquals("Install the same app version on both phones.", reply.text)
                    assertNull(reply.token)
                    assertNull(reply.snapshot)
                }
                assertNull(game.saved().guest)
            }
            assertEquals(1, events.count { it.error == VERSION_UPDATE_NOTICE })
            GuestClient().use { client ->
                client.connect("127.0.0.1", port, "", "Lucky Otter")
                assertEquals("Lucky Otter", game.snapshot().guestName)
            }
        }
    }

    @Test fun guestReceivesActionableNoticeOnlyForConfirmedMismatch() {
        val cases = listOf(
            Message("error", text = "Install the same app version on both phones.") to VERSION_UPDATE_NOTICE,
            Message("welcome", version = WIRE_PROTOCOL_VERSION + 1) to VERSION_UPDATE_NOTICE,
            Message("welcome") to "Invalid room response.",
            Message("error", text = "Untrusted remote message") to "Could not join this room."
        )
        for ((reply, expected) in cases) {
            ServerSocket(0).use { server ->
                val worker = thread(isDaemon = true) {
                    server.accept().use { socket ->
                        socket.soTimeout = 5000
                        Protocol.read(socket.getInputStream())
                        Protocol.write(socket.getOutputStream(), reply)
                    }
                }
                GuestClient().use { client ->
                    val error = assertThrows(IOException::class.java) {
                        client.connect("127.0.0.1", server.localPort, "", "Lucky Otter")
                    }
                    assertEquals(expected, error.message)
                }
                worker.join(5000)
            }
        }
    }
}
