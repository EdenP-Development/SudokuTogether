package com.playereden.sudokutogether.core

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Versioned Daily contract for A Year of Puzzles;
 * existing DailyChallenge.puzzle remains the v1 implementation.
 * Changes to generation dependencies require golden-fixture verification.
 */
object DailySchedule {
    const val LEGACY = 1
    const val HYBRID = 2
    // Owner-approved local calendar launch. Preserve v1 before this boundary.
    val RELEASE_ACTIVATION_DATE: String? = "2027-01-01"

    fun daysUntilActivation(date: String, activationDate: String? = RELEASE_ACTIVATION_DATE): Long? {
        val today = parse(date)
        return activationDate?.let { java.time.temporal.ChronoUnit.DAYS.between(today, parse(it)).coerceAtLeast(0L) }
    }
    private const val SALT = "SudokuTogether/daily-v2/"
    private const val HARD_ATTEMPTS = 1600

    fun versionFor(date: String, activationDate: String?): Int {
        val day = parse(date)
        return if (activationDate != null && !day.isBefore(parse(activationDate))) HYBRID else LEGACY
    }

    fun difficulty(date: String, version: Int): String {
        val day = parse(date)
        return when (version) {
            LEGACY -> "EASY"
            HYBRID -> when (day.dayOfWeek) {
                DayOfWeek.WEDNESDAY -> "MEDIUM"
                DayOfWeek.SATURDAY -> "HARD"
                else -> "EASY"
            }
            else -> throw IllegalArgumentException("Unknown Daily schedule version")
        }
    }

    fun puzzle(date: String, version: Int): Puzzle {
        val grade = difficulty(date, version)
        if (version == LEGACY) return DailyChallenge.puzzle(date)
        var attempt = 0
        val seed: () -> Long = {
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest("$SALT$date/${attempt++}".toByteArray(Charsets.UTF_8))
            ByteBuffer.wrap(bytes, 0, 8).long
        }
        return when (grade) {
            "EASY" -> PuzzleSupply.nextRated(HumanSudoku.Grade.EASY, emptyList(), seed).puzzle
            "MEDIUM" -> ExperimentalMediumSupply.next(emptyList(), seed)
            "HARD" -> {
                // Fixed candidate count, not a clock-dependent timeout:
                // devices must accept the same first qualifying board.
                repeat(HARD_ATTEMPTS) {
                    val p = Sudoku.generate(seed(),24)
                    val a = HumanSudoku.assess(p)
                    if (a.uniqueSolution && a.logicallySolved && a.grade == HumanSudoku.Grade.HARD)
                        return p.copy(difficulty = "HARD")
                }
                error("Daily Hard generation exhausted; no substitute puzzle was issued.")
            }
            else -> error("Unsupported Daily grade")
        }
    }

    private fun parse(date: String): LocalDate = LocalDate.parse(date).also {
        require(it.toString() == date && date.length == 10) { "Date must be ISO yyyy-MM-dd" }
    }
}
