package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

class DailyResultShareTest {
    @Test fun formatsOnlyApprovedResultFields() {
        val result = DailyResult("2027-01-02","standard-0123456789abcdef","HARD",522999L,false,0,0)
        assertEquals(listOf("GridMates: Sudoku — Daily","2027-01-02 · Hard","Time: 8:42",
            "Hints: 0 · Checks: 0","Unassisted","Puzzle: standard-0123456789abcdef",
            "Offline, self-reported result").joinToString("\n"),DailyResultShare.format(result))
    }
    @Test fun assistedResultRetainsHonestCounts() {
        val result = DailyResult("2027-01-03","standard-0123456789abcdef","EASY",9000L,true,2,1)
        val shared = DailyResultShare.format(result)
        assertTrue(shared.contains("Time: 0:09"))
        assertTrue(shared.contains("Hints: 2 · Checks: 1"))
        assertTrue(shared.contains("\nAssisted\n"))
    }
}
