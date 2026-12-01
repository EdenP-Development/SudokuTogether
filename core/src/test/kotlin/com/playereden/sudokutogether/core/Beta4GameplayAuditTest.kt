package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

/** Release audit: exercise date boundaries and goal projection without modifying production rules. */
class Beta4GameplayAuditTest {
    @Test fun dailyYearBoundaryAndLeapDayAreDeterministicAndValid() {
        val dates = listOf("2026-12-31", "2027-01-01", "2028-02-28", "2028-02-29", "2028-03-01")
        for (date in dates) {
            val p = DailyChallenge.puzzle(date)
            assertEquals(p, DailyChallenge.puzzle(date))
            assertEquals("EASY", p.difficulty)
            assertEquals(1, Sudoku.solutionCount(p.clues))
            assertEquals(HumanSudoku.Grade.EASY, HumanSudoku.assess(p).grade)
        }
    }

    @Test fun dailyGoalMatchesCatalogAndSkipsAlreadyOwnedItemsAcrossMilestones() {
        val owned = mutableListOf<String>()
        var records = emptyList<GameRecord>()
        val first = requireNotNull(Cosmetics.nextDailyGoal(records))
        assertEquals("garden_strawberry", first.first.id)
        assertEquals(2, first.second.alternateTarget)
        // A previously earned goal must never be advertised again after record pruning.
        owned.add(first.first.id)
        assertEquals("ocean_seahorse", Cosmetics.nextDailyGoal(records, owned)!!.first.id)
        val start = LocalDate.of(2026, 12, 1)
        repeat(30) { offset ->
            val date = start.plusDays(offset.toLong()).toString()
            val record = GameRecord("daily-$offset", DAILY, "SOLVED", "p-$offset",
                120000L, 4, offset.toLong(), "EASY", dailyDate = date, assisted = true)
            records = records + record + record + record.copy(id = "duplicate-date-$offset")
            assertEquals(offset + 1, DailyChallenge.completedDays(records))
            val goal = Cosmetics.nextDailyGoal(records, owned)
            if (goal != null) {
                assertEquals(Cosmetics.progress(goal.first.id, records, owned), goal.second)
                assertFalse(goal.second.unlocked)
                assertEquals(offset + 1, goal.second.alternateCurrent)
                assertTrue(goal.second.alternateTarget > offset + 1)
                assertFalse(goal.first.id in owned)
            }
        }
        assertNull(Cosmetics.nextDailyGoal(records, owned))
    }
}
