package com.playereden.sudokutogether.core

/** Experimental Medium supplier. Not connected to production UI, Daily or network. */
object ExperimentalMediumSupply {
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

    fun meanSingles(p: Puzzle, assessment: HumanSudoku.Assessment): Double? {
        if (!assessment.uniqueSolution || !assessment.logicallySolved ||
            assessment.grade != HumanSudoku.Grade.EASY || assessment.steps.isEmpty()) return null
        val board=p.clues.toIntArray()
        val masks=IntArray(81) { c -> if(board[c]!=0) 0 else
            peers[c].fold(0x3FE) { m,peer -> m and (1 shl board[peer]).inv() } }
        var sum=0
        for(step in assessment.steps) {
            if(step.technique!=HumanSudoku.Technique.NAKED_SINGLE &&
                step.technique!=HumanSudoku.Technique.HIDDEN_SINGLE) return null
            val available=choices(board,masks)
            val c=step.cells.single(); val d=step.digits.single()
            if ((c to d) !in available) return null
            sum+=available.size
            board[c]=d; masks[c]=0
            peers[c].forEach { masks[it]=masks[it] and (1 shl d).inv() }
        }
        if (!Sudoku.complete(p,board.toList())) return null
        return sum.toDouble()/assessment.steps.size
    }

    fun next(recentIds: Collection<String>, seed: () -> Long,
             attempts: Int = PuzzleSupply.MAX_RATED_ATTEMPTS): Puzzle {
        require(attempts in 1..PuzzleSupply.MAX_RATED_ATTEMPTS)
        val blocked=recentIds.toHashSet()
        repeat(attempts) {
            val puzzle=Sudoku.generate(seed(),30)
            if(puzzle.id in blocked) return@repeat
            val mean=meanSingles(puzzle,HumanSudoku.assess(puzzle))
            if(mean!=null && mean in 6.0..9.0) return puzzle.copy(difficulty="MEDIUM")
        }
        error("Could not generate experimental Medium; no saved puzzle was replaced.")
    }
}
