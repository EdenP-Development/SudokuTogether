package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

class CosmeticPacingTest {
    private fun assistedEasyRecords(count: Int) = (1..count).map {
        GameRecord("pacing-$it", SOLO, "SOLVED", "puzzle-$it", 900000L, 40,
            it.toLong(), difficulty = "EASY", assisted = true)
    }

    @Test fun casualSoloUnlockCurvePreservesExistingMilestones() {
        val expected = mapOf(0 to 4, 1 to 10, 2 to 17, 3 to 22, 4 to 25, 5 to 30, 6 to 32, 7 to 33, 8 to 36, 9 to 36,
            10 to 39, 20 to 54, 50 to 72, 75 to 81, 100 to 86, 135 to 89,
            160 to 90, 190 to 91, 200 to 92, 230 to 93, 300 to 94, 500 to 95)
        for ((count, unlocked) in expected) {
            assertEquals("Assisted Easy Solo completions: $count", unlocked,
                Cosmetics.progressAll(assistedEasyRecords(count)).count { it.value.unlocked })
        }
    }

    @Test fun multiplayerExclusiveRewardsRemainReachableWithoutChangingSoloThresholds() {
        val solo = assistedEasyRecords(500)
        val locked = Cosmetics.progressAll(solo).filterValues { !it.unlocked }.keys
        val annual = DailyRewards.catalog.map { it.id }.toSet()
        assertEquals(setOf("violet", "circuit", "mono", "duo", "flash", "laurel") + annual + GiftCosmetics.ids, locked)
        val coop = (1..2).map {
            GameRecord("coop-pacing-$it", COOP, "SOLVED", "coop", 900000L, 40, it.toLong())
        }
        val wins = (1..3).map {
            GameRecord("race-pacing-$it", VERSUS, "WIN", "race", 900000L, 40, it.toLong())
        }
        assertEquals(Cosmetics.knownIds - annual - GiftCosmetics.ids, Cosmetics.progressAll(solo + coop + wins)
            .filterValues { it.unlocked }.keys)
    }
}
