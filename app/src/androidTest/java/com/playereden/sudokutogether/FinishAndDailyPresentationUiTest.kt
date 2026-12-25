package com.playereden.sudokutogether

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.playereden.sudokutogether.core.*
import org.junit.Rule
import org.junit.Test

/** Verify presentation from persisted records without a backend or invented unlocks. */
class FinishAndDailyPresentationUiTest {
    @get:Rule val compose = createComposeRule()

    private fun completed(id: String, mode: String = SOLO, date: String? = null) =
        GameRecord(id, mode, "SOLVED", "puzzle", 120_000L, 3, 170_000L, "EASY", dailyDate = date)

    private fun finishedState(daily: Boolean = false, newlyEarned: Boolean = true): GameUiState {
        val puzzle = Puzzle("puzzle", List(81) { 0 }, "EASY")
        val record = completed("just-finished", if (daily) DAILY else SOLO, if (daily) "2026-11-17" else null)
        val saved = SoloProgress(record.id, puzzle, List(81) { Cell() }, 100L, elapsedMs = 120_000L, moves = 3, finishedAtMs = 170_000L)
        val before = LocalPlayerData()
        val after = Achievements.preserveEarned(Cosmetics.preserveEarned(before.copy(records = listOf(record))))
        return GameUiState(page = Page.PLAY, role = SOLO, todayDate = "2026-11-17",
            dailyDate = if (daily) "2026-11-17" else null,
            snapshot = saved.snapshot(), finishedSolo = saved,
            profile = after,
            completionRewardRecordId = record.id.takeIf { newlyEarned },
            completionRewards = if (newlyEarned) CompletionRewards.forSavedTransition(before, after, record.id)
                else CompletionHighlights())
    }

