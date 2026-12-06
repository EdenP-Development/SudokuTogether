package com.playereden.sudokutogether

import com.playereden.sudokutogether.core.ChatLine
import com.playereden.sudokutogether.core.SOLO

internal const val CHAT_PREVIEW_MS = 3000L
internal const val CHAT_CHIME_COOLDOWN_MS = 1200L

/** Only live incoming events qualify; history replay never enters this path. */
internal fun GameUiState.withIncomingPreview(
    previous: GameUiState, line: ChatLine?, clear: Boolean, now: Long
): GameUiState {
    if (clear || communicationMuted || chatVisible || !appForeground || page != Page.PLAY || role == SOLO)
        return copy(incomingPreview = null)
    if (line == null || line.player == role || previous.chat.any { it.id == line.id }) return this
    val canChime = soundEffects && (incomingChimeAt == 0L || now - incomingChimeAt >= CHAT_CHIME_COOLDOWN_MS)
    return copy(incomingPreview = line, incomingPreviewAt = now,
        incomingChimeAt = if (canChime) now else incomingChimeAt)
}
