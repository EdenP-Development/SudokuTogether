package com.playereden.sudokutogether.core

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.MonthDay

/** The first qualifying completion for one recurring calendar slot. */
@Serializable data class DailyCollectionEntry(val slot: String, val earnedDate: String)

/** Offline cosmetic eligibility only. No currency, clock service or reward IDs. */
object DailyCollection {
    const val MAX_SLOTS = 365
    private fun date(value: String): LocalDate = LocalDate.parse(value).also {
        require(value.length == 10 && it.toString() == value)
    }
    fun slot(value: String): String? {
        val day = date(value)
        return if (day.monthValue == 2 && day.dayOfMonth == 29) null
        else MonthDay.from(day).toString().removePrefix("--")
    }
    fun validate(entries: List<DailyCollectionEntry>) {
        require(entries.size <= MAX_SLOTS)
        require(entries.map { it.slot }.toSet().size == entries.size)
        require(entries.all { slot(it.earnedDate) == it.slot })
    }

    /**
     * Call only after a verified, newly completed Daily board.
     * Activation is supplied by the versioned release contract, not inferred.
     * A legacy board or late finish cannot grant annual eligibility.
     */
    fun award(entries: List<DailyCollectionEntry>, result: DailyResult,
              completionDate: String, activationDate: String?, scheduleVersion: Int): List<DailyCollectionEntry> {
        validate(entries)
        DailyLedger.validate(listOf(result))
        date(completionDate)
        if (activationDate == null) return entries
        date(activationDate)
        if (scheduleVersion != DailySchedule.HYBRID ||
            DailySchedule.versionFor(result.date, activationDate) != DailySchedule.HYBRID ||
            result.date != completionDate ||
            result.difficulty != DailySchedule.difficulty(result.date, scheduleVersion)) return entries
        val key = slot(result.date) ?: return entries
        if (entries.any { it.slot == key }) return entries
        return (entries + DailyCollectionEntry(key,result.date)).sortedBy { it.slot }.also(::validate)
    }

    fun merge(existing: List<DailyCollectionEntry>, incoming: List<DailyCollectionEntry>): List<DailyCollectionEntry> {
        validate(existing)
        validate(incoming)
        return (existing + incoming).distinctBy { it.slot }.sortedBy { it.slot }.also(::validate)
    }
}
