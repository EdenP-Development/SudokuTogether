package com.playereden.sudokutogether

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AudioLabTest {
    private fun await(scenario: ActivityScenario<AudioLabActivity>, condition: (AudioLabActivity) -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + 15000
        while (SystemClock.elapsedRealtime() < deadline) {
            var ready = false
            scenario.onActivity { ready = condition(it) }
            if (ready) return
            SystemClock.sleep(50)
        }
        fail("Audio lab condition not reached")
    }

    private fun compare(media3: Boolean) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("audio_lab", Context.MODE_PRIVATE)
        assertTrue(prefs.edit().putBoolean("auto", false).commit())
        ActivityScenario.launch(AudioLabActivity::class.java).use { scenario ->
            scenario.onActivity { it.testSelectEngine(media3); it.testPrepare() }
            await(scenario) { it.testPrepared() }
            SystemClock.sleep(500)
            scenario.onActivity {
                assertEquals(0L, it.testPosition())
                it.testActivate()
            }
            await(scenario) { (it.testPosition() ?: 0L) >= 300L }
            var first = 0L
            scenario.onActivity { first = checkNotNull(it.testPosition()) }
            await(scenario) { (it.testPosition() ?: 0L) >= first + 1000L }
            scenario.moveToState(Lifecycle.State.STARTED)
            scenario.onActivity { assertTrue(it.testReleased()) }
            scenario.moveToState(Lifecycle.State.RESUMED)
            scenario.onActivity { assertTrue(it.testReleased()); assertNull(it.testPosition()) }
        }
    }

    @Test fun legacyPrepareActivateAndRelease() = compare(false)
    @Test fun media3PrepareActivateAndRelease() = compare(true)
}
