package com.playereden.sudokutogether.core

import kotlinx.serialization.Serializable
import java.time.LocalDate

/**
 * Display-only, self-reported summary of retained local records and earned items.
 * Deliberately excludes player identifiers, dates, puzzle contents and history.
 * Not an entitlement or an authoritative competitive score.
 */
@Serializable
data class MultiplayerProfileSummary(
    val soloSolved: Int,
    val dailySolved: Int,
    val coopSolved: Int,
    val versusWins: Int,
    val versusLosses: Int,
    val versusDraws: Int,
    val achievements: Int,
    val cosmetics: Int,
    val featuredAchievementIds: List<String> = emptyList()
) {
    fun isValid(): Boolean {
        val counts = listOf(soloSolved, dailySolved, coopSolved, versusWins, versusLosses, versusDraws)
        return counts.all { it in 0..MAX_RECORDS } &&
            counts.sumOf { it.toLong() } <= MAX_RECORDS.toLong() &&
            achievements in 0..Achievements.knownIds.size &&
            cosmetics in 0..(Cosmetics.knownIds - GiftCosmetics.ids).size &&
            featuredAchievementIds.size <= minOf(MAX_FEATURED, achievements) &&
            featuredAchievementIds.distinct().size == featuredAchievementIds.size &&
            featuredAchievementIds.all { it in Achievements.knownIds }
    }

    companion object {
        const val MAX_FEATURED = 3

        /** A disabled sharing preference exposes no summary, including featured IDs. */
        fun from(profile: LocalPlayerData, sharingEnabled: Boolean,
                 featured: List<String> = emptyList()): MultiplayerProfileSummary? {
            if (!sharingEnabled) return null
            val records = profile.records.takeLast(MAX_RECORDS).distinctBy { it.id }
            val earned = Achievements.progress(records, profile.earnedAchievementIds, profile.dailyResults, profile.archivedSoloTotals)
                .filter { it.unlocked }.map { it.id }.toSet()
            val stats = PersonalPlay.stats(profile.copy(records = records))
            val daily = records.asSequence().filter { it.mode == DAILY && it.result == "SOLVED" }
                .mapNotNull { it.dailyDate }
                .filter { runCatching { LocalDate.parse(it).toString() == it }.getOrDefault(false) }
                .toSet().size
            return MultiplayerProfileSummary(
                soloSolved = stats.soloWins, dailySolved = daily, coopSolved = stats.coopCompletions,
                versusWins = stats.versusWins, versusLosses = stats.versusLosses,
                versusDraws = stats.versusDraws, achievements = earned.size,
                cosmetics = Cosmetics.progressAll(records, profile.ownedCosmeticIds, profile.dailyResults,
                    profile.dailyCollection.size, profile.archivedSoloTotals).count { it.key !in GiftCosmetics.ids && it.value.unlocked },
                featuredAchievementIds = featured.asSequence().filter { it in earned }.distinct()
                    .take(MAX_FEATURED).toList()
            ).also { check(it.isValid()) }
        }
    }
}
