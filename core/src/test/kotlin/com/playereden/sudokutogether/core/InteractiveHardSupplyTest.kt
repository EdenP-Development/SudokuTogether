package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random
import java.util.concurrent.CancellationException

class InteractiveHardSupplyTest {
    private fun hardSeed(): Long = (2001L..2048L).first {
        HumanSudoku.assess(Sudoku.generate(it,24)).grade == HumanSudoku.Grade.HARD
    }

    @Test fun secondBatchRetainsExactGradeAndRecentExclusion() {
        val good = hardSeed()
        val blocked = Sudoku.generate(good,24)
        val other = (2049L..3000L).first {
            val p = Sudoku.generate(it,24)
            p.id != blocked.id && HumanSudoku.assess(p).grade == HumanSudoku.Grade.HARD
        }
        var calls = 0
        val result = PuzzleSupply.nextInteractiveHard(listOf(blocked.id), {
            if (++calls <= 200) good else other
        })
        assertEquals(201,calls)
        assertNotEquals(blocked.id,result.puzzle.id)
        assertEquals(HumanSudoku.Grade.HARD,result.assessment.grade)
        assertEquals(1,Sudoku.solutionCount(result.puzzle.clues))
    }

    @Test fun exhaustionIsBounded() {
        val seed = hardSeed()
        val blocked = Sudoku.generate(seed,24)
        var calls = 0
        try {
            PuzzleSupply.nextInteractiveHard(listOf(blocked.id), { calls++; seed })
            fail("Must reject repeated puzzle")
        } catch (e: IllegalStateException) {
            assertTrue(e.message.orEmpty().contains("no saved puzzle was replaced"))
        }
        assertEquals(400,calls)
    }

    @Test fun cancellationStopsBeforeNextCandidateOrReturn() {
        val seed = hardSeed()
        var calls = 0
        var checks = 0
        assertThrows(CancellationException::class.java) {
            PuzzleSupply.nextInteractiveHard(emptyList(), { calls++; seed }) {
                if (++checks == 2) throw CancellationException("cancelled")
            }
        }
        assertEquals(1,calls)
        val blocked = Sudoku.generate(seed,24)
        calls = 0
        checks = 0
        assertThrows(CancellationException::class.java) {
            PuzzleSupply.nextInteractiveHard(listOf(blocked.id), { calls++; seed }) {
                if (++checks == 201) throw CancellationException("cancelled")
            }
        }
        assertEquals(200,calls)
    }

    @Test fun independentSample() {
        if (System.getenv("GRIDMATES_HARD_RECOVERY_AUDIT") != "1") return
        val rng = Random(60209127L)
        var recent = emptyList<String>()
        var failures = 0
        var recovered = 0
        val ids = mutableSetOf<String>()
        repeat(1000) { index ->
            var attempts = 0
            val start = System.nanoTime()
            val result = try {
                PuzzleSupply.nextInteractiveHard(recent,{ attempts++; rng.nextLong() })
            } catch (e: IllegalStateException) {
                assertEquals(400,attempts)
                assertTrue(e.message.orEmpty().contains("no saved puzzle was replaced"))
                null
            }
            val elapsed = (System.nanoTime()-start)/1000
            if (result == null) failures++ else {
                assertTrue(result.assessment.uniqueSolution && result.assessment.logicallySolved)
                assertEquals(HumanSudoku.Grade.HARD,result.assessment.grade)
                assertEquals(1,Sudoku.solutionCount(result.puzzle.clues))
                assertFalse(result.puzzle.id in recent)
                if (attempts > 200) recovered++
                recent = PuzzleSupply.remember(recent,result.puzzle.id)
                ids.add(result.puzzle.id)
            }
            println("HARD_INTERACTIVE,$index,$attempts,${if(result==null) "EXHAUSTED" else "OK"},$elapsed")
        }
        println("HARD_INTERACTIVE_SUMMARY,failures=$failures,recovered=$recovered,distinctIds=${ids.size}")
        assertEquals("Independent sample must not exhaust",0,failures)
    }
}
