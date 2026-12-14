package com.playereden.sudokutogether.core

/** Curated gift-only assets. Registration is separate from campaign activation. */
object GiftCosmetics {
    val portraits = listOf(Cosmetic("gift_pigeon_friend", "Little Coo", "Redeem a gift code"))
    val emblems = listOf(
        Cosmetic("gift_pigeon_emblem", "Feathered Friend", "Redeem a gift code"),
        Cosmetic("gift_soft_feather", "Soft Feather", "Redeem a gift code"),
        Cosmetic("gift_cozy_heart", "With Love", "Redeem a gift code")
    )
    val ids: Set<String> = (portraits + emblems).map { it.id }.toSet()
    val pigeonPack: List<String> = (portraits + emblems).map { it.id }

    /** Gift ownership must never be inferred from gameplay counts. */
    fun owns(id: String, owned: Collection<String>): Boolean = id in ids && id in owned
}
