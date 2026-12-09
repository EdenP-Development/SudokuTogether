package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Compare bounded recovery policies on the identical failed request streams.
 * Recovery uses a separate RNG so the historical baseline remains reproducible.
 */
class HardRecoveryAuditTest {
    @Test fun replayExhaustedRequests() {
        if (System.getenv("GRIDMATES_HARD_RECOVERY_AUDIT") != "1") return
        val grade = HumanSudoku.Grade.HARD
        val baseline = Random(82417L + "HARD".hashCode())
        var recent = emptyList<String>()
        val failures = mutableListOf<Int>()
        repeat(1000) { index ->
            var attempts = 0
            val consumed = mutableListOf<Long>()
            val original = try {
                PuzzleSupply.nextRated(grade, recent, {
                    attempts++
                    baseline.nextLong().also { consumed.add(it) }
                }).puzzle
            } catch (e: IllegalStateException) {
                assertEquals(200, attempts)
                assertTrue(e.message.orEmpty().contains("Could not generate a fresh hard"))
                null
            }
            if (original != null) {
                recent = PuzzleSupply.remember(recent, original.id)
            } else {
                failures.add(index)
                // Identical fresh candidate seeds across policies; independent
                // from baseline RNG so later historical requests stay unchanged.
                val recovery = Random(consumed.last() xor 0x4c4f4e47303241L)
                val seeds = List(200) { recovery.nextLong() }
                for (policy in listOf("FLOOR24", "MIXED_24_25_26")) {
                    var extra = 0
                    var accepted: Puzzle? = null
                    val start = System.nanoTime()
                    for (seed in seeds) {
                        val floor = if (policy == "FLOOR24") 24 else 24 + extra % 3
                        extra++
                        val puzzle = Sudoku.generate(seed, floor)
                        if (puzzle.id in recent) continue
                        val assessment = HumanSudoku.assess(puzzle)
                        if (assessment.logicallySolved && assessment.grade == grade) {
                            assertTrue(assessment.uniqueSolution)
                            assertEquals(1, Sudoku.solutionCount(puzzle.clues))
                            accepted = puzzle.copy(difficulty = grade.name)
                            break
                        }
                    }
                    println(listOf("HARD_RECOVERY",index,policy,extra,
                        if (accepted == null) "EXHAUSTED" else "OK",
                        accepted?.id.orEmpty(),accepted?.clues?.count { it != 0 } ?: 0,
                        (System.nanoTime()-start)/1000).joinToString(","))
                }
            }
        }
        assertEquals(listOf(307,553,615,775,877,878), failures)
        println("HARD_BASELINE_FAILURES," + failures.joinToString(","))
    }
}
