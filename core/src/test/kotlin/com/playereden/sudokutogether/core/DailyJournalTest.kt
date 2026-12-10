package com.playereden.sudokutogether.core

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.*
import org.junit.Test

class DailyJournalTest {
    private fun result(date: String, assisted: Boolean = false) =
        DailyResult(date,"standard-0123456789abcdef","EASY",1000L,assisted,if(assisted) 1 else 0,0)

    @Test fun nonconsecutiveWeekCrossesMonthAndYearWithoutPenalty() {
        val profile = LocalPlayerData(dailyResults = listOf(
            result("2026-12-28"),result("2026-12-30",true),result("2027-01-02"),result("2027-01-03")))
        val today = LocalDate.parse("2027-01-02")
        val week = DailyJournal.weekProgress(profile,today,today)
        assertEquals(DailyPeriodProgress(3,7,1),week)
        assertEquals(2,week.unassisted)
        assertEquals(DailyPeriodProgress(1,31,0),DailyJournal.monthProgress(profile,YearMonth.of(2027,1),today))
    }

    @Test fun leapMonthAndArchivedResultsStayIndependentOfAnnualSlots() {
        val profile = LocalPlayerData(dailyResults = listOf(result("2028-02-29")),
            dailyCollection = listOf(DailyCollectionEntry("02-01","2027-02-01")))
        val today = LocalDate.parse("2028-02-29")
        val month = YearMonth.of(2028,2)
        val days = DailyJournal.month(profile,month,today)
        assertEquals(29,days.size)
        assertTrue(days.first().collected)
        assertNull(days.first().result)
        assertNotNull(days.last().result)
        assertFalse(days.last().collected)
        assertEquals(DailyPeriodProgress(1,29,0),DailyJournal.monthProgress(profile,month,today))
    }

    @Test fun emptyPeriodIsNotAStreakFailure() {
        val today = LocalDate.parse("2027-04-01")
        assertEquals(DailyPeriodProgress(0,30,0),DailyJournal.monthProgress(LocalPlayerData(),YearMonth.from(today),today))
    }
}
