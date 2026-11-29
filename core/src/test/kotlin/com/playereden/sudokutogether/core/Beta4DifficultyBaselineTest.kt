package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

/** Opt-in offline baseline; no production changes. */
class Beta4DifficultyBaselineTest {
    @Test fun baseline() {
        if (System.getenv("GRIDMATES_DIFFICULTY_AUDIT") != "1") return
        println("floor,seed,grade,solved,unique,clues,placements,eliminations,highest,techniques,elapsedMicros")
        for (floor in listOf(36, 29, 24)) {
            for (seed in 10001L..10334L) {
                val start = System.nanoTime()
                val puzzle = Sudoku.generate(seed, floor)
                val a = HumanSudoku.assess(puzzle)
                val elapsed = (System.nanoTime() - start) / 1000
                assertTrue("Nonunique seed $seed floor $floor", a.uniqueSolution)
                val counts = a.steps.groupingBy { it.technique }.eachCount()
                val techniques = counts.entries.sortedBy { it.key.name }.joinToString(";") { "${it.key.name}:${it.value}" }
                println(listOf(floor, seed, a.grade, a.logicallySolved, a.uniqueSolution,
                    puzzle.clues.count { it != 0 }, a.placements, a.steps.size - a.placements,
                    a.highestTechnique?.name ?: "NONE", techniques, elapsed).joinToString(","))
            }
        }
    }
}
