package com.playereden.sudokutogether.core

import org.junit.Assert.*
import org.junit.Test

class CosmeticRedeemTest {
    // Existing cosmetic IDs are fixtures for the redemption transaction only.
    // Production gift eligibility will be narrowed to the dedicated Gifts catalog.
    private val fixture = mapOf("TESTGIFT" to listOf("rose", "woodland_beaver", "rose"))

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
        assertEquals(setOf("rose", "woodland_beaver"), result.grantedIds.toSet())
        assertEquals(original, result.profile.copy(ownedCosmeticIds = original.ownedCosmeticIds))
        val repeat = CosmeticRedeem.redeemFromCatalog(result.profile, "TESTGIFT", fixture)
        assertEquals(CosmeticRedeem.Status.ALREADY_OWNED, repeat.status)
        assertEquals(result.profile, repeat.profile)
        assertTrue(repeat.grantedIds.isEmpty())
    }

    @Test fun invalidCampaignsDoNotModifyOwnership() {
        val original = LocalPlayerData()
        for (ids in listOf(emptyList(), listOf("rose", "unknown-item"),
            listOf("rose", "daily_full_circle"))) {
            val result = CosmeticRedeem.redeemFromCatalog(original, "TESTGIFT", mapOf("TESTGIFT" to ids))
            assertEquals(CosmeticRedeem.Status.INVALID, result.status)
            assertEquals(original, result.profile)
        }
        assertEquals(original, CosmeticRedeem.redeem(original, "PIGEONLOVE").profile)
        assertEquals(CosmeticRedeem.Status.INVALID, CosmeticRedeem.redeem(original, "PIGEONLOVE").status)
    }
}
