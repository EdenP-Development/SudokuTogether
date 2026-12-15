package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class AchievementsTest {
    private fun rec(id: String, mode: String, result: String, elapsed: Long = 0L): GameRecord =
        GameRecord(id, mode, result, "original", elapsed, 17, 1000L)

    @Test fun starterProfileHasNoEarnedAchievementsAndOnlyStarterEmblem() {
        assertEquals(0, Achievements.earnedCount(emptyList()))
        assertTrue(Cosmetics.allowed("tile", emptyList()))
        assertFalse(Cosmetics.allowed("leaf", emptyList()))
        assertFalse(Cosmetics.allowed("duo", emptyList()))
        assertFalse(Cosmetics.allowed("flash", emptyList()))
        assertFalse(Cosmetics.allowed("not-a-real-emblem", emptyList()))
    }

    @Test fun achievementsAndUnlocksIgnoreDuplicateMatchIds() {
        val solved = rec("s1", SOLO, "SOLVED", elapsed = 14 * 60_000L)
        val coop = rec("c1", COOP, "SOLVED")
        val win = rec("r1", VERSUS, "WIN")
        val source = listOf(solved, solved, coop, coop, win, win)
        val progress = Achievements.progress(source).associateBy { it.id }
        assertEquals(1, progress.getValue("first-grid").current)
        assertEquals(1, progress.getValue("two-minds").current)
        assertEquals(1, progress.getValue("challenger").current)
        assertEquals(1, progress.getValue("rivalry").current)
        assertEquals(0, progress.getValue("quick-thinker").current)
        assertTrue(Cosmetics.allowed("leaf", source))
        assertTrue(Cosmetics.allowed("duo", source))
        assertTrue(Cosmetics.allowed("flash", source))
        assertFalse(Cosmetics.allowed("laurel", source))
    }

    @Test fun fastSolveUsesActiveElapsedTimeAndAvoidsZeroDuration() {
        val short = rec("fast", SOLO, "SOLVED", 9 * 60_000L)
        assertTrue(Achievements.progress(listOf(short)).first { it.id == "quick-thinker" }.unlocked)
        val invalid = rec("none", SOLO, "SOLVED", 0)
        assertFalse(Achievements.progress(listOf(invalid)).first { it.id == "quick-thinker" }.unlocked)
        assertTrue(Achievements.progress(listOf(invalid, short)).first { it.id == "quick-thinker" }.unlocked)
        val boundary = rec("boundary", SOLO, "SOLVED", 600_000L)
        val slow = rec("slow", SOLO, "SOLVED", 600_001L)
        assertTrue(Achievements.progress(listOf(invalid, boundary)).first { it.id == "quick-thinker" }.unlocked)
        assertFalse(Achievements.progress(listOf(invalid, slow)).first { it.id == "quick-thinker" }.unlocked)
    }

    @Test fun chosenEmblemSurvivesNetworkRoundTripWithoutLeakingVersusGrid() {
        val hostAppearance = Appearance(ink = "violet", board = "midnight", font = "mono", emblem = "laurel")
        val guestAppearance = Appearance(emblem = "duo")
        val session = GameSession.create(fixture(), mode = VERSUS, hostAppearance = hostAppearance)
        session.admitGuest("Friendly rival", appearance = guestAppearance)
        session.setPresence()
        assertTrue(session.submit(HOST, session.snapshot().move(0, number = 1)).accepted)
        val visible = session.snapshotForGuest()
        assertEquals(hostAppearance, visible.hostAppearance)
        assertEquals(guestAppearance, visible.guestAppearance)
        assertTrue(visible.guestCells.isEmpty())
        assertEquals(0, visible.cells[0].value)
        val encoded = ByteArrayOutputStream()
        Protocol.write(encoded, Message("state", snapshot = visible))
        val decoded = Protocol.read(ByteArrayInputStream(encoded.toByteArray()))
        assertEquals(WIRE_PROTOCOL_VERSION, decoded.version)
        assertEquals("laurel", decoded.snapshot!!.hostAppearance.emblem)
        assertTrue(decoded.snapshot!!.guestCells.isEmpty())
    }

    @Test fun selectingLockedCosmeticsFallsBackToDefault() {
        val appearance = Appearance("rose", "circuit", "mono", "laurel")
        val available = Cosmetics.accessible(appearance, emptyList())
        assertEquals(Appearance(), available)
        assertTrue(Cosmetics.valid(appearance))
        assertFalse(Cosmetics.valid(appearance.copy(emblem = "untrusted")))
    }

    @Test fun dailyMilestonesUseDurableDatesAfterDetailedHistoryIsEvicted() {
        val journal = (0L until 180L).map { day ->
            DailyResult(java.time.LocalDate.of(2027, 1, 1).plusDays(day).toString(),
                "puzzle-$day", "EASY", 1000L, false, 0, 0)
        }
        val overlap = rec("daily-overlap", DAILY, "SOLVED").copy(dailyDate = journal.first().date)
        val profile = LocalPlayerData(records = listOf(overlap), dailyResults = journal)
        val progress = Achievements.progress(profile.records, dailyResults = journal).associateBy { it.id }
        assertEquals(180, progress.getValue("daily-180").current)
        assertTrue(progress.getValue("daily-180").unlocked)
        val earned = Achievements.preserveEarned(profile)
        assertTrue("daily-180" in earned.earnedAchievementIds)
        assertEquals(earned.earnedAchievementIds,
            Achievements.preserveEarned(earned.copy(records = emptyList())).earnedAchievementIds)
        assertEquals(0, progress.getValue("first-grid").current)
    }

    @Test fun archivedSoloCountsContributeWithoutInventingCleanOrSpeedCredit() {
        val old = (1..249).map { rec("old-$it", SOLO, "SOLVED", 900000).copy(difficulty = "MEDIUM", assisted = true) }
        val archive = LifetimeStatistics.summarize(old)
        val last = rec("new", SOLO, "SOLVED", 900000).copy(difficulty = "MEDIUM", assisted = true)
        val profile = LocalPlayerData(records = listOf(last), archivedSoloTotals = archive)
        val milestones = Achievements.progress(profile.records, archivedSolo = archive).associateBy { it.id }
        assertEquals(250, milestones.getValue("solo-250").current)
        assertTrue(milestones.getValue("medium-250").unlocked)
        assertEquals(0, milestones.getValue("clean-5").current)
        assertFalse(milestones.getValue("quick-thinker").unlocked)
        assertTrue("medium-250" in Achievements.preserveEarned(profile).earnedAchievementIds)
    }
}
