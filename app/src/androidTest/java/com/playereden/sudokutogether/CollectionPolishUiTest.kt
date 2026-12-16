package com.playereden.sudokutogether

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.playereden.sudokutogether.core.Appearance
import com.playereden.sudokutogether.core.COOP
import com.playereden.sudokutogether.core.GameRecord
import com.playereden.sudokutogether.core.LocalPlayerData
import com.playereden.sudokutogether.core.VERSUS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CollectionPolishUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun albumNavigationPreservesTotalsAndDoesNotExposeSearch() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_icon_search").assertDoesNotExist()
        compose.onNodeWithText("1 of 77 available").assertExists()
        compose.onNodeWithTag("collection_album_OCEAN").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_ocean_octopus").assertExists()
        compose.onNodeWithTag("portrait_farm_cow").assertDoesNotExist()
        compose.onNodeWithTag("collection_album_back").performScrollTo().performClick()
        compose.onNodeWithText("1 of 77 available").assertExists()
        compose.onNodeWithTag("collection_album_FARM").assertExists()
    }

    @Test fun dailyAlbumShowsEarnedAndLockedEmblemsWithCorrectEquipActions() {
        val data = com.playereden.sudokutogether.core.Cosmetics.preserveEarned(
            LocalPlayerData(dailyCollection = listOf(
                com.playereden.sudokutogether.core.DailyCollectionEntry("01-01", "2027-01-01")
            ))
        )
        val state = mutableStateOf(GameUiState(page = Page.PROFILE, profile = data))
        val actions = polishActions(cosmetic = { group, id ->
            assertEquals("emblem", group)
            assertEquals("daily_first_entry", id)
            state.value = state.value.copy(appearance = Appearance(emblem = id))
        })
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, actions, {}) } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_DAILY").performScrollTo().performClick()
        compose.onNodeWithText("1 of 6 available").assertExists()
        compose.onNodeWithTag("cosmetic_emblem_daily_full_circle").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("cosmetic_emblem_daily_first_entry").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").performClick()
        compose.onNodeWithTag("cosmetic_emblem_daily_first_entry").assertIsSelected()
    }

    @Test fun defaultProfileGuidanceExplainsEarnedPortraits() {
        compose.setContent {
            SudokuTogetherTheme { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) }
        }
        compose.onNodeWithText("Earn Owl with your first completed puzzle, then collect more player icons as you play.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test fun compactProfileActionsEditTheNameAndOpenPlayerIconsAtLargeText() {
        val state = mutableStateOf(GameUiState(page = Page.PROFILE, name = "Happy Maple Fox"))
        val actions = polishActions().copy(name = { state.value = state.value.copy(name = it) })
        compose.setContent {
            SudokuTogetherTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    Box(Modifier.width(320.dp).fillMaxHeight()) { SudokuApp(state.value, actions, {}) }
                }
            }
        }

        val edit = compose.onNodeWithContentDescription("Edit name").assertIsDisplayed()
        val editBounds = edit.getUnclippedBoundsInRoot()
        val editWidth = editBounds.right - editBounds.left
        // The pixel-to-dp conversion can report exactly 48dp as 47.999985dp.
        // Tolerate numerical precision only, never an appreciably smaller target.
        assertTrue("Edit name target must be 48dp; actual=$editWidth, bounds=$editBounds",
            editWidth + 0.001.dp >= 48.dp)
        edit.performClick()
        compose.onNodeWithTag("name_preview").assertTextEquals("Happy Maple Fox")
        compose.onNodeWithTag("player_name").assertDoesNotExist()
        compose.onNodeWithTag("name_first_next").performScrollTo().performClick()
        compose.onNodeWithTag("name_preview").assertTextEquals("Clever Maple Fox")
        compose.onNodeWithTag("name_confirm").performClick()
        compose.onNodeWithText("Clever Maple Fox").assertIsDisplayed()

        compose.onNodeWithText("Change icon").performScrollTo().performClick()
        compose.onNodeWithTag("nav_collection").assertIsSelected()
        compose.onNodeWithText("Player icons").assertIsSelected()
        compose.onNodeWithTag("collection_album_BASIC").performScrollTo().performClick()
        compose.onNodeWithTag("cosmetic_emblem_tile").performScrollTo().assertIsDisplayed()
    }

    @Test fun albumsKeepEquippedAndLockedItemsTogetherWithoutDuplication() {
        val data = LocalPlayerData(records = listOf(GameRecord("race", VERSUS, "WIN", "p", 1000, 1, 1000)), ownedCosmeticIds = listOf("woodland_rabbit"))
        val state = mutableStateOf(GameUiState(page = Page.PROFILE, profile = data,
            appearance = Appearance(portrait = "woodland_rabbit")))
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, polishActions(), {}) } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithText("5 of 77 available").assertExists()
        for (album in listOf("BASIC","WOODLAND","OCEAN","GARDEN","FARM","SPACE","DAILY"))
            compose.onNodeWithTag("collection_album_$album").assertExists()
        compose.onNodeWithTag("collection_album_WOODLAND").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_woodland_rabbit").assertIsSelected()
        compose.onAllNodesWithTag("portrait_woodland_rabbit").assertCountEquals(1)
        compose.onNodeWithTag("portrait_woodland_skunk").assertExists()
        compose.onNodeWithTag("portrait_farm_chicken").assertDoesNotExist()
        compose.runOnIdle { state.value = state.value.copy(profile = data.copy(records = emptyList())) }
        compose.onNodeWithTag("portrait_woodland_rabbit").assertIsSelected()
        compose.onNodeWithTag("collection_album_back").performScrollTo().performClick()
        compose.onNodeWithText("2 of 77 available").assertExists()
    }

    @Test fun ownershipFilterKeepsChapterTotalsAndDoesNotChangeUnlocks() {
        compose.setContent {
            SudokuTogetherTheme { SudokuApp(GameUiState(page = Page.PROFILE, profile = LocalPlayerData(records = List(2) { GameRecord("farm-filter-$it", COOP, "SOLVED", "p-$it", 1000, 1, 1000) })), polishActions(), {}) }
        }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_FARM").performScrollTo().performClick()
        compose.onNodeWithText("1 of 12 available").assertExists()
        compose.onNodeWithTag("collection_ownership_AVAILABLE").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("portrait_farm_cow").assertExists()
        compose.onNodeWithTag("portrait_farm_chicken").assertDoesNotExist()
        compose.onNodeWithTag("collection_filtered_count").assertTextEquals("Showing 1 of 12 items")
        compose.onNodeWithTag("collection_ownership_LOCKED").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("portrait_farm_cow").assertDoesNotExist()
        compose.onNodeWithTag("portrait_farm_chicken").assertExists()
        compose.onNodeWithText("1 of 12 available").assertExists()
        compose.onNodeWithTag("collection_ownership_ALL").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_farm_cow").assertExists()
        compose.onNodeWithTag("portrait_farm_chicken").assertExists()
    }

    @Test fun availableGalleryCombinesFamiliesWithoutChangingChapterAlbum() {
        compose.setContent {
            SudokuTogetherTheme { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) }
        }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_ownership_AVAILABLE").performScrollTo().performClick()
        compose.onNodeWithTag("collection_available_gallery").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("collection_filtered_count").assertTextEquals("Showing 1 of 77 items")
        for (album in listOf("BASIC","WOODLAND","OCEAN","GARDEN","FARM","SPACE","DAILY")) compose.onNodeWithTag("collection_album_$album").assertDoesNotExist()
        for (starter in listOf("woodland_owl", "woodland_fox", "ocean_octopus",
            "garden_honeybee", "farm_cow", "space_astronaut")) {
            compose.onNodeWithTag("portrait_$starter").assertDoesNotExist()
        }
        compose.onNodeWithTag("cosmetic_emblem_tile").assertIsSelected()
        compose.onNodeWithTag("portrait_farm_chicken").assertDoesNotExist()
        compose.onNodeWithTag("collection_ownership_ALL").performScrollTo().performClick()
        compose.onNodeWithTag("collection_available_gallery").assertDoesNotExist()
        for (album in listOf("BASIC","WOODLAND","OCEAN","GARDEN","FARM","SPACE","DAILY")) compose.onNodeWithTag("collection_album_$album").assertExists()
        compose.onNodeWithTag("portrait_farm_chicken").assertDoesNotExist()
    }

    @Test fun newFarmFamilyCanBeBrowsedWithLockedCowAndChicken() {
        compose.setContent {
            SudokuTogetherTheme {
                SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {})
            }
        }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_FARM").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_farm_cow").assertExists()
        compose.onNodeWithTag("portrait_farm_chicken").assertExists()
        compose.onNodeWithTag("portrait_ocean_sea_turtle").assertDoesNotExist()
    }

    @Test fun spaceAlbumShowsEarnedAndLockedPortraitsAndEquipsAstronaut() {
        val state = mutableStateOf(GameUiState(page = Page.PROFILE, profile = LocalPlayerData(records = List(3) { GameRecord("space-$it", COOP, "SOLVED", "p-$it", 1000, 1, 1000) })))
        val actions = polishActions(cosmetic = { group, id ->
            assertEquals("portrait", group)
            state.value = state.value.copy(appearance = Appearance(portrait = id))
        })
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, actions, {}) } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_SPACE").performScrollTo().performClick()
        compose.onNodeWithText("2 of 10 available").assertExists()
        compose.onNodeWithTag("portrait_space_moon").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("portrait_space_astronaut").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").performClick()
        compose.onNodeWithTag("portrait_space_astronaut").assertIsSelected()
        compose.onNodeWithTag("portrait_space_galaxy").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("portrait_farm_cow").assertDoesNotExist()
    }

    @Test fun numbersLetsPlayersBrowseFontsSeparatelyFromColors() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) } }

        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithText("Numbers").performClick()
        compose.onNodeWithText("Number colors").assertIsSelected()
        compose.onNodeWithTag("cosmetic_ink_forest").assertIsSelected()
        compose.onNodeWithTag("cosmetic_font_clear").assertDoesNotExist()
        compose.onNodeWithText("Number fonts").performClick().assertIsSelected()
        compose.onNodeWithTag("cosmetic_font_clear").assertIsSelected()
        compose.onNodeWithTag("cosmetic_ink_forest").assertDoesNotExist()
    }

    @Test fun currentStylePreviewFollowsTheCollectionTab() {
        // The installed phone review has Owl equipped; bare GameUiState defaults to Gridkeeper.
        val state = mutableStateOf(GameUiState(page = Page.PROFILE,
            appearance = Appearance(portrait = "woodland_owl")))
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, polishActions(), {}) } }
        compose.onNodeWithTag("nav_collection").performClick()

        compose.onNodeWithText("Owl · Woodland").assertIsDisplayed()
        compose.onNodeWithText("Preview your style").assertIsDisplayed()

        compose.onNodeWithText("Boards").performClick()
        compose.onNodeWithText("Classic · Board").assertIsDisplayed()
        compose.onNodeWithText("Preview your current board").assertIsDisplayed()
        compose.onNodeWithText("Owl · Woodland").assertDoesNotExist()
        compose.onNodeWithTag("collection_current_style_preview").performClick()
        compose.onNodeWithText("Your style").assertIsDisplayed()
        compose.onNodeWithText("Close").performClick()

        compose.onNodeWithText("Numbers").performClick()
        compose.onNodeWithText("Forest · Clear").assertIsDisplayed()
        compose.onNodeWithText("Preview your current numbers").assertIsDisplayed()

        compose.runOnIdle { state.value = state.value.copy(uniformNumbers = true) }
        compose.onNodeWithText("Classic number display is on").assertIsDisplayed()
        compose.onNodeWithText("Forest · Clear").assertIsDisplayed()
    }

    @Test fun albumsAreReachableOnNarrowScreenWithoutHorizontalSwipe() {
        compose.setContent { SudokuTogetherTheme {
            Box(Modifier.width(320.dp).fillMaxHeight()) { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) }
        } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_GARDEN").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_garden_honeybee").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("collection_album_back").performScrollTo().performClick()
        compose.onNodeWithTag("collection_album_FARM").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_farm_cow").performScrollTo().assertIsDisplayed()
    }

    @Test fun albumsRemainReachableAtLargeText() {
        compose.setContent { SudokuTogetherTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                Box(Modifier.width(320.dp).fillMaxHeight()) { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) }
            }
        } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_FARM").performScrollTo().performClick()
        compose.onNodeWithTag("portrait_farm_cow").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("collection_album_back").performScrollTo().performClick()
        compose.onNodeWithTag("collection_album_BASIC").assertExists()
    }

    @Test fun gardenFilterShowsExistingProgressAndEquipsTheHoneybee() {
        val records = List(3) { GameRecord("coop-$it", COOP, "SOLVED", "p", 1000, 1, 1000) }
        val data = LocalPlayerData(records = records)
        val state = mutableStateOf(GameUiState(page = Page.PROFILE, profile = data))
        val actions = polishActions(cosmetic = { group, id ->
            assertEquals("portrait", group)
            state.value = state.value.copy(appearance = state.value.appearance.copy(portrait = id))
        })
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, actions, {}) } }

        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_GARDEN").performScrollTo().performClick()
        compose.onNodeWithText("1 of 9 available").assertIsDisplayed()
        compose.onNodeWithTag("portrait_ocean_octopus").assertDoesNotExist()
        compose.onNodeWithTag("portrait_garden_ladybug").performScrollTo().performClick()
        compose.onAllNodesWithText("Complete 4 puzzles").onLast().assertIsDisplayed()
        compose.onAllNodesWithText("3 of 4 completed").onLast().assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()

        compose.onNodeWithTag("portrait_garden_honeybee").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").performClick()
        compose.onNodeWithTag("portrait_garden_honeybee").assertIsSelected().assertIsDisplayed()
        compose.onNodeWithText("Honeybee · Garden").assertIsDisplayed()
    }

    @Test fun playerIconGalleryUsesThreeColumnsOnlyWhenThereIsRoom() {
        val width = mutableStateOf(390.dp)
        compose.setContent {
            SudokuTogetherTheme {
                Box(Modifier.width(width.value).fillMaxHeight()) {
                    SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {})
                }
            }
        }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_BASIC").performScrollTo().performClick()
        val starter = compose.onNodeWithTag("cosmetic_emblem_tile")
        val leaf = compose.onNodeWithTag("cosmetic_emblem_leaf")
        val duo = compose.onNodeWithTag("cosmetic_emblem_duo")
        val flash = compose.onNodeWithTag("cosmetic_emblem_flash")
        // Starter now stays at the beginning of the Basic chapter, rather than
        // being pulled into an unrelated available-items row.
        starter.performScrollTo()
        assertEquals(starter.getUnclippedBoundsInRoot().top, leaf.getUnclippedBoundsInRoot().top)
        assertEquals(leaf.getUnclippedBoundsInRoot().top, duo.getUnclippedBoundsInRoot().top)
        assertTrue(flash.getUnclippedBoundsInRoot().top > duo.getUnclippedBoundsInRoot().top)

        compose.runOnIdle { width.value = 320.dp }
        starter.performScrollTo()
        assertEquals(starter.getUnclippedBoundsInRoot().top, leaf.getUnclippedBoundsInRoot().top)
        assertTrue("The third icon wraps on a narrow screen",
            duo.getUnclippedBoundsInRoot().top > leaf.getUnclippedBoundsInRoot().top)
        assertEquals(duo.getUnclippedBoundsInRoot().top, flash.getUnclippedBoundsInRoot().top)
    }

    @Test fun nextUnlockUsesRealProgressAndOpensExistingLockedPreview() {
        compose.setContent { SudokuTogetherTheme { SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {}) } }
        compose.onNodeWithTag("nav_collection").performClick()
        val next = compose.onNodeWithTag("collection_next_unlock").performScrollTo().assertIsDisplayed()
        // Organizing the album never hides an item or changes its durable unlock.
        compose.onNodeWithTag("collection_album_BASIC").assertExists()
        compose.onNodeWithTag("collection_album_WOODLAND").assertExists()
        compose.onNodeWithTag("collection_album_OCEAN").assertExists()
        compose.onNodeWithTag("collection_album_GARDEN").assertExists()
        compose.onNodeWithTag("portrait_ocean_octopus").assertDoesNotExist()
        compose.onNodeWithText("NEXT TO UNLOCK").assertIsDisplayed()
        compose.onNodeWithText("0 of 1 completed").assertIsDisplayed()
        next.performClick()
        // Goal appears in the backdrop spotlight and in the preview dialog.
        // Only assert the active, topmost dialog's matching label.
        compose.onAllNodesWithText("Solve 1 solo puzzle").onLast().assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()
    }
    @Test fun gardenMixedThemeShowsPlantsAndObjectsBesideInsects() {
        compose.setContent {
            SudokuTogetherTheme {
                SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {})
            }
        }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_GARDEN").performScrollTo().performClick()
        compose.onNodeWithText("0 of 9 available").assertIsDisplayed()
        compose.onNodeWithTag("portrait_garden_honeybee").assertExists()
        compose.onNodeWithTag("portrait_garden_sunflower").assertExists()
        compose.onNodeWithTag("portrait_garden_strawberry").assertExists()
        compose.onNodeWithTag("portrait_garden_watering_can").assertExists()
        compose.onNodeWithTag("portrait_garden_potted_tulip").assertExists()
        compose.onNodeWithTag("portrait_ocean_octopus").assertDoesNotExist()

        compose.onNodeWithTag("portrait_garden_sunflower").performScrollTo().performClick()
        compose.onNodeWithText("Complete 11 puzzles").assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()

        compose.onNodeWithTag("portrait_garden_watering_can").performScrollTo().performClick()
        compose.onNodeWithText("Complete 62 puzzles or complete 5 different Daily puzzles").assertIsDisplayed()
        compose.onNodeWithText("Challenge progress: 0 of 5").assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()
    }

    @Test fun farmMixedThemeShowsAnimalCropAndObjectUnlocksTogether() {
        compose.setContent {
            SudokuTogetherTheme {
                SudokuApp(GameUiState(page = Page.PROFILE), polishActions(), {})
            }
        }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithTag("collection_album_FARM").performScrollTo().performClick()
        compose.onNodeWithText("0 of 12 available").assertIsDisplayed()
        compose.onNodeWithTag("portrait_farm_cow").assertExists()
        compose.onNodeWithTag("portrait_farm_chicken").assertExists()
        compose.onNodeWithTag("portrait_farm_sheep").assertExists()
        compose.onNodeWithTag("portrait_farm_pig").assertExists()
        compose.onNodeWithTag("portrait_farm_pumpkin").assertExists()
        compose.onNodeWithTag("portrait_farm_hay_bale").assertExists()
        compose.onNodeWithTag("portrait_garden_sunflower").assertDoesNotExist()

        compose.onNodeWithTag("portrait_farm_sheep").performScrollTo().performClick()
        compose.onAllNodesWithText("Complete 20 puzzles or solve 3 Medium solo puzzles").onLast().assertIsDisplayed()
        compose.onNodeWithText("Challenge progress: 0 of 3").assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()

        compose.onNodeWithTag("portrait_farm_pumpkin").performScrollTo().performClick()
        compose.onNodeWithText("Complete 58 puzzles or complete 4 different Daily puzzles").assertIsDisplayed()
        compose.onNodeWithText("Challenge progress: 0 of 4").assertIsDisplayed()
        compose.onNodeWithText("Use icon").assertDoesNotExist()
        compose.onNodeWithText("Close").performClick()
    }

    @Test fun giftsAppearOnlyForOwnedItemsAndNeverChangeOrdinaryTotals() {
        val state = mutableStateOf(GameUiState(page = Page.PROFILE))
        val actions = polishActions(cosmetic = { group, id ->
            assertTrue(id in com.playereden.sudokutogether.core.GiftCosmetics.ids)
            val look = state.value.appearance
            state.value = state.value.copy(appearance = when (group) {
                "portrait" -> look.copy(portrait = id)
                "emblem" -> look.copy(emblem = id, portrait = "")
                else -> error("Unexpected gift group: $group")
            })
        })
        compose.setContent { SudokuTogetherTheme { SudokuApp(state.value, actions, {}) } }
        compose.onNodeWithTag("nav_collection").performClick()
        compose.onNodeWithText("1 of 77 available").assertExists()
        compose.onNodeWithTag("collection_album_GIFTS").assertDoesNotExist()

        // Seed ownership only: this is a Collection UI test, not a redemption transaction.
        compose.runOnIdle {
            state.value = state.value.copy(profile = state.value.profile.copy(
                ownedCosmeticIds = listOf("gift_pigeon_friend")))
        }
        compose.onNodeWithText("1 of 77 available").assertExists()
        compose.onNodeWithTag("collection_album_GIFTS").performScrollTo().performClick()
        compose.onNodeWithText("1 collected").assertExists()
        compose.onNodeWithTag("gift_pack_little_coo").assertExists()
        compose.onNodeWithText("A Little Coo").assertExists()
        compose.onNodeWithTag("portrait_gift_pigeon_friend").assertExists()
        compose.onNodeWithTag("cosmetic_emblem_gift_pigeon_emblem").assertDoesNotExist()
        compose.onNodeWithTag("cosmetic_emblem_gift_soft_feather").assertDoesNotExist()
        compose.onNodeWithTag("cosmetic_emblem_gift_cozy_heart").assertDoesNotExist()

        compose.runOnIdle {
            state.value = state.value.copy(profile = state.value.profile.copy(
                ownedCosmeticIds = com.playereden.sudokutogether.core.GiftCosmetics.pigeonPack))
        }
        compose.onNodeWithText("4 collected").assertExists()
        compose.onNodeWithText("A Little Coo").assertExists()
        compose.onNodeWithTag("portrait_gift_pigeon_friend").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").performClick()
        compose.onNodeWithTag("portrait_gift_pigeon_friend").assertIsSelected()
        compose.onNodeWithTag("cosmetic_emblem_gift_pigeon_emblem").assertExists()
        compose.onNodeWithTag("cosmetic_emblem_gift_soft_feather").assertExists()
        compose.onNodeWithTag("cosmetic_emblem_gift_cozy_heart").performScrollTo().performClick()
        compose.onNodeWithText("Use icon").performClick()
        compose.onNodeWithTag("cosmetic_emblem_gift_cozy_heart").assertIsSelected()

        // Simulate a restore that replaces the profile with no gift ownership.
        compose.runOnIdle {
            state.value = state.value.copy(profile = LocalPlayerData(), appearance = Appearance())
        }
        compose.onNodeWithTag("collection_album_GIFTS").assertDoesNotExist()
        compose.onNodeWithText("1 of 77 available").assertExists()
        compose.onNodeWithTag("portrait_gift_pigeon_friend").assertDoesNotExist()
    }
    @Test fun giftEmblemsUseTheirRegisteredDisplayNames() {
        assertEquals("Feathered Friend", emblemName("gift_pigeon_emblem"))
        assertEquals("Soft Feather", emblemName("gift_soft_feather"))
        assertEquals("With Love", emblemName("gift_cozy_heart"))
        assertEquals("Gridkeeper", emblemName("unknown-emblem"))
    }
}
