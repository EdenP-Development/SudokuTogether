package com.playereden.sudokutogether

import com.playereden.sudokutogether.core.Appearance
import com.playereden.sudokutogether.core.GridMatesEmote
import org.junit.Assert.*
import org.junit.Test

class CompanionEmotesTest {
    @Test fun foxAndUnsupportedCompanionsKeepAllOriginalExpressions() {
        val looks = listOf(Appearance(), Appearance(portrait="woodland_fox"),
            Appearance(portrait="woodland_owl"), Appearance(portrait="woodland_rabbit"),
            Appearance(portrait="future_unknown"))
        for (look in looks) {
            assertEquals(CompanionEmotePack.FOX_V1, companionEmotePack(look))
            val drawables = GridMatesEmote.entries.map { emote ->
                assertEquals(emote, GridMatesEmote.fromWire(emote.wireValue))
                assertEquals(foxEmoteDrawable(emote), companionEmoteDrawable(look, emote))
                companionEmoteDrawable(look, emote)
            }
            assertEquals(12, drawables.distinct().size)
            assertTrue(drawables.all { it != 0 })
        }
    }
}
