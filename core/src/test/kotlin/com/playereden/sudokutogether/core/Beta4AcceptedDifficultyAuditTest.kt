package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Replays actual accepted production traces without modifying runtime grading. */
class Beta4AcceptedDifficultyAuditTest {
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
    @Test fun acceptedSupply() {
        if (System.getenv("GRIDMATES_DIFFICULTY_AUDIT") != "1") return
        println("tier,index,attempts,status,clues,elims,zeroSingles,oneSingle,meanSingles,maxElimRun,elapsedMicros")
        for (grade in listOf(HumanSudoku.Grade.EASY,HumanSudoku.Grade.MEDIUM,HumanSudoku.Grade.HARD)) {
            val rng=Random(82417L+grade.ordinal)
            var recent=emptyList<String>()
            repeat(100) { index ->
                var attempts=0
                val start=System.nanoTime()
                val result=try {
                    PuzzleSupply.nextRated(grade,recent,{ attempts++; rng.nextLong() })
                } catch (e: IllegalStateException) {
                    assertEquals(PuzzleSupply.MAX_RATED_ATTEMPTS,attempts)
                    println("$grade,$index,$attempts,EXHAUSTED,0,0,0,0,0,0,${(System.nanoTime()-start)/1000}")
                    null
                }
                if (result != null) {
                    val elapsed=(System.nanoTime()-start)/1000
                    val p=result.puzzle
                    recent=PuzzleSupply.remember(recent,p.id)
                    val board=p.clues.toIntArray()
                    val masks=IntArray(81) { c -> if(board[c]!=0) 0 else
                        peers[c].fold(0x3FE) { m,peer -> m and (1 shl board[peer]).inv() } }
                    var zero=0; var one=0; var sum=0; var run=0; var maxRun=0; var elims=0
                    for (step in result.assessment.steps) {
                        val available=choices(board,masks)
                        sum+=available.size
                        if(available.isEmpty()) zero++
                        if(available.size==1) one++
                        if(step.technique==HumanSudoku.Technique.NAKED_SINGLE || step.technique==HumanSudoku.Technique.HIDDEN_SINGLE) {
                            val c=step.cells.single(); val d=step.digits.single()
                            assertTrue("Trace placement must be available", (c to d) in available)
                            board[c]=d; masks[c]=0
                            peers[c].forEach { masks[it]=masks[it] and (1 shl d).inv() }
                            run=0
                        } else {
                            assertTrue("Elimination only after singles exhausted",available.isEmpty())
                            for(c in step.cells) for(d in step.digits) masks[c]=masks[c] and (1 shl d).inv()
                            elims++; run++; maxRun=maxOf(maxRun,run)
                        }
                    }
                    assertTrue(Sudoku.complete(p,board.toList()))
                    assertEquals(grade,result.assessment.grade)
                    println(listOf(grade,index,attempts,"OK",p.clues.count { it!=0 },elims,zero,one,
                        sum.toDouble()/result.assessment.steps.size,maxRun,elapsed).joinToString(","))
                }
            }
        }
    }
}
