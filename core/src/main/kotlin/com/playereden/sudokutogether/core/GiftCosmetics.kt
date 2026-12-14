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
    data class Pack(val id: String, val title: String, val itemIds: List<String>)

    val pigeonPack: List<String> = (portraits + emblems).map { it.id }
    val packs = listOf(Pack("little_coo", "A Little Coo", pigeonPack))

    init {
        val registered = packs.flatMap { it.itemIds }
        require(registered.size == registered.distinct().size && registered.toSet() == ids)
    }

    fun ownedPacks(owned: Collection<String>): List<Pack> = packs.mapNotNull { pack ->
        val visible = pack.itemIds.filter { owns(it, owned) }
        if (visible.isEmpty()) null else pack.copy(itemIds = visible)
    }

    /** Gift ownership must never be inferred from gameplay counts. */
    fun owns(id: String, owned: Collection<String>): Boolean = id in ids && id in owned
}
