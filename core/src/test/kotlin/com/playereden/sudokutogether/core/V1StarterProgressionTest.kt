package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

class V1StarterProgressionTest {
    private val revised = mapOf("woodland_owl" to 1, "woodland_fox" to 2,
        "ocean_octopus" to 3, "garden_honeybee" to 2, "farm_cow" to 2,
        "space_astronaut" to 3, "lagoon" to 2)
    private fun records(n: Int) = List(n) { GameRecord("starter-$it", SOLO, "SOLVED", "puzzle", 1000, 1, it.toLong()) }

    @Test fun onlyEssentialsAreFreeAndEachNewMilestoneIsEarnable() {
        assertEquals(setOf("tile", "forest", "classic", "clear"),
            Cosmetics.progressAll(emptyList()).filterValues { it.unlocked }.keys)
        for ((id, target) in revised) {
            assertFalse(id, Cosmetics.allowed(id, records(target - 1)))
            assertTrue(id, Cosmetics.allowed(id, records(target)))
            assertTrue(id, id in Cosmetics.preserveEarned(LocalPlayerData(records = records(target))).ownedCosmeticIds)
        }
    }

    @Test fun actualPreviouslySelectedStartersAndEarnedItemsRemainOwned() {
        val original = LocalPlayerData(ownedCosmeticIds = listOf("rose"))
        val migrated = Cosmetics.preserveFormerStarterSelection(original, "lagoon", "space_astronaut")
        assertEquals(setOf("rose", "lagoon", "space_astronaut"), migrated.ownedCosmeticIds.toSet())
        assertEquals(migrated, Cosmetics.preserveFormerStarterSelection(migrated, "lagoon", "space_astronaut"))
        assertEquals(original, Cosmetics.preserveFormerStarterSelection(original, "forest", "woodland_cat"))
        val look = Appearance(ink = "lagoon", portrait = "space_astronaut")
        assertEquals(look, Cosmetics.accessible(look, emptyList(), migrated.ownedCosmeticIds))
    }
}
