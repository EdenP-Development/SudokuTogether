package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DailyLedgerTest {
    private fun result(date: String) = DailyResult(date,"standard-0123456789abcdef","EASY",1234,false,0,0)

    @Test fun migrationRetainsExistingAndDoesNotInventMissingDays() {
        val old = GameRecord("old",DAILY,"SOLVED","standard-0123456789abcdef",1234,45,10,"EASY",dailyDate="2026-12-01")
        val existing = result("2026-12-01").copy(elapsedMs=99)
        val second = old.copy(id="second",dailyDate="2026-12-03")
        val migrated = DailyLedger.migrate(listOf(existing),listOf(old,second,old.copy(mode=SOLO)))
        assertEquals(listOf(existing,result("2026-12-03")),migrated)
        assertEquals(migrated,DailyLedger.migrate(migrated,listOf(old,second)))
    }

    @Test fun decadeResultsSurviveEmptyOrdinaryHistory() {
        val dates = List(3653) { result(LocalDate.of(2027,1,1).plusDays(it.toLong()).toString()) }
        assertEquals(dates,DailyLedger.migrate(dates,emptyList()))
        assertEquals(dates,DailyLedger.merge(dates,dates))
    }

    @Test fun rejectsInvalidDatesDuplicateDatesAndAssistanceMismatch() {
        val r = result("2027-01-01")
        for (bad in listOf(listOf(r,r),listOf(r.copy(date="2027-02-29")),
            listOf(r.copy(hintsUsed=1)),listOf(r.copy(puzzleId="invalid id")))) {
            assertTrue(runCatching { DailyLedger.validate(bad) }.isFailure)
        }
    }
}
