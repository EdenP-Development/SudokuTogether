package com.playereden.sudokutogether

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupReadinessUiTest {
    @get:Rule val compose = createEmptyComposeRule()

    @After fun clearOverride() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            StartupReadinessTestControl.override.value = null
        }
    }

    private fun force(state: StartupReadiness) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            StartupReadinessTestControl.override.value = state
        }
    }

    private fun skipBranding() {
        compose.onAllNodesWithTag("startup_branding").fetchSemanticsNodes().takeIf { it.isNotEmpty() }?.let {
            compose.onNodeWithTag("startup_branding").performClick()
        }
    }

    @Test fun slowReadinessSurvivesSkipAndRecreationThenShowsGame() {
        force(StartupReadiness.LOADING)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            skipBranding()
            compose.onNodeWithText("Preparing your puzzles…").assertIsDisplayed()
            compose.onNodeWithTag("startup_game_root", useUnmergedTree = true).assertDoesNotExist()
            scenario.onActivity { Assert.assertEquals(0, StartupMusicDiagnostics.player?.debugStarts ?: 0) }
            scenario.recreate()
            compose.onNodeWithTag("startup_branding").assertDoesNotExist()
            compose.onNodeWithText("Preparing your puzzles…").assertIsDisplayed()
            scenario.onActivity { Assert.assertEquals(0, StartupMusicDiagnostics.player?.debugStarts ?: 0) }
            force(StartupReadiness.READY)
            compose.waitUntil(10000) { compose.onAllNodesWithTag("startup_loading").fetchSemanticsNodes().isEmpty() }
            compose.onNodeWithTag("startup_game_root", useUnmergedTree = true).assertIsDisplayed()
            compose.onNodeWithTag("startup_loading").assertDoesNotExist()
            compose.onNodeWithTag("startup_branding").assertDoesNotExist()
        }
    }

    @Test fun failedReadinessShowsExplicitExitWithoutMusic() {
        force(StartupReadiness.FAILED)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            skipBranding()
            compose.onNodeWithText("Unable to load local progress. Close and reopen Sudoku to retry.").assertIsDisplayed()
            compose.onNodeWithText("Close game").assertIsDisplayed()
            scenario.onActivity { Assert.assertEquals(0, StartupMusicDiagnostics.player?.debugStarts ?: 0) }
        }
    }

    @Test fun recoveryPresentationDoesNotWaitForeverOrStartMusic() {
        force(StartupReadiness.RECOVERY)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            skipBranding()
            compose.onNodeWithTag("startup_loading").assertDoesNotExist()
            scenario.onActivity { Assert.assertEquals(0, StartupMusicDiagnostics.player?.debugStarts ?: 0) }
        }
    }
}
