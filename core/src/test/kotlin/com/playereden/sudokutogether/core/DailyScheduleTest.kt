package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.DayOfWeek

class DailyScheduleTest {
    @Test fun approvedReleaseBoundaryAndCountdown() {
        val activation = DailySchedule.RELEASE_ACTIVATION_DATE
        assertEquals("2027-01-01", activation)
        assertEquals(DailySchedule.LEGACY, DailySchedule.versionFor("2026-12-31", activation))
        assertEquals(DailySchedule.HYBRID, DailySchedule.versionFor("2027-01-01", activation))
        assertEquals(18L, DailySchedule.daysUntilActivation("2026-12-14"))
        assertEquals(1L, DailySchedule.daysUntilActivation("2026-12-31"))
        assertEquals(0L, DailySchedule.daysUntilActivation("2027-01-01"))
        assertEquals(0L, DailySchedule.daysUntilActivation("2028-01-01"))
        assertNull(DailySchedule.daysUntilActivation("2026-12-31", null))
    }

    @Test fun activationIsExplicitAndLegacyIsUnchanged() {
        assertEquals(1,DailySchedule.versionFor("2027-01-01",null))
        assertEquals(1,DailySchedule.versionFor("2027-01-01","2027-01-02"))
        assertEquals(2,DailySchedule.versionFor("2027-01-02","2027-01-02"))
        for (date in listOf("2026-10-27","2026-12-31","2027-01-02","2028-02-29"))
            assertEquals(DailyChallenge.puzzle(date),DailySchedule.puzzle(date,1))
    }

    @Test fun weekdayScheduleAndDeterminism() {
        val start = LocalDate.of(2027,1,4)
        val expected = listOf("EASY","EASY","MEDIUM","EASY","EASY","HARD","EASY")
        for (i in 0..6) {
            val date = start.plusDays(i.toLong()).toString()
            assertEquals(expected[i],DailySchedule.difficulty(date,2))
            val p = DailySchedule.puzzle(date,2)
            assertEquals(p,DailySchedule.puzzle(date,2))
            assertEquals(expected[i],p.difficulty)
            assertEquals(1,Sudoku.solutionCount(p.clues))
        }
    }

    @Test fun publishedCandidateGoldenFixtures() {
        // Captured from accepted CI run 48263414606; do not regenerate on drift.
        val hybrid = listOf(
            listOf("2027-01-01", "EASY", "standard-f8d57df73c63ca4f", "000050000200968003906041070750006200063000900140005368001000805427080100098603000"),
            listOf("2027-01-02", "HARD", "standard-931d9a06308a8ce7", "000000046000002000002951000014000080007004003500800000300040610090000000048000037"),
            listOf("2027-01-06", "MEDIUM", "standard-cac26aae82b4e628", "000040780005000603000587190000800019028000000100005070290130006340000000506020400"),
            listOf("2028-02-29", "EASY", "standard-76d346befde38b22", "040002000810043700002800000400560003130400070567108492390004058000680019000300040"),
            listOf("2036-12-31", "MEDIUM", "standard-f10b8be0131ab10c", "730005000000083900100002807000000070045620008000800549207000005060200190090006080")
        )
        for ((date, grade, id, clues) in hybrid) {
            val p = DailySchedule.puzzle(date, DailySchedule.HYBRID)
            assertEquals(id, p.id)
            assertEquals(grade, p.difficulty)
            assertEquals(clues, p.clues.joinToString(""))
        }
        val legacy = mapOf(
            "2027-01-01" to "standard-dadcc086cc8c2a41",
            "2027-01-02" to "standard-b935485811aa4b59",
            "2027-01-06" to "standard-4ca9d932d5dbdf44",
            "2028-02-29" to "standard-fe3cc406a7f5a66f",
            "2036-12-31" to "standard-47c6e0c7dd664394"
        )
        for ((date,id) in legacy)
            assertEquals(id, DailySchedule.puzzle(date, DailySchedule.LEGACY).id)
    }

    @Test fun versionedOpenPreservesLegacyAndAwardsOnlyCurrentHybridCompletion() {
        val date = "2027-01-02"
        val activation = "2027-01-01"
        val legacy = DailyChallenge.open(LocalPlayerData(),date,1000L)
        assertEquals(legacy,DailyChallenge.openVersioned(legacy,date,date,2000L,activation))
        val opened = DailyChallenge.openVersioned(LocalPlayerData(),date,date,1000L,activation)
        val session = opened.dailyProgress.single()
        assertEquals(DailySchedule.HYBRID,session.scheduleVersion)
        assertEquals("HARD",session.solo.puzzle.difficulty)
        val cells = session.solo.puzzle.clues.toMutableList()
        fun solve(): Boolean {
            val i = cells.indexOf(0)
            if (i < 0) return Sudoku.complete(session.solo.puzzle,cells)
            for (n in 1..9) {
                cells[i] = n
                if (Sudoku.conflicts(cells).isEmpty() && solve()) return true
            }
            cells[i] = 0
            return false
        }
        assertTrue(solve())
        val finished = session.solo.copy(cells = cells.map { Cell(it) },finishedAtMs = 2000L,elapsedMs = 1000L)
        val late = DailyChallenge.complete(opened,date,finished,"2027-01-03",activation)
        assertTrue(late.dailyCollection.isEmpty())
        assertEquals(1,late.dailyResults.size)
        val done = DailyChallenge.complete(opened,date,finished,date,activation)
        assertEquals(listOf(DailyCollectionEntry("01-02",date)),done.dailyCollection)
        assertEquals(DailySchedule.HYBRID,done.records.single().dailyScheduleVersion)
        assertEquals(done,DailyChallenge.complete(done,date,finished,date,activation))
    }

    @Test fun decadeCandidateAudit() {
        if (System.getenv("GRIDMATES_DAILY_V2_AUDIT") != "1") return
        val start = LocalDate.of(2027,1,1)
        val ids = mutableSetOf<String>()
        repeat(3653) { i ->
            val day = start.plusDays(i.toLong())
            val date = day.toString()
            val begin = System.nanoTime()
            val p = DailySchedule.puzzle(date,2)
            val micros = (System.nanoTime()-begin)/1000
            val a = HumanSudoku.assess(p)
            assertEquals(1,Sudoku.solutionCount(p.clues))
            assertTrue(a.uniqueSolution && a.logicallySolved)
            assertEquals(DailySchedule.difficulty(date,2),p.difficulty)
            when (day.dayOfWeek) {
                DayOfWeek.WEDNESDAY -> {
                    assertEquals(HumanSudoku.Grade.EASY,a.grade)
                    assertTrue(ExperimentalMediumSupply.meanSingles(p,a)!! in 6.0..9.0)
                }
                DayOfWeek.SATURDAY -> assertEquals(HumanSudoku.Grade.HARD,a.grade)
                else -> assertEquals(HumanSudoku.Grade.EASY,a.grade)
            }
            assertTrue("Repeated ID on $date",ids.add(p.id))
            assertEquals(p,DailySchedule.puzzle(date,2))
            println(listOf("DAILY_V2",date,p.difficulty,p.id,p.clues.joinToString(""),micros).joinToString(","))
        }
        assertEquals(3653,ids.size)
    }
}
