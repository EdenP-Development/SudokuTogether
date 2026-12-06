package com.playereden.sudokutogether

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupMusicContinuityTest {
    @get:Rule val compose = createEmptyComposeRule()

    private fun selectTrack(track: String) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val asset = "soundtrack/track_${track}.m4a"
        context.assets.openFd(asset).use { assertTrue(it.length > 0) }
        val prefs = context.getSharedPreferences("gridmates_music", Context.MODE_PRIVATE)
        assertTrue(prefs.edit().putBoolean("enabled", true)
            .putString("last_track", "file:///android_asset/$asset").commit())
    }

    private fun awaitPlayback(scenario: ActivityScenario<MainActivity>, starts: Int = 1): PilotPlayer {
        var player: PilotPlayer? = null
        val deadline = SystemClock.elapsedRealtime() + 30000
        while (SystemClock.elapsedRealtime() < deadline) {
            scenario.onActivity {
                val current = StartupMusicDiagnostics.player
                val ms = current?.debugPositionMs()
                if (current != null && current.debugStarts >= starts && ms != null && ms >= 100) player = current
            }
            if (player != null) return checkNotNull(player)
            SystemClock.sleep(100)
        }
        error("Expected playback did not start")
    }

    private fun assertContinuous(scenario: ActivityScenario<MainActivity>, observed: PilotPlayer,
                                 starts: Int = 1, releases: Int = 0, samples: Int = 24) {
        var position = 0
        scenario.onActivity { position = checkNotNull(observed.debugPositionMs()) }
        val initial = position
        repeat(samples) {
            SystemClock.sleep(500)
            scenario.onActivity {
                assertSame("Activity-level player changed", observed, StartupMusicDiagnostics.player)
                assertEquals("Unexpected playback restart", starts, observed.debugStarts)
                assertEquals("Unexpected release", releases, observed.debugReleases)
                val next = checkNotNull(observed.debugPositionMs())
                assertTrue("Position moved backward: $position -> $next", next >= position)
                position = next
            }
        }
        assertTrue("Playback clock did not advance sufficiently", position - initial >= samples * 350)
    }

    @Test fun allBundledTracksPlayContinuouslyAfterStartup() {
        for (track in listOf("01", "02", "03", "04", "05", "06")) {
            selectTrack(track)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                assertContinuous(scenario, awaitPlayback(scenario))
            }
        }
    }

    @Test fun skippingBrandingStartsMusicOnlyOnce() {
        selectTrack("03")
        compose.mainClock.autoAdvance = false
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.mainClock.advanceTimeByFrame()
                compose.onNodeWithTag("startup_branding").assertExists().performClick()
                compose.mainClock.autoAdvance = true
                assertContinuous(scenario, awaitPlayback(scenario))
            }
        } finally {
            compose.mainClock.autoAdvance = true
        }
    }

    @Test fun briefPauseReleasesAndRestartsExactlyOnceOnResume() {
        selectTrack("03")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val player = awaitPlayback(scenario)
            assertContinuous(scenario, player, samples = 6)
            scenario.moveToState(Lifecycle.State.STARTED)
            scenario.onActivity {
                assertEquals(1, player.debugStarts)
                assertEquals(1, player.debugReleases)
                assertNull(player.debugPositionMs())
            }
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertSame(player, awaitPlayback(scenario, starts = 2))
            assertContinuous(scenario, player, starts = 2, releases = 1)
        }
    }

    @Test fun backgroundAndRecreationEachHaveOneExpectedPlaybackStart() {
        selectTrack("01")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val player = awaitPlayback(scenario)
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertSame(player, awaitPlayback(scenario, starts = 2))
            assertContinuous(scenario, player, starts = 2, releases = 1, samples = 6)
            scenario.recreate()
            val recreated = awaitPlayback(scenario)
            assertNotSame(player, recreated)
            assertContinuous(scenario, recreated)
        }
    }
}
