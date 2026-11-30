package com.playereden.sudokutogether

import android.content.ContentValues
import android.graphics.Bitmap
import android.provider.MediaStore
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.sudokutogether.core.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Synthetic room snapshots exercise the real chat sheet, not network transport. */
class Beta4CompanionVisualTest {
    @get:Rule val compose = createComposeRule()
    private val portraits = listOf("woodland_fox", "woodland_owl", "ocean_octopus", "garden_honeybee", "farm_cow")

    private fun capture(name: String) {
        compose.waitForIdle()
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        automation.waitForIdle(350, 5000)
        automation.takeScreenshot()?.recycle()
        Thread.sleep(250)
        val bitmap = requireNotNull(automation.takeScreenshot())
        val resolver = instrument.targetContext.contentResolver
        val uri = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$name.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GridMates-Beta4-Companions")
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

    @Test fun allCompanionsSendStableExpressionsAndRenderIncomingHistory() {
        val base = polishState()
        val state = mutableStateOf(base)
        val sent = mutableListOf<String>()
        compose.setContent { SudokuTogetherTheme {
            key(state.value.appearance.portrait) {
                RoomChatSheet(state.value, polishActions(send = sent::add), {})
            }
        } }
        for (portrait in portraits) {
            val look = Appearance(portrait = portrait)
            compose.runOnIdle {
                state.value = base.copy(appearance = look, snapshot = requireNotNull(base.snapshot).copy(
                    hostAppearance = look, guestAppearance = look),
                    chat = listOf(ChatLine("incoming-$portrait", GUEST, GridMatesEmote.HAPPY.wireValue, 1)))
            }
            compose.onNodeWithTag("quick_chat_history").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("chat_emote_happy").assertIsDisplayed()
            capture("$portrait-history")
            compose.onNodeWithTag("quick_chat_emotes").performScrollTo().performClick()
            compose.onNodeWithTag("emote_happy").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("emote_3_columns_row_0").assertExists()
            capture("$portrait-picker-top")
            for (emote in GridMatesEmote.entries) {
                compose.onNodeWithTag("emote_" + emote.id).performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
            }
            capture("$portrait-picker-bottom")
        }
        compose.runOnIdle {
            assertEquals(portraits.flatMap { GridMatesEmote.entries.map { it.wireValue } }, sent)
            state.value = state.value.copy(appearance = Appearance(portrait = "future_unknown"))
            assertEquals(CompanionEmotePack.FOX_V1, companionEmotePack(state.value.appearance))
        }
        compose.onNodeWithTag("quick_chat_emotes").performScrollTo().performClick()
        compose.onNodeWithTag("emote_happy").performScrollTo().assertIsDisplayed()
        capture("fallback-picker")
    }

    @Test fun largeTextCowPickerRemainsReachable() {
        val sent = mutableListOf<String>()
        compose.setContent { SudokuTogetherTheme {
            RoomChatSheet(polishState().copy(appearance = Appearance(portrait = "farm_cow")),
                polishActions(send = sent::add), {})
        } }
        compose.onNodeWithTag("quick_chat_emotes").performScrollTo().performClick()
        compose.onNodeWithTag("emote_happy").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("emote_2_columns_row_0").assertExists()
        compose.onNodeWithTag("emote_3_columns_row_0").assertDoesNotExist()
        assertEquals(2f, InstrumentationRegistry.getInstrumentation().targetContext.resources.configuration.fontScale, 0.01f)
        capture("large-text-top")
        for (emote in GridMatesEmote.entries) {
            compose.onNodeWithTag("emote_" + emote.id).performScrollTo().assertIsDisplayed().performClick()
        }
        capture("large-text-bottom")
        compose.runOnIdle { assertEquals(GridMatesEmote.entries.map { it.wireValue }, sent) }
    }
}
