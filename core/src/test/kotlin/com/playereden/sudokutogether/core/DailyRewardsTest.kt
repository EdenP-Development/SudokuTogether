package com.playereden.sudokutogether.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DailyRewardsTest {
    private fun slots(count: Int) = (0 until count).map {
        val date = LocalDate.of(2027,1,1).plusDays(it.toLong()).toString()
        DailyCollectionEntry(DailyCollection.slot(date)!!,date)
    }

    @Test fun everyThresholdGrantsExactlyTheExpectedRewards() {
        for (count in 0..365) {
            val entries = slots(count)
            val expected = DailyRewards.catalog.filter { it.requiredSlots <= count }.map { it.id }.toSet()
            assertEquals(expected,DailyRewards.earned(entries).map { it.id }.toSet())
            val profile = Cosmetics.preserveEarned(LocalPlayerData(dailyCollection = entries))
            assertEquals(expected,profile.ownedCosmeticIds.intersect(DailyRewards.catalog.map { it.id }.toSet()))
            assertEquals(profile,Cosmetics.preserveEarned(profile))
            assertEquals(DailyRewards.catalog.firstOrNull { it.requiredSlots > count },DailyRewards.next(entries))
        }
    }

    @Test fun permanentOwnershipSurvivesPruningAndNeverUnlocksFromLegacyHistoryAlone() {
        val profile = Cosmetics.preserveEarned(LocalPlayerData(dailyCollection = slots(7)))
        val retained = Cosmetics.preserveEarned(profile.copy(dailyCollection = emptyList(),records = emptyList()))
        assertEquals(profile.ownedCosmeticIds,retained.ownedCosmeticIds)
        val legacy = LocalPlayerData(dailyResults = slots(30).map {
            DailyResult(it.earnedDate,"standard-0123456789abcdef","EASY",1000L,false,0,0)
        })
        val migrated = Cosmetics.preserveEarned(legacy)
        assertTrue(migrated.ownedCosmeticIds.none { it in DailyRewards.catalog.map { r -> r.id } })
        assertTrue(Cosmetics.knownIds.containsAll(DailyRewards.catalog.map { it.id }))
    }
}
