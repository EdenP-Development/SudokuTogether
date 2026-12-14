package com.playereden.sudokutogether

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.playereden.sudokutogether.core.DailySchedule
import com.playereden.sudokutogether.core.Sudoku
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Independent Android execution against pinned JVM evidence, not regenerated expectations. */
@RunWith(AndroidJUnit4::class)
class DailyScheduleParityTest {
    @Test fun androidMatchesPublishedCandidateGoldenFixtures() {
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
            assertEquals(1, Sudoku.solutionCount(p.clues))
            assertEquals(p, DailySchedule.puzzle(date, DailySchedule.HYBRID))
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
}
