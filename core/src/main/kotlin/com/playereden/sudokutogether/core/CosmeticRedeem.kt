package com.playereden.sudokutogether.core

import java.util.Locale

/** Offline cosmetic gifts only. Codes are intentionally shareable, not credentials. */
object CosmeticRedeem {
    enum class Status { INVALID, ALREADY_OWNED, REDEEMED }
    data class Result(val status: Status, val profile: LocalPlayerData, val grantedIds: List<String> = emptyList())

    // No public campaign is activated until its dedicated cosmetic assets are accepted.
    private val campaigns: Map<String, List<String>> = emptyMap()

    fun normalize(input: String): String? {
        if (input.length > 80) return null
        val code = input.trim().uppercase(Locale.ROOT).replace("-", "").replace(" ", "")
        return code.takeIf { it.matches(Regex("[A-Z0-9]{4,32}")) }
    }

    fun redeem(profile: LocalPlayerData, input: String): Result =
        redeemFromCatalog(profile, input, campaigns)

    internal fun redeemFromCatalog(profile: LocalPlayerData, input: String, catalog: Map<String, List<String>>): Result {
        val code = normalize(input) ?: return Result(Status.INVALID, profile)
        val ids = catalog[code]?.distinct() ?: return Result(Status.INVALID, profile)
        val annualIds = DailyRewards.catalog.map { it.id }.toSet()
        if (ids.isEmpty() || ids.any { it !in Cosmetics.knownIds || it in annualIds })
            return Result(Status.INVALID, profile)
        val owned = Cosmetics.preserveEarned(profile)
        val granted = ids.filter { !Cosmetics.allowed(it, owned.records, owned.ownedCosmeticIds) }
        if (granted.isEmpty()) return Result(Status.ALREADY_OWNED, profile)
        return Result(Status.REDEEMED, owned.copy(
            ownedCosmeticIds = (owned.ownedCosmeticIds + granted).distinct().sorted()
        ), granted)
    }
}
