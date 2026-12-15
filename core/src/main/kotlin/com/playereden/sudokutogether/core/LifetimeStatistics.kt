package com.playereden.sudokutogether.core

import kotlinx.serialization.Serializable

/** Aggregate only records already evicted from retained history.
 * Kept separate from the current record window to avoid migration double counting.
 * Persisted Solo aggregates exclude Daily and multiplayer results. */
@Serializable data class LifetimeTotals(
    val solo: SoloTotals = SoloTotals(),
    val easy: SoloTotals = SoloTotals(),
    val medium: SoloTotals = SoloTotals(),
    val hard: SoloTotals = SoloTotals(),
    val coop: Long = 0,
    val wins: Long = 0,
    val losses: Long = 0,
    val draws: Long = 0
)

@Serializable data class SoloTotals(
    val unassisted: Long = 0,
    val assisted: Long = 0,
    val totalMs: Long = 0,
    val bestUnassistedMs: Long? = null,
    val bestAssistedMs: Long? = null
) {
    val solved: Long get() = Math.addExact(unassisted, assisted)
    fun add(record: GameRecord): SoloTotals {
        require(record.elapsedMs >= 0)
        return copy(
            unassisted = Math.addExact(unassisted, if (record.assisted) 0L else 1L),
            assisted = Math.addExact(assisted, if (record.assisted) 1L else 0L),
            totalMs = Math.addExact(totalMs, record.elapsedMs),
            bestUnassistedMs = if (record.assisted) bestUnassistedMs else minOf(bestUnassistedMs ?: record.elapsedMs, record.elapsedMs),
            bestAssistedMs = if (!record.assisted) bestAssistedMs else minOf(bestAssistedMs ?: record.elapsedMs, record.elapsedMs)
        )
    }
}

object LifetimeStatistics {
    /** Production candidate: archive Solo results only. Multiplayer retains its existing
     * record-window semantics until historical replay identity has a separate solution. */
    fun archiveSoloEvicted(previous: List<GameRecord>, next: List<GameRecord>,
                           archived: LifetimeTotals): LifetimeTotals {
        validateSoloArchive(archived)
        require(previous.size <= MAX_RECORDS && next.size <= MAX_RECORDS)
        if (previous == next) return archived
        // Old saves may contain duplicate IDs. Validate the actual retained window
        // before deduplicating for statistics; duplicates still occupy history slots.
        val previousIds = previous.map { it.id }.toHashSet()
        val added = next.takeLastWhile { it.id !in previousIds }
        require(added.map { it.id }.toSet().size == added.size)
        require(next == (previous + added).takeLast(MAX_RECORDS))
        val retainedIds = next.map { it.id }.toHashSet()
        val evicted = previous.take((previous.size + added.size - MAX_RECORDS).coerceAtLeast(0))
        val updated = summarize(evicted.filter { it.id !in retainedIds && it.mode == SOLO }, archived)
        return updated.copy(coop = 0, wins = 0, losses = 0, draws = 0).also(::validateSoloArchive)
    }

    fun validateSoloArchive(totals: LifetimeTotals) {
        require(totals.coop == 0L && totals.wins == 0L && totals.losses == 0L && totals.draws == 0L)
        for (bucket in listOf(totals.solo, totals.easy, totals.medium, totals.hard)) {
            require(bucket.unassisted >= 0 && bucket.assisted >= 0 && bucket.totalMs >= 0)
            require((bucket.bestUnassistedMs != null) == (bucket.unassisted > 0))
            require((bucket.bestAssistedMs != null) == (bucket.assisted > 0))
            require(listOfNotNull(bucket.bestUnassistedMs, bucket.bestAssistedMs).all { it in 0..bucket.totalMs })
            require(bucket.solved <= 1_000_000_000L)
            require(bucket.solved != 0L || bucket.totalMs == 0L)
        }
        val tiers = listOf(totals.easy, totals.medium, totals.hard)
        require(tiers.sumOf { it.unassisted } <= totals.solo.unassisted)
        require(tiers.sumOf { it.assisted } <= totals.solo.assisted)
        var remainingMs = totals.solo.totalMs
        for (tier in tiers) {
            require(tier.totalMs <= remainingMs)
            remainingMs -= tier.totalMs
            tier.bestUnassistedMs?.let { require(totals.solo.bestUnassistedMs!! <= it) }
            tier.bestAssistedMs?.let { require(totals.solo.bestAssistedMs!! <= it) }
        }
    }

    /** Caller supplies a unique, disjoint record window. Daily has its own ledger. */
    fun summarize(records: List<GameRecord>, archived: LifetimeTotals = LifetimeTotals()): LifetimeTotals =
        records.distinctBy { it.id }.fold(archived) { totals, record ->
            when {
                record.mode == SOLO && record.result == "SOLVED" -> totals.copy(
                    solo = totals.solo.add(record),
                    easy = if (record.difficulty == "EASY") totals.easy.add(record) else totals.easy,
                    medium = if (record.difficulty == "MEDIUM") totals.medium.add(record) else totals.medium,
                    hard = if (record.difficulty == "HARD") totals.hard.add(record) else totals.hard
                )
                record.mode == COOP && record.result == "SOLVED" -> totals.copy(coop = Math.addExact(totals.coop, 1L))
                record.mode == VERSUS && record.result == "WIN" -> totals.copy(wins = Math.addExact(totals.wins, 1L))
                record.mode == VERSUS && record.result == "LOSS" -> totals.copy(losses = Math.addExact(totals.losses, 1L))
                record.mode == VERSUS && record.result == "DRAW" -> totals.copy(draws = Math.addExact(totals.draws, 1L))
                else -> totals
            }
        }

    /** Only append/prune transitions are accepted; restore is a separate transaction.
     * The caller must still prevent replay of completion IDs outside the retained window. */
    fun archiveEvicted(previous: List<GameRecord>, next: List<GameRecord>,
                       archived: LifetimeTotals): LifetimeTotals {
        require(previous.size <= MAX_RECORDS && next.size <= MAX_RECORDS)
        require(previous.distinctBy { it.id }.size == previous.size && next.distinctBy { it.id }.size == next.size)
        if (previous == next) return archived
        val nextIds = next.map { it.id }.toSet()
        val previousIds = previous.map { it.id }.toSet()
        val evicted = previous.takeWhile { it.id !in nextIds }
        val retained = previous.drop(evicted.size)
        require(next.take(retained.size) == retained)
        require(next.drop(retained.size).none { it.id in previousIds })
        require(evicted.size == maxOf(0, previous.size + next.size - retained.size - MAX_RECORDS))
        return summarize(evicted, archived)
    }
}
