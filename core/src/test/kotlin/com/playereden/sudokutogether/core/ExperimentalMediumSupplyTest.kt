package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class ExperimentalMediumSupplyTest {
    @Test fun knownCandidateAndBoundedRejection() {
        val p=ExperimentalMediumSupply.next(emptyList(), {21002L}, 1)
        assertEquals("MEDIUM",p.difficulty)
        assertEquals(Sudoku.generate(21002L,30).clues,p.clues)
        var attempts=0
        try {
            ExperimentalMediumSupply.next(listOf(p.id), {attempts++;21002L},3)
            fail("Repeated candidate accepted")
        } catch(e: IllegalStateException) {
            assertEquals(3,attempts)
        }
    }

    @Test fun independentSeedSupply() {
        val rng=Random(910827L)
        var recent=emptyList<String>()
        var total=0
        var peak=0
        repeat(100) {
            var attempts=0
            val p=ExperimentalMediumSupply.next(recent,{attempts++;rng.nextLong()})
            assertFalse(p.id in recent)
            assertEquals("MEDIUM",p.difficulty)
            val a=HumanSudoku.assess(p)
            assertEquals(HumanSudoku.Grade.EASY,a.grade)
            assertTrue(a.uniqueSolution && a.logicallySolved)
            assertTrue(ExperimentalMediumSupply.meanSingles(p,a)!! in 6.0..9.0)
            recent=PuzzleSupply.remember(recent,p.id)
            total+=attempts
            peak=maxOf(peak,attempts)
        }
        println("Experimental Medium: 100 accepted, totalAttempts=$total, maxAttempts=$peak")
    }
}
