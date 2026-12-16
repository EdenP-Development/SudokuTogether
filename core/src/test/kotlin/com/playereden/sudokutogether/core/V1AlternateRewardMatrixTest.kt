package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class V1AlternateRewardMatrixTest {
    private data class Goal(val id: String, val kind: String, val target: Int)
    private val goals = listOf(
        Goal("woodland_beaver", "MEDIUM_SOLO", 5),
        Goal("woodland_woodpecker", "HARD_SOLO", 3),
        Goal("woodland_skunk", "CLEAN_SOLO", 12),
        Goal("ocean_seahorse", "DAILY_DAYS", 3),
        Goal("ocean_dolphin", "MEDIUM_SOLO", 7),
        Goal("ocean_seashell", "DAILY_DAYS", 7),
        Goal("ocean_clownfish", "HARD_SOLO", 5),
        Goal("garden_strawberry", "DAILY_DAYS", 2),
        Goal("garden_firefly", "CLEAN_SOLO", 5),
        Goal("garden_watering_can", "DAILY_DAYS", 5),
        Goal("garden_potted_tulip", "DAILY_DAYS", 10),
        Goal("farm_sheep", "MEDIUM_SOLO", 3),
        Goal("farm_pig", "CLEAN_SOLO", 4),
        Goal("farm_pumpkin", "DAILY_DAYS", 4),
        Goal("farm_hay_bale", "HARD_SOLO", 4),
        Goal("farm_goat", "MEDIUM_SOLO", 4),
        Goal("farm_corn", "DAILY_DAYS", 6),
        Goal("farm_tractor", "CLEAN_SOLO", 15),
        Goal("farm_barn_lantern", "DAILY_DAYS", 18),
        Goal("space_alien", "CLEAN_SOLO", 3),
        Goal("space_ringed_planet", "DAILY_DAYS", 5),
        Goal("space_satellite", "MEDIUM_SOLO", 8),
        Goal("space_rover", "HARD_SOLO", 6),
        Goal("space_telescope", "DAILY_DAYS", 12),
        Goal("space_comet", "CLEAN_SOLO", 25),
        Goal("space_galaxy", "HARD_SOLO", 25),
        Goal("constellation", "HARD_SOLO", 15),
        Goal("sunrise", "DAILY_DAYS", 15),
        Goal("focus", "CLEAN_SOLO", 25),
        Goal("compass", "MEDIUM_SOLO", 40),
        Goal("moonlight", "DAILY_DAYS", 30),
        Goal("grid_master", "HARD_SOLO", 50)
    )
    private fun sample(kind: String, n: Int): List<GameRecord> = (1..n).map { i ->
        GameRecord("alternate-$kind-$i", if (kind == "DAILY_DAYS") DAILY else SOLO,
            "SOLVED", "p-$i", 900000L, 35, i.toLong(),
            difficulty = when (kind) { "MEDIUM_SOLO" -> "MEDIUM"; "HARD_SOLO" -> "HARD"; else -> "EASY" },
            assisted = kind != "CLEAN_SOLO",
            dailyDate = if (kind == "DAILY_DAYS") LocalDate.of(2027, 1, 1).plusDays(i.toLong()).toString() else null)
    }

    @Test fun everyAlternateRouteHasExactBoundaryAndDurableOwnership() {
        val catalog = Cosmetics.progressAll(emptyList())
        assertEquals(goals.map { it.id }.toSet(), catalog.filterValues { it.alternateTarget > 0 }.keys)
        assertEquals(32, goals.size)
        for (goal in goals) {
            val before = sample(goal.kind, goal.target - 1)
            val at = sample(goal.kind, goal.target)
            assertEquals(goal.id, goal.target, catalog.getValue(goal.id).alternateTarget)
            assertFalse(goal.id, Cosmetics.allowed(goal.id, before + before))
            assertTrue(goal.id, Cosmetics.allowed(goal.id, at))
            assertEquals(goal.id, goal.target, Cosmetics.progress(goal.id, at)!!.alternateCurrent)
            val saved = Cosmetics.preserveEarned(LocalPlayerData(records = at))
            assertTrue(goal.id, goal.id in saved.ownedCosmeticIds)
            assertTrue(goal.id, Cosmetics.allowed(goal.id, emptyList(), saved.ownedCosmeticIds))
        }
    }

    @Test fun allFivePortraitAlbumsCanBeCompletedThroughAssistedEasySolo() {
        val albums = listOf(Cosmetics.woodlandPortraits to 90, Cosmetics.oceanPortraits to 95,
            Cosmetics.gardenPortraits to 100, Cosmetics.farmPortraits to 110, Cosmetics.spacePortraits to 200)
        val all = sample("GENERAL", 200)
        for ((album, threshold) in albums) {
            assertTrue(album.any { !Cosmetics.allowed(it.id, all.take(threshold - 1)) })
            assertTrue(album.all { Cosmetics.allowed(it.id, all.take(threshold)) })
        }
        assertEquals(59, albums.sumOf { it.first.size })
    }
}
