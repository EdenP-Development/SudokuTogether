package com.playereden.sudokutogether

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.animation.ValueAnimator
import android.view.MotionEvent
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupMusicContinuityTest {
    private fun selectTrack(track: String) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val asset = "soundtrack/track_${track}.m4a"
        context.assets.openFd(asset).use { assertTrue(it.length > 0) }
        val prefs = context.getSharedPreferences("gridmates_music", Context.MODE_PRIVATE)
        assertTrue(prefs.edit().putBoolean("enabled", true)
            .putString("last_track", "file:///android_asset/$asset").commit())
    }

    private fun awaitPlayback(scenario: ActivityScenario<MainActivity>, starts: Int = 1): GameMusicPlayer {
        var player: GameMusicPlayer? = null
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

    private fun assertContinuous(scenario: ActivityScenario<MainActivity>, observed: GameMusicPlayer,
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

    @Test fun silentPreparationRequiresExplicitActivation() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = ApplicationProvider.getApplicationContext<Context>()
        lateinit var player: PilotPlayer
        try {
            instrumentation.runOnMainSync {
                player = PilotPlayer(context)
                assertTrue(player.start(android.net.Uri.parse("file:///android_asset/soundtrack/track_03.m4a"),
                    .50f, false, {}, {}, {}, activate = false))
            }
            val deadline = SystemClock.elapsedRealtime() + 10000
            var prepared = false
            while (!prepared && SystemClock.elapsedRealtime() < deadline) {
                instrumentation.runOnMainSync { prepared = player.debugPrepared() }
                SystemClock.sleep(50)
            }
            assertTrue("Track did not prepare", prepared)
            SystemClock.sleep(500)
            instrumentation.runOnMainSync {
                assertEquals(0, player.debugStarts)
                assertTrue(player.debugPrepared())
                player.activatePrepared()
                player.activatePrepared()
            }
            instrumentation.runOnMainSync {
                assertEquals(1, player.debugStarts)
                assertFalse(player.debugPrepared())
            }
        } finally {
            instrumentation.runOnMainSync { player.stop() }
        }
    }

    @Test fun startupPreparesSilentlyWhileBrandingIsVisible() {
        selectTrack("03")
        org.junit.Assume.assumeTrue(ValueAnimator.areAnimatorsEnabled())
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val deadline = SystemClock.elapsedRealtime() + 3000
            var observed = false
            while (!observed && SystemClock.elapsedRealtime() < deadline) {
                scenario.onActivity {
                    val player = StartupMusicDiagnostics.player
                    if (player?.debugPrepared() == true) {
                        assertEquals(0, player.debugStarts)
                        observed = true
                    }
                }
                SystemClock.sleep(25)
            }
            assertTrue("Expected silent preparation during branding", observed)
            assertContinuous(scenario, awaitPlayback(scenario), samples = 6)
        }
    }

    @Test fun cancelledSilentPreparationCannotStartAfterRelease() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = ApplicationProvider.getApplicationContext<Context>()
        lateinit var player: PilotPlayer
        instrumentation.runOnMainSync {
            player = PilotPlayer(context)
            assertTrue(player.start(android.net.Uri.parse("file:///android_asset/soundtrack/track_03.m4a"),
                .50f, false, {}, {}, {}, activate = false))
            player.suspendForLifecycle()
            player.activatePrepared()
        }
        try {
            SystemClock.sleep(750)
            instrumentation.runOnMainSync {
                assertEquals(0, player.debugStarts)
                assertEquals(1, player.debugReleases)
                assertFalse(player.debugPrepared())
                assertNull(player.debugPositionMs())
            }
        } finally { instrumentation.runOnMainSync { player.stop() } }
    }

    @Test fun missingTrackFailsWithoutPlaybackAndAllowsRetry() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = ApplicationProvider.getApplicationContext<Context>()
        lateinit var player: PilotPlayer
        instrumentation.runOnMainSync {
            player = PilotPlayer(context)
            assertFalse(player.start(android.net.Uri.parse("file:///android_asset/soundtrack/missing-test.m4a"),
                .50f, false, {}, {}, {}, activate = false))
            assertEquals(0, player.debugStarts)
            assertFalse(player.debugPrepared())
            assertTrue(player.start(android.net.Uri.parse("file:///android_asset/soundtrack/track_03.m4a"),
                .50f, false, {}, {}, {}, activate = false))
        }
        try {
            val deadline = SystemClock.elapsedRealtime() + 10000
            var prepared = false
            while (!prepared && SystemClock.elapsedRealtime() < deadline) {
                instrumentation.runOnMainSync { prepared = player.debugPrepared() }
                SystemClock.sleep(50)
            }
            assertTrue("Retry did not prepare", prepared)
            instrumentation.runOnMainSync { assertEquals(0, player.debugStarts) }
        } finally { instrumentation.runOnMainSync { player.stop() } }
    }

    @Test fun disabledMusicRemainsSilentAfterStartup() {
        selectTrack("03")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("gridmates_music", Context.MODE_PRIVATE)
        assertTrue(prefs.edit().putBoolean("enabled", false).commit())
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                SystemClock.sleep(6500)
                scenario.onActivity {
                    val player = checkNotNull(StartupMusicDiagnostics.player)
                    assertEquals(0, player.debugStarts)
                    assertFalse(player.debugPrepared())
                    assertNull(player.debugPositionMs())
                }
            }
        } finally { prefs.edit().putBoolean("enabled", true).commit() }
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
        org.junit.Assume.assumeTrue(ValueAnimator.areAnimatorsEnabled())
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            var x = 0f
            var y = 0f
            scenario.onActivity {
                val root = it.window.decorView
                val location = IntArray(2)
                root.getLocationOnScreen(location)
                x = location[0] + root.width / 2f
                y = location[1] + root.height / 2f
                val player = StartupMusicDiagnostics.player
                assertEquals("Music must not start before branding skip", 0, player?.debugStarts ?: 0)
            }
            val down = SystemClock.uptimeMillis()
            for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
                try { instrumentation.sendPointerSync(event) } finally { event.recycle() }
            }
            assertContinuous(scenario, awaitPlayback(scenario))
        }
    }

    @Test fun briefPauseReleasesAndResumesFromSavedPosition() {
        selectTrack("03")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val player = awaitPlayback(scenario)
            assertContinuous(scenario, player, samples = 6)
            var beforePause = 0
            scenario.onActivity { beforePause = checkNotNull(player.debugPositionMs()) }
            assertTrue(beforePause >= 2000)
            scenario.moveToState(Lifecycle.State.STARTED)
            scenario.onActivity {
                assertEquals(1, player.debugStarts)
                assertEquals(1, player.debugReleases)
                assertNull(player.debugPositionMs())
            }
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertSame(player, awaitPlayback(scenario, starts = 2))
            scenario.onActivity {
                val resumed = checkNotNull(player.debugPositionMs())
                assertTrue("Resume lost position: $beforePause -> $resumed", resumed >= beforePause - 500)
            }
            assertContinuous(scenario, player, starts = 2, releases = 1)
        }
    }

    @Test fun backgroundAndRecreationEachHaveOneExpectedPlaybackStart() {
        selectTrack("01")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val player = awaitPlayback(scenario)
            assertContinuous(scenario, player, samples = 6)
            var beforeBackground = 0
            scenario.onActivity { beforeBackground = checkNotNull(player.debugPositionMs()) }
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertSame(player, awaitPlayback(scenario, starts = 2))
            scenario.onActivity {
                val resumed = checkNotNull(player.debugPositionMs())
                assertTrue("Background lost position: $beforeBackground -> $resumed", resumed >= beforeBackground - 500)
            }
            assertContinuous(scenario, player, starts = 2, releases = 1, samples = 6)
            scenario.recreate()
            val recreated = awaitPlayback(scenario)
            assertNotSame(player, recreated)
            assertContinuous(scenario, recreated)
        }
    }
}
