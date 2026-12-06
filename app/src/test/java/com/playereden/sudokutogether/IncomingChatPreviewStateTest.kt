package com.playereden.sudokutogether

import com.playereden.sudokutogether.core.*
import org.junit.Assert.*
import org.junit.Test

class IncomingChatPreviewStateTest {
    private val base = GameUiState(page = Page.PLAY, role = HOST)
    private val first = ChatLine("first", GUEST, "Yes", 1)
    private val second = ChatLine("second", GUEST, "No", 2)
    @Test fun liveIncomingShowsAndChimesWithCooldown() {
        val one = base.withIncomingPreview(base, first, false, 1000)
        assertEquals(first, one.incomingPreview)
        assertEquals(1000L, one.incomingChimeAt)
        val two = one.withIncomingPreview(one, second, false, 1500)
        assertEquals(second, two.incomingPreview)
        assertEquals(1000L, two.incomingChimeAt)
        val three = two.withIncomingPreview(two, first.copy(id = "third"), false, 2300)
        assertEquals(2300L, three.incomingChimeAt)
    }
    @Test fun mutedOpenBackgroundReplayAndOwnMessageNeverNotify() {
        for (state in listOf(base.copy(communicationMuted = true), base.copy(chatVisible = true),
            base.copy(appForeground = false), base.copy(role = SOLO), base.copy(page = Page.HOME))) {
            assertNull(state.withIncomingPreview(state, first, false, 1000).incomingPreview)
        }
        assertNull(base.withIncomingPreview(base, first, true, 1000).incomingPreview)
        assertNull(base.withIncomingPreview(base, first.copy(player = HOST), false, 1000).incomingPreview)
        assertNull(base.withIncomingPreview(base.copy(chat = listOf(first)), first, false, 1000).incomingPreview)
        val silent = base.copy(soundEffects = false).withIncomingPreview(base, first, false, 1000)
        assertEquals(first, silent.incomingPreview)
        assertEquals(0L, silent.incomingChimeAt)
    }
}
