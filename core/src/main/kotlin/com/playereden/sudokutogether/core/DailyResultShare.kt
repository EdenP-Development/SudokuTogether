package com.playereden.sudokutogether.core

/** Portable, self-reported result text. Never includes a board, solution or player identity. */
object DailyResultShare {
    fun format(result: DailyResult): String {
        DailyLedger.validate(listOf(result))
        val seconds = result.elapsedMs / 1000
        val time = "${seconds / 60}:${(seconds % 60).toString().padStart(2,'0')}"
        val grade = result.difficulty.lowercase(java.util.Locale.ROOT).replaceFirstChar { it.uppercase() }
        return listOf(
            "GridMates: Sudoku — Daily",
            "${result.date} · $grade",
            "Time: $time",
            "Hints: ${result.hintsUsed} · Checks: ${result.checksUsed}",
            if (result.assisted) "Assisted" else "Unassisted",
            "Puzzle: ${result.puzzleId}",
            "Offline, self-reported result"
        ).joinToString("\n")
    }
}
