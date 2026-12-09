package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

/** Opt-in descriptive baseline; never changes production generation or saved data. */
class LongevityAuditTest {
    @Test fun actualSuppliers() {
        if (System.getenv("GRIDMATES_LONGEVITY_AUDIT") != "1") return
        val samples = (System.getenv("GRIDMATES_LONGEVITY_SAMPLES")?.toIntOrNull() ?: 100)
        val days = (System.getenv("GRIDMATES_LONGEVITY_DAYS")?.toIntOrNull() ?: 366)
        require(samples in 1..1000 && days in 1..3653)
        println("LONG_HEADER,mode,index,date,attempts,status,id,clues,grade,techniques,mask,elapsedMicros")
        for ((mode, grade) in listOf(
            "EASY" to HumanSudoku.Grade.EASY,
            "SOLO_MEDIUM" to HumanSudoku.Grade.MEDIUM,
            "LEGACY_MEDIUM" to HumanSudoku.Grade.MEDIUM,
            "HARD" to HumanSudoku.Grade.HARD)) {
            val rng = Random(82417L + mode.hashCode())
            var recent = emptyList<String>()
            repeat(samples) { index ->
                var attempts = 0
                val seed: () -> Long = { attempts++; rng.nextLong() }
                val start = System.nanoTime()
                val p = try {
                    if (mode == "SOLO_MEDIUM") ExperimentalMediumSupply.next(recent, seed)
                    else PuzzleSupply.nextRated(grade, recent, seed).puzzle
                } catch (e: IllegalStateException) {
                    assertEquals(PuzzleSupply.MAX_RATED_ATTEMPTS, attempts)
                    println("LONG,$mode,$index,,$attempts,EXHAUSTED,,,,,,${(System.nanoTime()-start)/1000}")
                    null
                }
                if (p != null) {
                    val elapsed = (System.nanoTime()-start)/1000
                    assertFalse(p.id in recent)
                    val a = HumanSudoku.assess(p)
                    assertEquals(grade.name, p.difficulty)
                    assertTrue(a.uniqueSolution && a.logicallySolved)
                    if (mode == "SOLO_MEDIUM") {
                        assertEquals(HumanSudoku.Grade.EASY, a.grade)
                        assertTrue(ExperimentalMediumSupply.meanSingles(p,a)!! in 6.0..9.0)
                    } else assertEquals(grade, a.grade)
                    record(mode,index,"",attempts.toString(),p,a,elapsed)
                    recent = PuzzleSupply.remember(recent,p.id)
                }
            }
        }
        val startDate = LocalDate.of(2027,1,1)
        repeat(days) { index ->
            val date = startDate.plusDays(index.toLong()).toString()
            val start = System.nanoTime()
            val p = DailyChallenge.puzzle(date)
            val elapsed = (System.nanoTime()-start)/1000
            assertEquals(p, DailyChallenge.puzzle(date))
            val a = HumanSudoku.assess(p)
            assertEquals("EASY",p.difficulty)
            assertEquals(HumanSudoku.Grade.EASY,a.grade)
            record("DAILY",index,date,"",p,a,elapsed)
        }
    }

    private fun record(mode: String, index: Int, date: String, attempts: String,
                       p: Puzzle, a: HumanSudoku.Assessment, elapsed: Long) {
        assertEquals(81,p.clues.size)
        assertTrue(p.clues.all { it in 0..9 })
        assertEquals(1,Sudoku.solutionCount(p.clues))
        assertTrue(a.uniqueSolution && a.logicallySolved)
        val techniques = a.steps.groupingBy { it.technique.name }.eachCount()
            .toSortedMap().entries.joinToString(";") { "${it.key}:${it.value}" }
        val mask = p.clues.joinToString("") { if (it == 0) "0" else "1" }
        println(listOf("LONG",mode,index,date,attempts,"OK",p.id,
            p.clues.count { it != 0 },a.grade,techniques,mask,elapsed).joinToString(","))
    }
}
