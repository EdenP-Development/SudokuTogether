package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

class CosmeticRedeemTest {
    // Dedicated gift IDs are fixtures for the redemption transaction.
    // Synthetic catalogs remain isolated from the production campaign.
    private val fixture = mapOf("TESTGIFT" to listOf("gift_cozy_heart", "gift_pigeon_friend", "gift_cozy_heart"))

    @Test fun normalizationAcceptsFriendlyFormatting() {
        assertEquals("TESTGIFT", CosmeticRedeem.normalize("  test-gift "))
        assertEquals("TESTGIFT", CosmeticRedeem.normalize("TeSt GiFt"))
        assertNull(CosmeticRedeem.normalize(""))
        assertNull(CosmeticRedeem.normalize("abc"))
        assertNull(CosmeticRedeem.normalize("test/gift"))
        assertNull(CosmeticRedeem.normalize("A".repeat(81)))
    }

    @Test fun redemptionGrantsDistinctOwnershipAndIsIdempotent() {
        val original = LocalPlayerData()
        val result = CosmeticRedeem.redeemFromCatalog(original, "test-gift", fixture)
        assertEquals(CosmeticRedeem.Status.REDEEMED, result.status)
        assertEquals(setOf("gift_cozy_heart", "gift_pigeon_friend"), result.grantedIds.toSet())
        assertEquals(original, result.profile.copy(ownedCosmeticIds = original.ownedCosmeticIds))
        val repeat = CosmeticRedeem.redeemFromCatalog(result.profile, "TESTGIFT", fixture)
        assertEquals(CosmeticRedeem.Status.ALREADY_OWNED, repeat.status)
        assertEquals(result.profile, repeat.profile)
        assertTrue(repeat.grantedIds.isEmpty())
    }

    @Test fun invalidCampaignsDoNotModifyOwnership() {
        val original = LocalPlayerData()
        for (ids in listOf(emptyList(), listOf("gift_cozy_heart", "unknown-item"),
            listOf("gift_cozy_heart", "daily_full_circle"), listOf("rose"))) {
            val result = CosmeticRedeem.redeemFromCatalog(original, "TESTGIFT", mapOf("TESTGIFT" to ids))
            assertEquals(CosmeticRedeem.Status.INVALID, result.status)
            assertEquals(original, result.profile)
        }
        assertEquals(original, CosmeticRedeem.redeem(original, "UNKNOWNGIFT").profile)
        assertEquals(CosmeticRedeem.Status.INVALID, CosmeticRedeem.redeem(original, "UNKNOWNGIFT").status)
    }
    @Test fun completePigeonPackGrantsAllFourAndPreservesExistingRewards() {
        val original = LocalPlayerData(ownedCosmeticIds = listOf("gift_soft_feather"))
        val catalog = mapOf("TESTCOO" to GiftCosmetics.pigeonPack)
        val expected = setOf("gift_pigeon_friend", "gift_pigeon_emblem", "gift_soft_feather", "gift_cozy_heart")
        assertEquals(expected, GiftCosmetics.pigeonPack.toSet())
        assertEquals(4, GiftCosmetics.pigeonPack.size)
        val fresh = CosmeticRedeem.redeemFromCatalog(LocalPlayerData(), "test-coo", catalog)
        assertEquals(CosmeticRedeem.Status.REDEEMED, fresh.status)
        assertEquals(expected, fresh.grantedIds.toSet())
        val partial = CosmeticRedeem.redeemFromCatalog(original, "test coo", catalog)
        assertEquals(CosmeticRedeem.Status.REDEEMED, partial.status)
        assertEquals(expected - "gift_soft_feather", partial.grantedIds.toSet())
        assertTrue(partial.profile.ownedCosmeticIds.containsAll(expected))
        assertEquals(original, partial.profile.copy(ownedCosmeticIds = original.ownedCosmeticIds))
        val repeat = CosmeticRedeem.redeemFromCatalog(partial.profile, "TESTCOO", catalog)
        assertEquals(CosmeticRedeem.Status.ALREADY_OWNED, repeat.status)
        assertEquals(partial.profile, repeat.profile)
        assertTrue(repeat.grantedIds.isEmpty())
    }
    @Test fun productionLittleCooCampaignGrantsExactlyFourAndIsIdempotent() {
        val before = LocalPlayerData()
        val receipt = CosmeticRedeem.redeem(before, " pigeon-love ")
        assertEquals(CosmeticRedeem.Status.REDEEMED, receipt.status)
        assertEquals(GiftCosmetics.pigeonPack.toSet(), receipt.grantedIds.toSet())
        assertEquals(4, receipt.grantedIds.size)
        assertEquals(before, receipt.profile.copy(ownedCosmeticIds = before.ownedCosmeticIds))
        val repeat = CosmeticRedeem.redeem(receipt.profile, "PIGEONLOVE")
        assertEquals(CosmeticRedeem.Status.ALREADY_OWNED, repeat.status)
        assertEquals(receipt.profile, repeat.profile)
        assertTrue(repeat.grantedIds.isEmpty())
    }
}
