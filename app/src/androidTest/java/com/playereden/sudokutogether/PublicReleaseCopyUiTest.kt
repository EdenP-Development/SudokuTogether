package com.playereden.sudokutogether

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.playereden.sudokutogether.core.GameRecord
import com.playereden.sudokutogether.core.SOLO
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Public-facing checks without modifying a real player's stored data. */
class PublicReleaseCopyUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun aboutUsesCurrentVersionAndExplainsSafeProgressAndTrustedWifi() {
        compose.setContent {
            SudokuTogetherTheme {
                AboutGame(onDismiss = {})
            }
        }
        compose.onNodeWithTag("about_gridmates").assertExists()
        compose.onNodeWithText("Version ${BuildConfig.VERSION_NAME}").assertExists()
        compose.onNodeWithText("Your progress").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Nearby privacy").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Share game installer").assertDoesNotExist()
        compose.onNodeWithText("Done").performClick()
        // Dismissal is the host callback; the dialog is still composed by
        // this test's fixed input, so no fake navigation is asserted.
    }

    @Test fun installerSharingIsRetiredAndOfficialDownloadGuidanceRemains() {
        compose.setContent { SudokuTogetherTheme { AboutGame {} } }
        compose.onNodeWithText("Getting the game").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Use the official GridMates download page", substring = true)
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Share game installer").assertDoesNotExist()
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        org.junit.Assert.assertNull(context.packageManager.resolveContentProvider(context.packageName + ".files", 0))
    }

    @Test fun bundledFontNoticesAreReadableFromAbout() {
        compose.setContent { SudokuTogetherTheme { AboutGame {} } }
        compose.onNodeWithText("Credits and licenses").performScrollTo().assertIsDisplayed()
        val titles = listOf("Original font collection", "Atkinson Hyperlegible Next", "Courier Prime", "Literata", "Oswald")
        for (title in titles) {
            compose.onNodeWithText(title).performScrollTo().performClick()
            compose.onNodeWithTag("font_license_dialog").assertExists()
            compose.onNodeWithTag("font_license_text").assertTextContains("SIL OPEN FONT LICENSE", substring = true, ignoreCase = true)
            compose.onNodeWithText("Back to About").performClick()
            compose.onNodeWithTag("about_gridmates").assertExists()
        }
    }

    @Test fun bundledSoftwareNoticesAreReadableFromAbout() {
        compose.setContent { SudokuTogetherTheme { AboutGame {} } }
        compose.onNodeWithText("Software licenses").performScrollTo().assertIsDisplayed()
        val titles = listOf("Software attribution", "Apache License 2.0", "Kotlin and JSpecify licenses",
            "Kotlin Coroutines license", "Kotlin Serialization license", "JetBrains Annotations license")
        for (title in titles) {
            compose.onNodeWithText(title).performScrollTo().performClick()
            compose.onNodeWithTag("font_license_dialog").assertExists()
            val text = compose.onNodeWithTag("font_license_text")
            if (title == "Software attribution") {
                // Match the audited Media3 maintenance attribution rather than
                // the superseded standalone ListenableFuture 1.0 dependency.
                for (label in listOf("AndroidX and Jetpack Compose", "Kotlin standard library",
                    "Media3 1.8.0", "Guava 33.3.1-android", "FailureAccess 1.0.2",
                    "ListenableFuture compatibility placeholder", "Apache License 2.0")) {
                    text.assertTextContains(label, substring = true, ignoreCase = true)
                }
            } else text.assertTextContains("Apache License", substring = true, ignoreCase = true)
            compose.onNodeWithText("Back to About").performClick()
        }
    }

    @Test fun expandedRulesStartAtTopAndRemainScrollable() {
        compose.setContent { SudokuTogetherTheme { SudokuHelpDialog({}, null) } }
        compose.onNodeWithText("More rules and controls").performClick()
        compose.onNodeWithText("Board controls").assertIsDisplayed()
        compose.onNodeWithText("Nearby play").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Back to basics").performClick()
        compose.onNodeWithText("More rules and controls").performClick()
        compose.onNodeWithText("Board controls").assertIsDisplayed()
    }

    @Test fun soundtrackSelectionIsExposedAndClickable() {
        var clicked = false
        compose.setContent { SudokuTogetherTheme {
            androidx.compose.foundation.layout.Column {
                SoundtrackChoice("Current track", true, true) {}
                SoundtrackChoice("Other track", false, true) { clicked = true }
            }
        } }
        compose.onNodeWithText("Current track").assertIsSelected()
        compose.onNodeWithText("Other track").assertIsNotSelected().performClick()
        compose.runOnIdle { assertTrue(clicked) }
    }

    @Test fun restorePreviewShowsRealEarnedItemCountForLegacyBackups() {
        val matches = (1..5).map {
            GameRecord("finish-$it", SOLO, "SOLVED", "puzzle-$it", 90_000L, 35, it.toLong(), "EASY")
        }
        // Original Beta 1 backups contain saved records, not an entitlement ledger.
        val preview = BackupPreview("1.0.0-beta.1", 1000L,
            BackupProgress(null, emptyList(), matches), BackupSettings())
        assertTrue(preview.earnedCosmeticCount > 0)
        compose.setContent {
            SudokuTogetherTheme {
                ProgressBackupRestoreDialog(preview, enabled = true, dismiss = {}, restore = {})
            }
        }
        compose.onNodeWithText("Earned Collection items · ${preview.earnedCosmeticCount}")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Back up your current progress first if you might want to keep it.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertExists()
    }

    @Test fun restorePreviewAlsoCountsEntitlementsAfterOldRecordsWereTrimmed() {
        val preview = BackupPreview("1.0.0-beta.2", 1000L,
            BackupProgress(null, emptyList(), emptyList(),
                ownedCosmeticIds = listOf("rose", "woodland_robin")), BackupSettings())
        assertTrue(preview.earnedCosmeticCount == 2)
        compose.setContent {
            SudokuTogetherTheme {
                ProgressBackupRestoreDialog(preview, enabled = true, dismiss = {}, restore = {})
            }
        }
        compose.onNodeWithText("Earned Collection items · 2").performScrollTo().assertIsDisplayed()
    }

    @Test fun progressBackupActionsStayAvailableAtLargeFonts() {
        compose.setContent {
            SudokuTogetherTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    Box(Modifier.width(320.dp).fillMaxHeight()) {
                        ProgressBackupSettings(ProgressBackupUiState(), enabled = true,
                            export = {}, open = {})
                    }
                }
            }
        }
        compose.onNodeWithText("Back up progress").assertIsEnabled()
        compose.onNodeWithText("Restore backup").assertIsEnabled()
        compose.onNodeWithText("Active nearby multiplayer rooms are not included in this backup.")
            .assertExists()
    }
}
