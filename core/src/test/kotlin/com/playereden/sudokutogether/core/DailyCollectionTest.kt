package com.playereden.sudokutogether.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DailyCollectionTest {
    private val activation = "2027-01-01"
    private fun result(date: String, assisted: Boolean = false) = DailyResult(
        date, "standard-0123456789abcdef", DailySchedule.difficulty(date, DailySchedule.HYBRID),
        1000L, assisted, if (assisted) 1 else 0, 0)

    @Test fun entireYearHas365SlotsAndLeapDayIsOptional() {
        val start = LocalDate.of(2028,1,1)
        var entries = emptyList<DailyCollectionEntry>()
        repeat(366) {
            val date = start.plusDays(it.toLong()).toString()
            entries = DailyCollection.award(entries,result(date),date,activation,DailySchedule.HYBRID)
        }
        assertEquals(365,entries.size)
        assertNull(DailyCollection.slot("2028-02-29"))
        assertEquals(365,entries.map { it.slot }.toSet().size)
    }

    @Test fun recurringDateRetainsFirstAwardAndAssistedCompletionsQualify() {
        val date = "2027-01-02"
        val first = DailyCollection.award(emptyList(),result(date,true),date,activation,DailySchedule.HYBRID)
        assertEquals(listOf(DailyCollectionEntry("01-02",date)),first)
        assertEquals(first,DailyCollection.award(first,result(date),date,activation,DailySchedule.HYBRID))
        assertEquals(first,DailyCollection.award(first,result("2028-01-02"),"2028-01-02",activation,DailySchedule.HYBRID))
        assertEquals(first,DailyCollection.merge(first,listOf(DailyCollectionEntry("01-02","2028-01-02"))))
    }

    @Test fun noRetroactiveLegacyLateOrUnactivatedAwards() {
        val date = "2027-01-02"
        val r = result(date)
        assertTrue(DailyCollection.award(emptyList(),r,date,null,DailySchedule.HYBRID).isEmpty())
        assertTrue(DailyCollection.award(emptyList(),r,date,"2027-01-03",DailySchedule.HYBRID).isEmpty())
        assertTrue(DailyCollection.award(emptyList(),r,date,activation,DailySchedule.LEGACY).isEmpty())
        assertTrue(DailyCollection.award(emptyList(),r,"2027-01-03",activation,DailySchedule.HYBRID).isEmpty())
        assertTrue(DailyCollection.award(emptyList(),r.copy(difficulty="EASY"),date,activation,DailySchedule.HYBRID).isEmpty())
    }

    @Test fun malformedAndDuplicateSlotsRejected() {
        for (entries in listOf(
            listOf(DailyCollectionEntry("01-03","2027-01-02")),
            listOf(DailyCollectionEntry("02-29","2028-02-29")),
            listOf(DailyCollectionEntry("01-02","2027-01-02"),DailyCollectionEntry("01-02","2028-01-02"))
        )) assertTrue(runCatching { DailyCollection.validate(entries) }.isFailure)
    }

    @Test fun missedSlotsCanBeRecoveredAcrossYearsWithoutResettingOwnership() {
        val missed = setOf("01-01", "06-15", "12-31")
        var entries = emptyList<DailyCollectionEntry>()
        val start = LocalDate.of(2027, 1, 1)
        repeat(365) { i ->
            val date = start.plusDays(i.toLong()).toString()
            if (DailyCollection.slot(date) !in missed)
                entries = DailyCollection.award(entries, result(date), date, activation, DailySchedule.HYBRID)
        }
        assertEquals(362, entries.size)
        assertEquals(365, DailyRewards.next(entries)?.requiredSlots)
        val original = entries
        for (slot in missed.sorted()) {
            val date = "2028-$slot"
            entries = DailyCollection.award(entries, result(date, true), date, activation, DailySchedule.HYBRID)
        }
        assertEquals(365, entries.size)
        assertTrue(entries.containsAll(original))
        assertEquals(6, DailyRewards.earned(entries).size)
        assertNull(DailyRewards.next(entries))
        val profile = Cosmetics.preserveEarned(LocalPlayerData(dailyCollection = entries))
        assertTrue(profile.ownedCosmeticIds.containsAll(DailyRewards.catalog.map { it.id }))
        assertEquals(entries, DailyCollection.merge(entries, original))
    }
}
