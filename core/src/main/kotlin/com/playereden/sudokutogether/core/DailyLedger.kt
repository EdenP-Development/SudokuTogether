package com.playereden.sudokutogether.core

import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Compact historical result, independent of retained boards and general records. */
@Serializable data class DailyResult(
    val date: String,
    val puzzleId: String,
    val difficulty: String,
    val elapsedMs: Long,
    val assisted: Boolean,
    val hintsUsed: Int,
    val checksUsed: Int
)

object DailyLedger {
    // More than a century of daily results. Never silently prune.
    const val MAX_RESULTS = 40_000
    private val puzzleIdPattern = Regex("[A-Za-z0-9][A-Za-z0-9_-]{0,127}")
    private val supportedDifficulties = setOf("EASY", "MEDIUM", "HARD")

    fun fromRecord(record: GameRecord): DailyResult? {
        if (record.mode != DAILY || record.result != "SOLVED" || record.dailyDate == null ||
            record.difficulty !in supportedDifficulties) return null
        return DailyResult(record.dailyDate, record.puzzleId, record.difficulty!!,
            record.elapsedMs, record.assisted, record.hintsUsed, record.checksUsed)
    }

    fun validate(results: List<DailyResult>) {
        require(results.size <= MAX_RESULTS)
        require(results.map { it.date }.toSet().size == results.size)
        results.forEach {
            require(it.date.length == 10 && LocalDate.parse(it.date).toString() == it.date)
            // Preserve the identifier range already accepted by portable backups.
            // Canonical generated identity is checked separately at generation/board validation.
            require(it.puzzleId.matches(puzzleIdPattern))
            require(it.difficulty in supportedDifficulties)
            require(it.elapsedMs >= 0 && it.hintsUsed in 0..9999 && it.checksUsed in 0..9999)
            require((it.hintsUsed == 0 && it.checksUsed == 0) || it.assisted)
        }
    }

    /** Existing journal entries win; never invent missing legacy history or annual credit. */
    fun merge(existing: List<DailyResult>, incoming: List<DailyResult>): List<DailyResult> {
        val merged = (existing + incoming).distinctBy { it.date }.sortedBy { it.date }
        validate(merged)
        return merged
    }

    fun preserve(data: LocalPlayerData): LocalPlayerData {
        val boards = data.dailyProgress.filter { it.solo.completed && Sudoku.complete(it.solo.puzzle, it.solo.cells.map { cell -> cell.value }) }.map {
            val p = it.solo
            DailyResult(it.date,p.puzzle.id,p.puzzle.difficulty ?: "EASY",
                p.elapsedMs,p.assisted,p.hintsUsed,p.checksUsed)
        }.filter { runCatching { validate(listOf(it)) }.isSuccess }
        return data.copy(dailyResults = merge(migrate(data.dailyResults,data.records),boards))
    }

    fun migrate(existing: List<DailyResult>, records: List<GameRecord>): List<DailyResult> =
        merge(existing, records.mapNotNull(::fromRecord).filter {
            runCatching { validate(listOf(it)) }.isSuccess
        })
}
