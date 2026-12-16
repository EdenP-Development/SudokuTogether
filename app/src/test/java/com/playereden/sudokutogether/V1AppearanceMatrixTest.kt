package com.playereden.sudokutogether

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.playereden.sudokutogether.core.Appearance
import com.playereden.sudokutogether.core.Cosmetics
import org.junit.Assert.*
import org.junit.Test

/** Exhaustive registered appearance compatibility, not a glyph rendering or device test. */
class V1AppearanceMatrixTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
    }

    @Test fun everyAppearanceCombinationResolvesAndKeepsReadableDigitsAndNotes() {
        var combinations = 0
        for (board in Cosmetics.boards) {
            val palette = boardPalette(board.id)
            val surfaces = listOf(palette.fill, palette.selectedCell, palette.partnerCell,
                palette.matchingNumberCell, palette.relatedCell)
            for (ink in Cosmetics.inks) {
                val authored = inkFor(ink.id, palette.dark)
                for (font in Cosmetics.fonts) {
                    val appearance = Appearance(board = board.id, ink = ink.id, font = font.id)
                    assertTrue(Cosmetics.valid(appearance))
                    assertEquals(appearance, Cosmetics.accessible(appearance, emptyList(), Cosmetics.knownIds))
                    assertEquals(appearance, appearance.withNumberDisplay(false))
                    assertEquals(appearance.copy(ink = "forest", font = "clear"), appearance.withNumberDisplay(true))
                    assertNotNull(fontFor(font.id))
                    for (background in surfaces) {
                        assertTrue("$appearance digit on $background",
                            contrast(legibleBoardDigitInk(authored, background, palette), background) >= 4.49f)
                        assertTrue("$appearance note on $background",
                            contrast(pencilNoteInk(authored, background, palette), background) >= 4.5f)
                    }
                    for (background in surfaces + palette.conflictCell) {
                        assertTrue("$appearance conflict on $background",
                            contrast(conflictDigitInk(background, palette), background) >= 4.5f)
                        assertTrue("$appearance crossed-off note on $background",
                            contrast(crossedOffNoteInk(background, palette), background) >= 4.5f)
                    }
                    combinations++
                }
            }
        }
        assertEquals(990, combinations)
    }
}
