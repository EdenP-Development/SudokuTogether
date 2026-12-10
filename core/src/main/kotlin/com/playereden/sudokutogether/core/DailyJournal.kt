package com.playereden.sudokutogether.core

import java.time.LocalDate
import java.time.YearMonth

data class JournalDay(val date: String, val result: DailyResult?, val inProgress: Boolean,
                      val future: Boolean, val collected: Boolean)

data class DailyPeriodProgress(val completed: Int, val possible: Int, val assisted: Int) {
    val unassisted: Int get() = completed - assisted
}

/** Read-only calendar projection. No generation, awards or save changes. */
object DailyJournal {
    /** Monday through Sunday, anchored to the selected calendar date. */
    fun weekProgress(profile: LocalPlayerData, selected: LocalDate, today: LocalDate): DailyPeriodProgress {
        val start = selected.minusDays((selected.dayOfWeek.value - 1).toLong())
        return progress(profile,start,start.plusDays(6),today)
    }

    fun monthProgress(profile: LocalPlayerData, month: YearMonth, today: LocalDate): DailyPeriodProgress =
        progress(profile,month.atDay(1),month.atEndOfMonth(),today)

    private fun progress(profile: LocalPlayerData, start: LocalDate, end: LocalDate, today: LocalDate): DailyPeriodProgress {
        val results = DailyLedger.preserve(profile).dailyResults.filter {
            val date = LocalDate.parse(it.date)
            !date.isBefore(start) && !date.isAfter(end) && !date.isAfter(today)
        }
        return DailyPeriodProgress(results.size, (end.toEpochDay()-start.toEpochDay()+1).toInt(),
            results.count { it.assisted })
    }

    fun month(profile: LocalPlayerData, month: YearMonth, today: LocalDate): List<JournalDay> {
        val results = DailyLedger.preserve(profile).dailyResults.associateBy { it.date }
        val saved = profile.dailyProgress.associateBy { it.date }
        val slots = profile.dailyCollection.map { it.slot }.toSet()
        return (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            val key = date.toString()
            JournalDay(key, results[key], saved[key]?.solo?.completed == false,
                date.isAfter(today), DailyCollection.slot(key) in slots)
        }
    }
}
