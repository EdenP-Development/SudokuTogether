package com.playereden.sudokutogether

import android.content.Context
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupMusicContinuityTest {
    @Test fun selectedBundledTracksPlayContinuouslyAfterStartup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("gridmates_music", Context.MODE_PRIVATE)
        for (track in listOf("01", "03")) {
            val asset = "soundtrack/track_${track}.m4a"
            context.assets.openFd(asset).use { assertTrue(it.length > 0) }
            assertTrue(prefs.edit().putBoolean("enabled", true)
                .putString("last_track", "file:///android_asset/$asset").commit())
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                var player: PilotPlayer? = null
                var position = 0
                val deadline = SystemClock.elapsedRealtime() + 30000
                while (SystemClock.elapsedRealtime() < deadline) {
                    scenario.onActivity {
                        val current = StartupMusicDiagnostics.player
                        val ms = current?.debugPositionMs()
                        if (current != null && current.debugStarts > 0 && ms != null && ms >= 100) {
                            player = current
                            position = ms
                        }
                    }
                    if (player != null) break
                    SystemClock.sleep(100)
                }
                assertNotNull("Track $track did not start", player)
                val observed = checkNotNull(player)
                repeat(24) {
                    SystemClock.sleep(500)
                    scenario.onActivity {
                        assertSame("Activity-level player changed", observed, StartupMusicDiagnostics.player)
                        assertEquals("Unexpected playback restart", 1, observed.debugStarts)
                        assertEquals("Unexpected release", 0, observed.debugReleases)
                        val next = checkNotNull(observed.debugPositionMs())
                        assertTrue("Position moved backward: $position -> $next", next >= position)
                        position = next
                    }
                }
                assertTrue("Playback clock did not advance", position >= 9000)
            }
        }
    }
}
