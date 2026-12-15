package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

class V1ContentExpansionTest {
    private val targets = linkedMapOf(
        "farm_duck" to 3, "farm_goat" to 14, "farm_horse" to 32,
        "farm_corn" to 44, "farm_tractor" to 72, "farm_barn_lantern" to 110,
        "space_astronaut" to 0, "space_rocket" to 1, "space_moon" to 5,
        "space_alien" to 12, "space_ringed_planet" to 22, "space_satellite" to 35,
        "space_rover" to 55, "space_telescope" to 80, "space_comet" to 120,
        "space_galaxy" to 200
    )
    private fun solved(i: Int, mode: String = COOP, difficulty: String? = null,
                       assisted: Boolean = true, day: String? = null) =
        GameRecord("v1-$i", mode, "SOLVED", "p-$i", 900000L, 35, 1000L,
            difficulty = difficulty, assisted = assisted, dailyDate = day)

    @Test fun everyNewPortraitHasCorrectBoundaryAndSafeLegacyRoomAppearance() {
        val records = (1..200).map { solved(it) }
        assertEquals(12, Cosmetics.farmPortraits.size)
        assertEquals(10, Cosmetics.spacePortraits.size)
        assertEquals(111, Cosmetics.knownIds.size)
        for ((id, target) in targets) {
            val appearance = Appearance(portrait = id)
            assertTrue(id, Cosmetics.valid(appearance))
            assertEquals(id, target, Cosmetics.progress(id, emptyList())!!.target)
            if (target > 0) {
                assertFalse(id, Cosmetics.allowed(id, records.take(target - 1)))
                val saved = Cosmetics.preserveEarned(LocalPlayerData(records = records.take(target)))
                assertTrue(id, id in saved.ownedCosmeticIds)
                assertEquals(appearance, Cosmetics.accessible(appearance, emptyList(), saved.ownedCosmeticIds))
            }
            assertTrue(id, Cosmetics.allowed(id, records.take(target)))
            assertEquals(appearance, Cosmetics.accessible(appearance, records.take(target)))
            assertEquals("woodland_fox", Cosmetics.roomAppearance(appearance).portrait)
            assertEquals(id, appearance.portrait)
        }
        assertEquals("farm_cow", Cosmetics.roomAppearance(Appearance(portrait = "farm_cow")).portrait)
    }

    @Test fun alternateGoalsHaveExactBoundariesAndSurvivePruning() {
        val medium = (1..25).map { solved(it, SOLO, "MEDIUM") }
        val hard = (1..25).map { solved(it, SOLO, "HARD") }
        val clean = (1..25).map { solved(it, SOLO, "EASY", false) }
        val daily = (1..25).map { solved(it, DAILY, day = "2027-01-" + it.toString().padStart(2, '0')) }
        val cases = listOf(
            Triple("farm_goat", 4, medium), Triple("farm_corn", 6, daily),
            Triple("farm_tractor", 15, clean), Triple("farm_barn_lantern", 18, daily),
            Triple("space_alien", 3, clean), Triple("space_ringed_planet", 5, daily),
            Triple("space_satellite", 8, medium), Triple("space_rover", 6, hard),
            Triple("space_telescope", 12, daily), Triple("space_comet", 25, clean),
            Triple("space_galaxy", 25, hard)
        )
        for ((id, target, records) in cases) {
            val before = records.take(target - 1)
            val reached = records.take(target)
            assertFalse(id, Cosmetics.allowed(id, before + before))
            assertTrue(id, Cosmetics.allowed(id, reached))
            assertEquals(id, target, Cosmetics.progress(id, reached)!!.alternateCurrent)
            val saved = Cosmetics.preserveEarned(LocalPlayerData(records = reached))
            assertTrue(id, Cosmetics.allowed(id, emptyList(), saved.ownedCosmeticIds))
        }
    }

    @Test fun themedNamesRemainAchievementGatedAndCanonical() {
        val name = PlayerNameSelection("first.adventurous", "middle.cloverfield", "last.duck")
        assertEquals("Adventurous Cloverfield Duck", NameCollection.display(name))
        assertEquals(name, NameCollection.parseCanonical("Adventurous Cloverfield Duck"))
        assertFalse(NameCollection.canEquip(name, emptySet()))
        assertTrue(NameCollection.canEquip(name, setOf("first-grid")))
        assertEquals(NameCollection.words.size, NameCollection.words.map { it.slot to it.label }.distinct().size)
    }
}
