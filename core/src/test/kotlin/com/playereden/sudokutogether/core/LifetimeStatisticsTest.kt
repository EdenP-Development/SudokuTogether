package com.playereden.sudokutogether.core

import org.junit.Test
import org.junit.Assert.*

class LifetimeStatisticsTest {
    private fun record(id: Int, mode: String = SOLO, result: String = "SOLVED",
                       difficulty: String? = "EASY", assisted: Boolean = false, ms: Long = 1000) =
        GameRecord("record-$id", mode, result, "puzzle-$id", ms, 10, 1000,
            difficulty = difficulty, assisted = assisted)

    @Test fun legacyHistoryNeedsNoInventedArchive() {
        val a = record(1, ms = 100)
        val b = record(2, assisted = true, ms = 200)
        val c = record(3, difficulty = null, ms = 300)
        val result = LifetimeStatistics.summarize(listOf(a, b, c, a))
        assertEquals(3L, result.solo.solved)
        assertEquals(2L, result.easy.solved)
        assertEquals(600L, result.solo.totalMs)
        assertEquals(100L, result.solo.bestUnassistedMs!!)
        assertEquals(200L, result.solo.bestAssistedMs!!)
    }

    @Test fun pruningPreservesLifetimeCountsAndBestTime() {
        val previous = (1..MAX_RECORDS).map { record(it, ms = it.toLong()) }
        val next = previous.drop(1) + record(MAX_RECORDS + 1, ms = 20000)
        val archived = LifetimeStatistics.archiveEvicted(previous, next, LifetimeTotals())
        assertEquals(1L, archived.solo.solved)
        val total = LifetimeStatistics.summarize(next, archived)
        assertEquals(MAX_RECORDS.toLong() + 1, total.solo.solved)
        assertEquals(1L, total.solo.bestUnassistedMs!!)
        assertEquals(archived, LifetimeStatistics.archiveEvicted(next, next, archived))
    }

    @Test fun dailyIsSeparateAndMultiplayerOutcomesStayDistinct() {
        val result = LifetimeStatistics.summarize(listOf(
            record(1, DAILY), record(2, COOP), record(3, VERSUS, "WIN"),
            record(4, VERSUS, "LOSS"), record(5, VERSUS, "DRAW"),
            record(6, VERSUS, "ABANDONED")
        ))
        assertEquals(0L, result.solo.solved)
        assertEquals(1L, result.coop)
        assertEquals(1L, result.wins)
        assertEquals(1L, result.losses)
        assertEquals(1L, result.draws)
    }

    @Test fun arbitraryDeletionIsNotAnAppendTransition() {
        assertTrue(runCatching {
            LifetimeStatistics.archiveEvicted(listOf(record(1), record(2)), listOf(record(2)), LifetimeTotals())
        }.isFailure)
    }

    @Test fun rejectsNonPrefixDeletionAndRecordMutation() {
        val before = (1..MAX_RECORDS).map { record(it) }
        val middleDeleted = before.filterNot { it.id == "record-50" } + record(MAX_RECORDS + 1)
        assertTrue(runCatching { LifetimeStatistics.archiveEvicted(before, middleDeleted, LifetimeTotals()) }.isFailure)
        val changed = before.toMutableList().apply { this[0] = this[0].copy(elapsedMs = 12) }
        assertTrue(runCatching { LifetimeStatistics.archiveEvicted(before, changed, LifetimeTotals()) }.isFailure)
    }

    @Test fun rejectsDuplicateIdsInTransition() {
        val a = record(1)
        assertTrue(runCatching { LifetimeStatistics.archiveEvicted(listOf(a), listOf(a, a), LifetimeTotals()) }.isFailure)
    }

    @Test fun soloArchiveExcludesEvictedMultiplayerAndDailyRecords() {
        val previous = listOf(record(1, COOP), record(2, DAILY), record(3)) +
            (4..MAX_RECORDS).map { record(it) }
        val next = previous.drop(3) + (MAX_RECORDS + 1..MAX_RECORDS + 3).map { record(it) }
        val archived = LifetimeStatistics.archiveSoloEvicted(previous, next, LifetimeTotals())
        assertEquals(1L, archived.solo.solved)
        assertEquals(0L, archived.coop)
        assertEquals(0L, archived.wins)
        // Two non-Solo originals, three new Solo completions; one evicted Solo remains counted.
        assertEquals(MAX_RECORDS.toLong() + 1, LifetimeStatistics.summarize(next, archived).solo.solved)
        assertEquals(MAX_RECORDS.toLong(), LifetimeStatistics.summarize(next).solo.solved)
    }

    @Test fun rejectsMalformedSoloArchive() {
        for (bad in listOf(
            LifetimeTotals(wins = 1),
            LifetimeTotals(solo = SoloTotals(unassisted = -1)),
            LifetimeTotals(solo = SoloTotals(unassisted = 1)),
            LifetimeTotals(easy = SoloTotals(unassisted = 1, bestUnassistedMs = 0)),
            LifetimeTotals(solo = SoloTotals(unassisted = 1, totalMs = 10, bestUnassistedMs = 11))
        )) assertTrue(runCatching { LifetimeStatistics.validateSoloArchive(bad) }.isFailure)
    }

    @Test fun legacyDuplicateSlotsDoNotBlockLegitimatePruning() {
        val first = record(1)
        val duplicate = record(2)
        val previous = listOf(first, duplicate, duplicate) + (3 until MAX_RECORDS).map { record(it) }
        assertEquals(MAX_RECORDS, previous.size)
        val next = previous.drop(1) + record(MAX_RECORDS)
        val archive = LifetimeStatistics.archiveSoloEvicted(previous, next, LifetimeTotals())
        assertEquals(1L, archive.solo.solved)
        assertEquals(MAX_RECORDS.toLong(), LifetimeStatistics.summarize(next, archive).solo.solved)
        val nextAgain = next.drop(1) + record(MAX_RECORDS + 1)
        assertEquals(archive, LifetimeStatistics.archiveSoloEvicted(next, nextAgain, archive))
        val final = nextAgain.drop(1) + record(MAX_RECORDS + 2)
        assertEquals(2L, LifetimeStatistics.archiveSoloEvicted(nextAgain, final, archive).solo.solved)
        assertThrows(IllegalArgumentException::class.java) {
            LifetimeStatistics.archiveSoloEvicted(previous, previous.drop(1), LifetimeTotals())
        }
        assertThrows(IllegalArgumentException::class.java) {
            LifetimeStatistics.archiveSoloEvicted(previous, previous.drop(2) + listOf(record(MAX_RECORDS), record(MAX_RECORDS)), LifetimeTotals())
        }
    }
}
