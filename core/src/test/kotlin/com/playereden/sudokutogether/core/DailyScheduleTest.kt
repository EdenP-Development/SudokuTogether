package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.DayOfWeek

class DailyScheduleTest {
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
