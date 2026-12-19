package com.playereden.sudokutogether

import android.content.ContentValues
import android.graphics.Bitmap
import android.provider.MediaStore
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.sudokutogether.core.*
import org.junit.Rule
import org.junit.Test

/** Synthetic screenshots only. No owner data, no changes to production behavior. */
class Beta3VisualCaptureTest {
    @get:Rule val compose = createComposeRule()

    private fun capture(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val automation = instrumentation.uiAutomation
        automation.waitForIdle(350, 5000)
        // Allow the compositor to present the frame after semantic idle.
        automation.takeScreenshot()?.recycle()
        Thread.sleep(250)
        val bitmap = requireNotNull(automation.takeScreenshot())
        saveCapture(name, bitmap)
    }

    private fun saveCapture(name: String, bitmap: Bitmap) {
        val resolver = InstrumentationRegistry.getInstrumentation().targetContext.contentResolver
        val uri = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$name.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GridMates-Beta3-Visual")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }))
        try {
            requireNotNull(resolver.openOutputStream(uri)).use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            resolver.update(uri, ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }, null, null)
        } catch (error: Throwable) {
            resolver.delete(uri, null, null)
            throw error
        } finally { bitmap.recycle() }
    }

    @Test fun resultCardVisualEvidence() {
        // Synthetic completion only: no player names, real records or puzzle data.
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val puzzle = Puzzle("synthetic-card-puzzle", List(81) { 0 }, "HARD")
        val saved = SoloProgress("synthetic-card", puzzle, List(81) { Cell() }, 100L,
            elapsedMs = 866_000L, moves = 57, finishedAtMs = 866_100L)
        val solo = ResultCardData.from(saved, saved.id, false)!!
        val dailySaved = saved.copy(hintsUsed = 2, checksUsed = 1,
            puzzle = puzzle.copy(difficulty = "MEDIUM"), elapsedMs = 402_000L)
        val daily = ResultCardData.from(dailySaved, dailySaved.id, true)!!
        saveCapture("25-solo-result-png", ResultCardExport.render(context, solo))
        saveCapture("26-daily-result-png", ResultCardExport.render(context, daily))
        val state = androidx.compose.runtime.mutableStateOf(GameUiState(page = Page.PLAY, role = SOLO,
            snapshot = saved.snapshot(), finishedSolo = saved))
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, polishActions(), {}) } }
        compose.onNodeWithTag("finish_share_result").assertIsDisplayed().performClick()
        compose.waitUntil(timeoutMillis = 10000) {
            compose.onAllNodesWithTag("result_card_image").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("result_card_share_image").assertIsDisplayed().assertIsEnabled()
        capture("27-solo-result-preview")
        compose.onNodeWithTag("result_card_cancel").performClick()
        compose.onNodeWithTag("finish_next_puzzle").assertIsDisplayed()
        compose.runOnIdle {
            state.value = state.value.copy(snapshot = dailySaved.snapshot(), finishedSolo = dailySaved,
                dailyDate = "2027-01-01", todayDate = "2027-01-01")
        }
        compose.onNodeWithTag("finish_share_result").performClick()
        compose.waitUntil(timeoutMillis = 10000) {
            compose.onAllNodesWithTag("result_card_image").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("result_card_share_image").assertIsDisplayed().assertIsEnabled()
        capture("28-daily-result-preview")
        compose.onNodeWithTag("result_card_cancel").performClick()
        compose.onNodeWithTag("finish_next_puzzle").assertTextContains("Back home")
    }

    @Test fun home() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(GameUiState(), polishActions(), {}) } }
        compose.onNodeWithTag("home_wordmark").assertIsDisplayed()
        capture("01-home")
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_today_action").assertIsDisplayed()
        capture("01b-daily-menu")
    }

    @Test fun annualEventActive() {
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(todayDate = "2027-01-01"), polishActions(), {})
        } }
        compose.onNodeWithTag("daily_challenge").performScrollTo().performClick()
        compose.onNodeWithTag("daily_event_active").performScrollTo().assertIsDisplayed()
        capture("22-daily-event-active")
        compose.onNodeWithTag("daily_today_action").performScrollTo().assertIsEnabled()
    }

    @Test fun incompatibleNearbyNotice() {
        var attempts = 0
        val room = NearbyRoom("GridMates puzzle A7F291", "192.168.1.20", 41421,
            requiresCode = false, protocolVersion = WIRE_PROTOCOL_VERSION + 1)
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(page = Page.JOIN, rooms = listOf(room)), polishActions(join = { _, _ -> attempts++ }), {})
        } }
        compose.onNodeWithText("Update needed — tap for help").assertIsDisplayed()
        capture("23-nearby-incompatible")
        compose.onNodeWithText(room.name).performClick()
        compose.onNodeWithText("An update may be needed").assertIsDisplayed()
        capture("24-nearby-update-help")
        compose.onNodeWithText("Back").performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals(0, attempts) }
    }

    @Test fun profileAndNames() {
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(page = Page.PROFILE, name = "Happy Maple Fox"), polishActions(), {})
        } }
        compose.onNodeWithTag("profile_player_card").assertIsDisplayed()
        capture("02-profile")
        compose.onNodeWithText("Name Collection").performScrollTo().performClick()
        compose.onNodeWithTag("name_album_slot_first").performScrollTo().assertIsDisplayed()
        capture("03-name-collection")
        compose.onNodeWithText("Build your name").performScrollTo().performClick()
        compose.onNodeWithTag("name_preview").assertExists()
        capture("04-name-builder")
        compose.onNodeWithTag("name_first_picker").performScrollTo().performClick()
        compose.onNodeWithTag("name_option_first.happy").assertIsSelected()
        capture("05-name-dropdown")
    }

    @Test fun collectionAndSettings() {
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {})
        } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_WOODLAND").performScrollTo().assertIsDisplayed()
        capture("06a-albums")
        compose.onNodeWithTag("collection_album_WOODLAND").performClick()
        compose.onNodeWithTag("portrait_woodland_fox").performScrollTo().assertIsDisplayed()
        capture("06b-woodland-album")
        compose.onNodeWithTag("collection_album_back").performScrollTo().performClick()
        compose.onNodeWithTag("collection_ownership_AVAILABLE").performScrollTo().performClick()
        compose.onNodeWithTag("collection_available_gallery").performScrollTo().assertIsDisplayed()
        capture("06-available-icons")
        compose.onNodeWithText("Numbers").performScrollTo().performClick()
        compose.onNodeWithText("Number fonts").performScrollTo().performClick()
        compose.onNodeWithTag("cosmetic_font_clear").performScrollTo().assertIsDisplayed()
        capture("07-number-fonts")
        compose.onNodeWithTag("nav_settings").performClick()
        compose.onNodeWithText("Clean pencil marks").performScrollTo().assertIsDisplayed()
        capture("08-settings")
    }

    @Test fun expandedFarmAndSpaceAlbums() {
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(page = Page.PROFILE, profile = LocalPlayerData(records = List(3) { GameRecord("visual-earned-$it", COOP, "SOLVED", "p-$it", 1000, 1, 1000) })), polishActions(), {})
        } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_FARM").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_farm_duck").performScrollTo().assertIsDisplayed()
        capture("17-farm-expanded")
        compose.onNodeWithTag("portrait_farm_tractor").performScrollTo().performClick()
        compose.onNodeWithText("Close").assertIsDisplayed()
        capture("18-farm-tractor-preview")
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("collection_album_back").performScrollTo().performClick()
        compose.onNodeWithTag("collection_album_SPACE").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_space_astronaut").performScrollTo().assertIsDisplayed()
        capture("19-space-album")
        compose.onNodeWithTag("portrait_space_astronaut").performClick()
        compose.onNodeWithText("Use icon").assertIsDisplayed()
        capture("20-space-astronaut-preview")
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("portrait_space_galaxy").performScrollTo().performClick()
        compose.onNodeWithText("Close").assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        capture("21-space-galaxy-locked")
        compose.onNodeWithText("Close").performClick()
    }

    @Test fun boardAndFocusedCoach() {
        val clues = List(81) { 0 }.toMutableList().apply { this[15] = 9; this[28] = 4 }
        val values = clues.toMutableList().apply { this[16] = 9; this[31] = 4; this[37] = 4 }
        val puzzle = Puzzle("visual-conflicts", clues, "EASY")
        val snapshot = Snapshot("visual-conflicts", "visual", puzzle, values.map { Cell(it) }, mode = SOLO)
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(GameUiState(page = Page.PLAY, role = SOLO, snapshot = snapshot,
                selected = 16), polishActions(), {})
        } }
        // SudokuApp's entry review is verified separately below using the actual dialog.
        compose.onNodeWithTag("board_frame").assertExists()
        capture("09-gameplay")
    }

    @Test fun focusedCoach() {
        val clues = List(81) { 0 }.toMutableList().apply { this[15] = 9; this[28] = 4 }
        val values = clues.toMutableList().apply { this[16] = 9; this[31] = 4 }
        val puzzle = Puzzle("visual-coach", clues, "EASY")
        val snapshot = Snapshot("visual-coach", "visual", puzzle, values.map { Cell(it) }, mode = SOLO)
        val check = SudokuAssistance.EntryCheck(SudokuAssistance.CheckKind.CONFLICT, 16, setOf(15,16))
        compose.setContent { SudokuTogetherTheme {
            PuzzleCoachDialog(GameUiState(page = Page.PLAY, role = SOLO, snapshot = snapshot,
                selected = 16, entryCheck = check), polishActions())
        } }
        compose.onNodeWithTag("coach_entry_review_board").assertExists()
        compose.onNodeWithTag("coach_cell_15").assertExists()
        capture("10-focused-coach")
    }
    @Test fun littleCooGiftPresentation() {
        // Synthetic ownership for native visual evidence; no public campaign activation.
        val state = androidx.compose.runtime.mutableStateOf(GameUiState(
            page = Page.PROFILE, name = "Happy Maple Fox",
            profile = LocalPlayerData(ownedCosmeticIds = GiftCosmetics.pigeonPack),
            appearance = Appearance(portrait = "gift_pigeon_friend")))
        compose.setContent { SudokuTogetherTheme {
            SudokuApp(state.value, polishActions(), {}, settingsExtra = {
                GiftRedeemSettings(feedback = null, enabled = true, redeem = {})
            })
        } }
        compose.onNodeWithTag("profile_player_card").assertIsDisplayed()
        capture("11-gift-equipped-profile")
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_GIFTS").performScrollTo().assertIsDisplayed()
        capture("12-gift-album-entry")
        compose.onNodeWithTag("collection_album_GIFTS").performClick()
        compose.onNodeWithTag("portrait_gift_pigeon_friend").performScrollTo().assertIsDisplayed()
        capture("13-gift-pack")
        compose.onNodeWithTag("portrait_gift_pigeon_friend").performClick()
        compose.onNodeWithText("Close").assertIsDisplayed()
        capture("14-gift-portrait-preview")
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("cosmetic_emblem_gift_cozy_heart").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").assertIsDisplayed()
        capture("15-gift-emblem-preview")
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("nav_settings").performClick()
        compose.onNodeWithTag("gift_redeem_button").performScrollTo().assertIsDisplayed()
        capture("16-gift-settings")
    }
}
