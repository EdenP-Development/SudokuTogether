package com.playereden.sudokutogether

import com.playereden.sudokutogether.core.Appearance
import com.playereden.sudokutogether.core.GridMatesEmote
import org.junit.Assert.*
import org.junit.Test

class CompanionEmotesTest {
    @Test fun foxAndUnsupportedCompanionsKeepAllOriginalExpressions() {
        val looks = listOf(Appearance(), Appearance(portrait="woodland_fox"),
            Appearance(portrait="woodland_rabbit"),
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
    @Test fun owlRoutesAllTwelveDistinctExpressions() {
        val look = Appearance(portrait="woodland_owl")
        assertEquals(CompanionEmotePack.OWL_V1, companionEmotePack(look))
        val drawables = GridMatesEmote.entries.map { emote ->
            assertEquals(emote, GridMatesEmote.fromWire(emote.wireValue))
            val drawable = companionEmoteDrawable(look, emote)
            assertEquals(owlEmoteDrawable(emote), drawable)
            assertNotEquals(foxEmoteDrawable(emote), drawable)
            drawable
        }
        assertEquals(12, drawables.distinct().size)
        assertTrue(drawables.all { it != 0 })
    }
    @Test fun octopusRoutesAllTwelveDistinctExpressions() {
        val look = Appearance(portrait="ocean_octopus")
        assertEquals(CompanionEmotePack.OCTOPUS_V1, companionEmotePack(look))
        val drawables = GridMatesEmote.entries.map { emote ->
            assertEquals(emote, GridMatesEmote.fromWire(emote.wireValue))
            val drawable = companionEmoteDrawable(look, emote)
            assertEquals(octopusEmoteDrawable(emote), drawable)
            assertNotEquals(foxEmoteDrawable(emote), drawable)
            assertNotEquals(owlEmoteDrawable(emote), drawable)
            drawable
        }
        assertEquals(12, drawables.distinct().size)
        assertTrue(drawables.all { it != 0 })
    }
    @Test fun honeybeeRoutesAllTwelveDistinctExpressions() {
        val look = Appearance(portrait="garden_honeybee")
        assertEquals(CompanionEmotePack.HONEYBEE_V1, companionEmotePack(look))
        val drawables = GridMatesEmote.entries.map { emote ->
            assertEquals(emote, GridMatesEmote.fromWire(emote.wireValue))
            val drawable = companionEmoteDrawable(look, emote)
            assertEquals(honeybeeEmoteDrawable(emote), drawable)
            assertNotEquals(foxEmoteDrawable(emote), drawable)
            assertNotEquals(owlEmoteDrawable(emote), drawable)
            assertNotEquals(octopusEmoteDrawable(emote), drawable)
            drawable
        }
        assertEquals(12, drawables.distinct().size)
        assertTrue(drawables.all { it != 0 })
    }
    @Test fun cowRoutesAllTwelveDistinctExpressions() {
        val look = Appearance(portrait="farm_cow")
        assertEquals(CompanionEmotePack.COW_V1, companionEmotePack(look))
        val drawables = GridMatesEmote.entries.map { emote ->
            assertEquals(emote, GridMatesEmote.fromWire(emote.wireValue))
            val drawable = companionEmoteDrawable(look, emote)
            assertEquals(cowEmoteDrawable(emote), drawable)
            assertNotEquals(foxEmoteDrawable(emote), drawable)
            assertNotEquals(owlEmoteDrawable(emote), drawable)
            assertNotEquals(octopusEmoteDrawable(emote), drawable)
            assertNotEquals(honeybeeEmoteDrawable(emote), drawable)
            drawable
        }
        assertEquals(12, drawables.distinct().size)
        assertTrue(drawables.all { it != 0 })
    }
    @Test fun opticalSizingIsBoundedAndFallbackKeepsFoxSizing() {
        for (portrait in listOf("woodland_owl", "ocean_octopus")) {
            val look = Appearance(portrait = portrait)
            assertEquals(56, companionEmoteSizeDp(look, history = false))
            assertEquals(80, companionEmoteSizeDp(look, history = true))
        }
        for (portrait in listOf("woodland_fox", "garden_honeybee", "farm_cow", "future_unknown")) {
            val look = Appearance(portrait = portrait)
            assertEquals(48, companionEmoteSizeDp(look, history = false))
            assertEquals(72, companionEmoteSizeDp(look, history = true))
        }
    }

    @Test fun allFivePacksHaveSixtyDistinctDrawables() {
        val portraits = listOf("woodland_fox", "woodland_owl", "ocean_octopus", "garden_honeybee", "farm_cow")
        val drawables = portraits.flatMap { portrait ->
            GridMatesEmote.entries.map { companionEmoteDrawable(Appearance(portrait=portrait), it) }
        }
        assertEquals(60, drawables.size)
        assertEquals(60, drawables.distinct().size)
        assertTrue(drawables.all { it != 0 })
    }
}
