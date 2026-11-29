package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

/** Explores fresh raw candidates for intermediate bands; no production changes. */
class Beta4ExperimentalBandsTest {
    private val units = (0..8).map { r -> (0..8).map { r*9+it } } +
        (0..8).map { c -> (0..8).map { it*9+c } } +
        (0..8).map { b -> (0..8).map { (b/3*3+it/3)*9+b%3*3+it%3 } }
    private val peers = (0..80).map { c -> units.filter { c in it }.flatten().distinct().filter { it != c } }
    private fun choices(board: IntArray, masks: IntArray): Set<Pair<Int,Int>> {
        val found = mutableSetOf<Pair<Int,Int>>()
        for (c in 0..80) if (board[c]==0 && Integer.bitCount(masks[c])==1)
            found.add(c to Integer.numberOfTrailingZeros(masks[c]))
        for (unit in units) for (d in 1..9) {
            if (unit.any { board[it]==d }) continue
            val locations=unit.filter { board[it]==0 && masks[it] and (1 shl d)!=0 }
            if (locations.size==1) found.add(locations.single() to d)
        }
        return found
    }
    @Test fun intermediateBands() {
        if (System.getenv("GRIDMATES_DIFFICULTY_AUDIT") != "1") return
        println("floor,seed,legacy,band,clues,elims,oneSingle,meanSingles,maxElimRun")
        for (floor in listOf(34,32,30,29)) for (seed in 21001L..21300L) {
            val p=Sudoku.generate(seed,floor)
            val a=HumanSudoku.assess(p)
            assertTrue(a.uniqueSolution)
            if (!a.logicallySolved) {
                println("$floor,$seed,${a.grade},UNSOLVED,${p.clues.count { it!=0 }},0,0,0,0")
                continue
            }
            val board=p.clues.toIntArray()
            val masks=IntArray(81) { c -> if(board[c]!=0) 0 else
                peers[c].fold(0x3FE) { m,peer -> m and (1 shl board[peer]).inv() } }
            var one=0; var sum=0; var run=0; var maxRun=0; var elims=0
            for(step in a.steps) {
                val available=choices(board,masks)
                sum+=available.size
                if(available.size==1) one++
                if(step.technique==HumanSudoku.Technique.NAKED_SINGLE || step.technique==HumanSudoku.Technique.HIDDEN_SINGLE) {
                    val c=step.cells.single(); val d=step.digits.single()
                    assertTrue((c to d) in available)
                    board[c]=d; masks[c]=0
                    peers[c].forEach { masks[it]=masks[it] and (1 shl d).inv() }
                    run=0
                } else {
                    assertTrue(available.isEmpty())
                    for(c in step.cells) for(d in step.digits) masks[c]=masks[c] and (1 shl d).inv()
                    elims++; run++; maxRun=maxOf(maxRun,run)
                }
            }
            assertTrue(Sudoku.complete(p,board.toList()))
            val mean=sum.toDouble()/a.steps.size
            // Exploratory thresholds, not calibrated human ratings.
            val band=when {
                a.grade==HumanSudoku.Grade.EASY && mean in 6.0..9.0 -> "CHALLENGING_SINGLES"
                a.grade==HumanSudoku.Grade.EASY && mean>9.0 -> "RELAXED_SINGLES"
                a.grade==HumanSudoku.Grade.EASY -> "LOW_CHOICE_SINGLES"
                a.grade==HumanSudoku.Grade.MEDIUM && elims<=2 && maxRun<=1 && mean>=6.0 -> "LIGHT_LOCKED"
                a.grade==HumanSudoku.Grade.MEDIUM -> "SUSTAINED_LOCKED"
                else -> "PAIRS"
            }
            println(listOf(floor,seed,a.grade,band,p.clues.count { it!=0 },elims,one,mean,maxRun).joinToString(","))
        }
    }
}
