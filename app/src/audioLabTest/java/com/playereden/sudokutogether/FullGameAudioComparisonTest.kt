package com.playereden.sudokutogether

import android.content.Context
import android.os.SystemClock
import android.animation.ValueAnimator
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FullGameAudioComparisonTest {
    private fun await(scenario: ActivityScenario<MainActivity>, predicate: (GameMusicPlayer) -> Boolean): GameMusicPlayer {
        val deadline = SystemClock.elapsedRealtime() + 30000
        while (SystemClock.elapsedRealtime() < deadline) {
            var found: GameMusicPlayer? = null
            scenario.onActivity { StartupMusicDiagnostics.player?.let { if (predicate(it)) found = it } }
            found?.let { return it }
            SystemClock.sleep(50)
        }
        error("Expected game playback state not reached")
    }
    private fun runStartup(engine: String) {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences("gridmates_music", Context.MODE_PRIVATE)
        val original = prefs.all
        gameMusicEngineTestOverride = engine
        try {
            assertTrue(prefs.edit().putBoolean("enabled", true).putFloat("volume", .50f)
                .putString("last_track", "file:///android_asset/soundtrack/track_03.m4a").commit())
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val p = await(scenario) { it.debugStarts == 1 && (it.debugPositionMs() ?: 0) >= 100 }
                scenario.onActivity {
                    assertEquals(engine == "Media3", p is Media3GameMusicPlayer)
                    assertEquals(0, p.debugReleases)
                }
                var initial = 0
                scenario.onActivity { initial = checkNotNull(p.debugPositionMs()) }
                await(scenario) { it === p && (it.debugPositionMs() ?: 0) >= initial + 1500 }
                scenario.onActivity { assertEquals(1, p.debugStarts); assertEquals(0, p.debugReleases) }
                scenario.moveToState(Lifecycle.State.STARTED)
                scenario.onActivity { assertNull(p.debugPositionMs()); assertEquals(1, p.debugReleases) }
                scenario.moveToState(Lifecycle.State.RESUMED)
                assertSame(p, await(scenario) { it.debugStarts == 2 && (it.debugPositionMs() ?: 0) >= initial })
            }
        } finally {
            gameMusicEngineTestOverride = null
            val editor = prefs.edit().clear()
            for ((key, value) in original) when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Float -> editor.putFloat(key, value)
                is String -> editor.putString(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
            }
            editor.commit()
        }
    }
    @Test fun actualGameLegacyStartupAndResume() = runStartup("MediaPlayer")
    @Test fun actualGameMedia3StartupAndResume() = runStartup("Media3")
}
