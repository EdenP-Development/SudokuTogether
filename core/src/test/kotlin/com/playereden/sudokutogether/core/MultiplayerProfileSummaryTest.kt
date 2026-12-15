package com.playereden.sudokutogether.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class MultiplayerProfileSummaryTest {
    private fun record(id: String, mode: String, result: String, date: String? = null) =
        GameRecord(id, mode, result, "private-puzzle", 1000, 12, 1000, dailyDate = date)

    @Test fun derivesDeduplicatedCountsAndOnlyEarnedShowcase() {
        val solo = record("s", SOLO, "SOLVED")
        val profile = LocalPlayerData(playerId = "private-player", records = listOf(
            solo, solo, record("d1", DAILY, "SOLVED", "2026-12-01"),
            record("d2", DAILY, "SOLVED", "2026-12-01"),
            record("d3", DAILY, "SOLVED", "invalid"),
            record("c", COOP, "SOLVED"), record("w", VERSUS, "WIN"),
            record("l", VERSUS, "LOSS"), record("t", VERSUS, "DRAW")
        ), earnedAchievementIds = listOf("solo-1500"))
        val summary = requireNotNull(MultiplayerProfileSummary.from(profile, true,
            listOf("unknown", "steady-hand", "first-grid", "first-grid", "solo-1500", "two-minds", "challenger")))
        assertEquals(1, summary.soloSolved)
        assertEquals(1, summary.dailySolved)
        assertEquals(1, summary.coopSolved)
        assertEquals(1, summary.versusWins)
        assertEquals(1, summary.versusLosses)
        assertEquals(1, summary.versusDraws)
        assertEquals(listOf("first-grid", "solo-1500", "two-minds"), summary.featuredAchievementIds)
        assertTrue(summary.isValid())
        val encoded = Json.encodeToString(summary)
        assertFalse(encoded.contains("private-player"))
        assertFalse(encoded.contains("private-puzzle"))
        assertFalse(encoded.contains("2026-12-01"))
        assertEquals(summary, Json.decodeFromString<MultiplayerProfileSummary>(encoded))
    }

    @Test fun sharingOffAndUntrustedSummaryBounds() {
        val profile = LocalPlayerData()
        assertNull(MultiplayerProfileSummary.from(profile, false, listOf("first-grid")))
        val empty = requireNotNull(MultiplayerProfileSummary.from(profile, true))
        assertTrue(empty.isValid())
        assertFalse(empty.copy(soloSolved = -1).isValid())
        assertFalse(empty.copy(soloSolved = MAX_RECORDS, coopSolved = 1).isValid())
        assertFalse(empty.copy(cosmetics = Int.MAX_VALUE).isValid())
        assertFalse(empty.copy(achievements = 1, featuredAchievementIds = listOf("unknown")).isValid())
        assertFalse(empty.copy(achievements = 2, featuredAchievementIds = listOf("first-grid", "first-grid")).isValid())
        assertFalse(empty.copy(achievements = 0, featuredAchievementIds = listOf("first-grid")).isValid())
    }
    @Test fun supporterGiftsDoNotInflateOrdinaryProfileProgress() {
        val profile = LocalPlayerData(ownedCosmeticIds = listOf("rose"))
        val ordinary = requireNotNull(MultiplayerProfileSummary.from(profile, true))
        val gifted = profile.copy(ownedCosmeticIds = profile.ownedCosmeticIds + GiftCosmetics.pigeonPack)
        assertEquals(ordinary, MultiplayerProfileSummary.from(gifted, true))
        val ordinaryMaximum = (Cosmetics.knownIds - GiftCosmetics.ids).size
        assertTrue(ordinary.copy(cosmetics = ordinaryMaximum).isValid())
        assertFalse(ordinary.copy(cosmetics = ordinaryMaximum + 1).isValid())
    }

    @Test fun durableRewardsAreSharedWithoutExpandingRetainedWireCounts() {
        val archive = LifetimeStatistics.summarize((1..5).map {
            record("old-$it", SOLO, "SOLVED")
        })
        val journal = (0L until 3L).map {
            DailyResult(LocalDate.of(2027, 1, 1).plusDays(it).toString(),
                "daily-$it", "EASY", 1000, false, 0, 0)
        }
        val profile = LocalPlayerData(archivedSoloTotals = archive, dailyResults = journal)
        val summary = requireNotNull(MultiplayerProfileSummary.from(profile, true,
            listOf("steady-hand", "daily-3")))
        assertEquals(0, summary.soloSolved)
        assertEquals(0, summary.dailySolved)
        assertEquals(listOf("steady-hand", "daily-3"), summary.featuredAchievementIds)
        assertTrue(summary.isValid())
        assertTrue(summary.cosmetics > requireNotNull(MultiplayerProfileSummary.from(LocalPlayerData(), true)).cosmetics)
    }
}