    @Test fun savedSoloFinishListsEarnedMilestonesAndKeepsNewPuzzle() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(finishedState(), polishActions(), {}) } }
        compose.onNodeWithTag("finish_overlay").assertIsDisplayed()
        compose.onNodeWithText("Puzzle completed").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("finish_reward_summary").assertExists()
        compose.onNodeWithTag("finish_new_rewards").assertDoesNotExist()
        compose.onNodeWithTag("finish_next_puzzle").assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithTag("finish_share_result").assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithText("Records").assertIsDisplayed()
        compose.onNodeWithTag("finish_rewards_expand").assertIsDisplayed().performClick()
        compose.onNodeWithTag("finish_new_rewards").assertExists()
        compose.onNodeWithText("Achievement · First Grid").assertExists()
        compose.onNodeWithTag("finish_name_words").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Results").assertIsDisplayed().performClick()
        compose.onNodeWithTag("finish_next_puzzle").assertIsDisplayed()
        compose.onNodeWithText("Review grid").assertIsDisplayed().performClick()
        compose.onNodeWithTag("finish_overlay").assertDoesNotExist()
        compose.onNodeWithTag("finish_reopen").performScrollTo().performClick()
        compose.onNodeWithTag("finish_overlay").assertIsDisplayed()
    }

    @Test fun soloPreviewIsOptionalAndCancelPreservesCompletion() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(finishedState(), polishActions(), {}) } }
        compose.onNodeWithTag("result_card_preview").assertDoesNotExist()
        compose.onNodeWithTag("finish_share_result").performClick()
        compose.onNodeWithTag("result_card_preview").assertExists()
        compose.waitUntil(timeoutMillis = 10000) {
            compose.onAllNodesWithTag("result_card_image").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("result_card_share_image").assertIsEnabled()
        compose.onNodeWithTag("result_card_cancel").performClick()
        compose.onNodeWithTag("result_card_preview").assertDoesNotExist()
        compose.onNodeWithTag("finish_next_puzzle").assertIsDisplayed()
        compose.onNodeWithTag("finish_rewards_expand").assertIsDisplayed()
    }

    @Test fun resultPreviewAtTwoHundredPercentTextKeepsActionsReachable() {
        val saved = finishedState().finishedSolo!!
        val data = ResultCardData.from(saved, saved.id, false)!!
        var cancelled = false
        compose.setContent { SudokuTogetherTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                ResultCardPreview(data) { cancelled = true }
            }
        } }
        compose.waitUntil(timeoutMillis = 10000) {
            compose.onAllNodesWithTag("result_card_image").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("result_card_share_image").assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithTag("result_card_text_link").performScrollTo().assertIsDisplayed()
            .assertTextContains("https://sir-spudacus.itch.io/gridmates-sudoku", substring = true)
        compose.onNodeWithTag("result_card_copy").performScrollTo().assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithTag("result_card_cancel").assertIsDisplayed().performClick()
        compose.runOnIdle { org.junit.Assert.assertTrue(cancelled) }
    }

    @Test fun mismatchedSavedResultCannotBeSharedFromFinish() {
        val state = finishedState()
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(state.copy(finishedSolo = state.finishedSolo!!.copy(id = "another-session")), polishActions(), {})
        } }
        compose.onNodeWithTag("finish_overlay").assertIsDisplayed()
        compose.onNodeWithTag("finish_share_result").assertDoesNotExist()
    }

    @Test fun dailyPreviewAndMismatchedProgressPrivacy() {
        val state = finishedState(daily = true)
        val saved = state.finishedSolo!!
        val data = ResultCardData.from(saved, saved.id, true)!!
        org.junit.Assert.assertTrue(data.text().contains("Daily challenge complete"))
        org.junit.Assert.assertFalse(data.text().contains(saved.id))
        org.junit.Assert.assertFalse(data.text().contains("2026-11-17"))
        org.junit.Assert.assertNull(ResultCardData.from(saved, "another-session", true))
        org.junit.Assert.assertNull(ResultCardData.from(saved.copy(finishedAtMs = null), saved.id, true))
        val assisted = ResultCardData.from(saved.copy(hintsUsed = 2, checksUsed = 1), saved.id, true)!!
        org.junit.Assert.assertTrue(assisted.text().contains("Assisted"))
        org.junit.Assert.assertTrue(assisted.text().contains("Hints: 2 · Checks: 1"))
        val unknown = ResultCardData.from(saved.copy(puzzle = saved.puzzle.copy(difficulty = "private-value")), saved.id, true)!!
        org.junit.Assert.assertEquals("Unrated", unknown.difficulty)
        org.junit.Assert.assertFalse(unknown.text().contains("private-value"))
        compose.setContent { SudokuTogetherTheme { SudokuApp(state, polishActions(), {}) } }
        compose.onNodeWithTag("finish_share_result").performClick()
        compose.onNodeWithTag("result_card_preview").assertExists()
        compose.onNodeWithTag("result_card_cancel").performClick()
        compose.onNodeWithTag("finish_next_puzzle").assertTextContains("Back home")
    }

    @Test fun resultTextSharesOnlyAnonymousResultAndVerifiedGamePage() {
        val page = "https://sir-spudacus.itch.io/gridmates-sudoku"
        for (daily in listOf(false, true)) {
            val saved = finishedState(daily = daily).finishedSolo!!
            val data = ResultCardData.from(saved, saved.id, daily)!!
            val heading = if (daily) "Daily challenge complete" else "Puzzle completed"
            val expected = listOf(
                "GridMates: Sudoku — $heading",
                "Easy · 00:02:00",
                "3 moves · Unassisted",
                "Hints: 0 · Checks: 0",
                "Offline, self-reported result",
                "Good puzzles. Good company.",
                "",
                page
            ).joinToString("\n")
            org.junit.Assert.assertEquals(expected, ResultCardExport.shareText(data))
            org.junit.Assert.assertFalse(data.text().contains(page))
            val intent = ResultCardExport.textIntent(data)
            org.junit.Assert.assertEquals(android.content.Intent.ACTION_SEND, intent.action)
            org.junit.Assert.assertEquals("text/plain", intent.type)
            org.junit.Assert.assertEquals(expected, intent.getStringExtra(android.content.Intent.EXTRA_TEXT))
            org.junit.Assert.assertEquals(0, intent.flags)
            org.junit.Assert.assertNull(intent.clipData)
            org.junit.Assert.assertFalse(intent.hasExtra(android.content.Intent.EXTRA_STREAM))
        }
    }

    @Test fun resultPngUsesOnlyDedicatedReadGrantAndDecodesAtFullSize() {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val saved = finishedState().finishedSolo!!
        val data = ResultCardData.from(saved, saved.id, false)!!
        val bitmap = ResultCardExport.render(context, data)
        val intent = ResultCardExport.imageIntent(context, bitmap)
        val uri = intent.clipData!!.getItemAt(0).uri
        try {
            org.junit.Assert.assertEquals("image/png", intent.type)
            org.junit.Assert.assertEquals(android.content.Intent.ACTION_SEND, intent.action)
            org.junit.Assert.assertEquals("content", uri.scheme)
            org.junit.Assert.assertEquals(context.packageName + ".resultcards", uri.authority)
            org.junit.Assert.assertEquals(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION, intent.flags)
            org.junit.Assert.assertEquals(uri, intent.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM))
            org.junit.Assert.assertNull(intent.getStringExtra(android.content.Intent.EXTRA_TEXT))
            org.junit.Assert.assertEquals("image/png", context.contentResolver.getType(uri))
            val provider = context.packageManager.resolveContentProvider(uri.authority!!, 0)!!
            org.junit.Assert.assertFalse(provider.exported)
            org.junit.Assert.assertTrue(provider.grantUriPermissions)
            val decoded = context.contentResolver.openInputStream(uri)!!.use { android.graphics.BitmapFactory.decodeStream(it) }!!
            org.junit.Assert.assertEquals(1080, decoded.width)
            org.junit.Assert.assertEquals(1350, decoded.height)
            org.junit.Assert.assertTrue(bitmap.sameAs(decoded))
            decoded.recycle()
            val outside = java.io.File.createTempFile("outside-", ".png", context.cacheDir)
            try {
                val rejected = runCatching {
                    androidx.core.content.FileProvider.getUriForFile(context, ResultCardExport.authority(context), outside)
                }
                org.junit.Assert.assertTrue(rejected.exceptionOrNull() is IllegalArgumentException)
            } finally { outside.delete() }
        } finally {
            bitmap.recycle()
            context.contentResolver.delete(uri, null, null)
        }
    }

    @Test fun completionRewardUsesCatalogArtworkAndPreservesUnknownLabel() {
        compose.setContent { SudokuTogetherTheme {
            androidx.compose.foundation.layout.Column {
                CompletionCosmeticReward("Rocket")
                CompletionCosmeticReward("Unrecognized reward")
            }
        } }
        compose.onNodeWithText("Collection unlock · Rocket").assertIsDisplayed()
        compose.onNodeWithText("Collection unlock · Unrecognized reward").assertIsDisplayed()
    }

    @Test fun completionRewardPanelExpandsAndCollapsesWithoutLosingRewards() {
        val state = finishedState().copy(completionRewards = CompletionHighlights(
            achievements = listOf("First Grid", "Second milestone", "Third milestone"),
            cosmetics = listOf("Cobalt", "Bookish", "Rabbit")))
        compose.setContent { SudokuTogetherTheme { CompletionRewardPanel(state, state.snapshot!!) } }
        compose.onNodeWithText("Achievement · Third milestone").assertDoesNotExist()
        compose.onNodeWithText("Collection unlock · Rabbit").assertDoesNotExist()
        compose.onNodeWithText("Show all rewards (+2)").performClick()
        compose.onNodeWithText("Achievement · Third milestone").assertExists()
        compose.onNodeWithText("Collection unlock · Rabbit").assertExists()
        compose.onNodeWithText("Show fewer rewards").performClick()
        compose.onNodeWithText("Achievement · Third milestone").assertDoesNotExist()
        compose.onNodeWithText("Collection unlock · Rabbit").assertDoesNotExist()
    }

    @Test fun rewardsForAnotherCompletionAreNeverDisplayed() {
        val state = finishedState().copy(completionRewardRecordId = "different-puzzle")
        compose.setContent { SudokuTogetherTheme { CompletionRewardPanel(state, state.snapshot!!) } }
        compose.onNodeWithTag("finish_new_rewards").assertDoesNotExist()
    }

    @Test fun reopenedFinishDoesNotPresentHistoricalUnlocksAsNew() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(finishedState(newlyEarned = false), polishActions(), {}) } }
        compose.onNodeWithText("Puzzle completed").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("finish_new_rewards").assertDoesNotExist()
        compose.onNodeWithTag("finish_rewards_expand").assertDoesNotExist()
        compose.onNodeWithTag("finish_next_puzzle").assertIsDisplayed()
    }

    @Test fun finishedDailyShowsActualCompletedDaysAndBackHome() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(finishedState(daily = true), polishActions(), {}) } }
        compose.onNodeWithText("Daily challenge complete").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("finish_daily_total").performScrollTo()
            .assertTextContains("1 daily puzzle completed", substring = true)
        compose.onNodeWithTag("finish_next_puzzle").assertIsDisplayed().assertTextContains("Back home")
    }

    @Test fun upcomingEventDoesNotLockOriginalDaily() {
        var starts = 0
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(todayDate = "2026-12-31"), polishActions().copy(daily = { starts++ }), {})
        } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_event_countdown").performScrollTo().assertTextEquals("1 day to go")
        compose.onNodeWithTag("daily_today_action").performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals(1, starts) }
    }

    @Test fun eventLaunchDayShowsActiveState() {
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(todayDate = "2027-01-01"), polishActions(), {})
        } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_event_active").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("daily_event_countdown").assertDoesNotExist()
        compose.onNodeWithTag("daily_today_action").performScrollTo().assertIsEnabled()
    }

    @Test fun dedicatedDailyMenuShowsRecentRecords() {
        val records = listOf(completed("yesterday", DAILY, "2026-11-16"),
            completed("lastweek", DAILY, "2026-11-10"))
        val state = GameUiState(page = Page.HOME, todayDate = "2026-11-17",
            profile = LocalPlayerData(records = records))
        compose.setContent {
            SudokuTogetherTheme {
                SudokuApp(state, polishActions(), {})
            }
        }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_seven_day_summary", useUnmergedTree = true)
            .assertTextEquals("1 / 7")
        compose.onNodeWithTag("daily_recorded_total").assertTextEquals("2 recorded Daily dates completed")
        compose.onNodeWithTag("daily_display_date").assertTextEquals("November 17, 2026 · Easy")
        compose.onNodeWithTag("daily_menu_back").assertHasClickAction()
        compose.onNodeWithTag("daily_seven_day_history", useUnmergedTree = true).assertExists()
    }

    @Test fun menuDoesNotStartPuzzleUntilExplicitAction() {
        var starts = 0
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(), polishActions().copy(daily = { starts++ }), {})
        } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals(0, starts) }
        compose.onNodeWithTag("daily_today_action").performScrollTo().performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals(1, starts) }
    }

    @Test fun recordedTodayWithoutBoardCannotBeRegeneratedFromMenu() {
        val state = GameUiState(todayDate = "2026-11-17", profile = LocalPlayerData(
            records = listOf(completed("today", DAILY, "2026-11-17"))))
        compose.setContent { SudokuTogetherTheme { SudokuApp(state, polishActions(), {}) } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_today_action").assertDoesNotExist()
        compose.onNodeWithText("Today's result is recorded. The review board is no longer saved.").assertExists()
    }

    @Test fun journalShowsArchivedResultsAndNavigatesMonthsWithoutStartingPuzzle() {
        var starts = 0
        val result = DailyResult("2026-11-16","standard-0123456789abcdef","EASY",120000L,true,1,0)
        val state = GameUiState(todayDate = "2026-11-17", profile = LocalPlayerData(dailyResults = listOf(result)))
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(state, polishActions().copy(daily = { starts++ }), {})
        } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_journal_open").performScrollTo().performClick()
        compose.onNodeWithTag("journal_month").assertTextEquals("November 2026")
        compose.onNodeWithTag("journal_day_2026-11-16").performScrollTo().performClick()
        compose.onNodeWithText("Easy · 2m 0s").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Hints: 1 · Checks: 0").assertExists()
        compose.onNodeWithTag("journal_previous").performScrollTo().performClick()
        compose.onNodeWithTag("journal_month").assertTextEquals("October 2026")
        compose.onNodeWithTag("journal_next").performClick()
        compose.onNodeWithTag("journal_month").assertTextEquals("November 2026")
        compose.onNodeWithTag("journal_next").assertIsNotEnabled()
        compose.onNodeWithTag("daily_journal_back").performScrollTo().performClick()
        compose.onNodeWithTag("daily_menu").assertExists()
        compose.runOnIdle { org.junit.Assert.assertEquals(0,starts) }
    }

    @Test fun permanentTodayResultPreventsNewPuzzleAfterRecordPruning() {
        val result = DailyResult("2026-11-17","standard-0123456789abcdef","EASY",120000L,false,0,0)
        val state = GameUiState(todayDate = result.date,profile = LocalPlayerData(dailyResults = listOf(result)))
        compose.setContent { SudokuTogetherTheme { SudokuApp(state,polishActions(),{}) } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_today_action").assertDoesNotExist()
        compose.onNodeWithTag("daily_recorded_total").assertTextEquals("1 recorded Daily date completed")
    }

    @Test fun dailyHistoryRemainsReadableAtTwoHundredPercentText() {
        val state = GameUiState(page = Page.HOME, todayDate = "2026-11-17")
        compose.setContent {
            SudokuTogetherTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    SudokuApp(state, polishActions(), {})
                }
            }
        }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_seven_day_summary", useUnmergedTree = true)
            .assertTextEquals("0 / 7")
        compose.onNodeWithTag("daily_seven_day_history", useUnmergedTree = true).assertDoesNotExist()
    }
}
