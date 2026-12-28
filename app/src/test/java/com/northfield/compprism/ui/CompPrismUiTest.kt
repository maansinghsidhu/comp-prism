package com.northfield.compprism.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.compprism.data.local.CompPrismDatabase
import com.northfield.compprism.data.local.JobOfferEntity
import com.northfield.compprism.domain.engine.CompensationEngine
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.VestingCurve
import com.northfield.compprism.ui.components.CompPrismWorkbenchScreen
import com.northfield.compprism.ui.state.CompPrismUiState
import com.northfield.compprism.ui.theme.CompPrismTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h915dp-xxhdpi")
class CompPrismUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyStateDisplaysPrimaryActionsAndTriggersCreateOffer() {
        var createClicked = false
        composeRule.setContent {
            CompPrismTheme {
                CompPrismWorkbenchScreen(
                    state = CompPrismUiState(isLoading = false, allOffers = emptyList()),
                    onOpenCreateOffer = { createClicked = true },
                    onOpenEditOffer = {},
                    onToggleOfferComparison = {},
                    onLoadSamples = {},
                    onOpenExtractor = {},
                    onOpenVestingDrawer = {},
                    onStockMultiplierChange = {},
                    onColaOverrideChange = {},
                    onTaxOverrideChange = {},
                    onResetScenario = {},
                    onToggleColaMode = {},
                    onToggleStretchBonus = {},
                    onOpenCounterOffer = {},
                    onOpenExport = {},
                    onOpenPaywall = {},
                    onOpenSettings = {},
                    onClearSnackbar = {},
                )
            }
        }

        composeRule.onNodeWithTag("workbench_root").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_create_offer").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("btn_load_samples").assertIsDisplayed()
        assertTrue(createClicked)
    }

    @Test
    fun populatedWorkbenchRendersSideBySideMatrixAndSensitivityCanvas() {
        val offerA = JobOffer(
            id = "a",
            companyName = "Apex Payments",
            roleTitle = "Staff Android",
            cityName = "San Francisco, CA",
            colaIndex = 145.0,
            baseSalary = 215_000.0,
            rsuTotalGrant = 360_000.0,
        )
        val offerB = JobOffer(
            id = "b",
            companyName = "EdgeScale",
            roleTitle = "Principal Mobile",
            cityName = "Austin, TX",
            colaIndex = 102.0,
            baseSalary = 195_000.0,
            rsuTotalGrant = 280_000.0,
            vestingCurve = VestingCurve.FRONT_LOADED,
        )
        val summary = CompensationEngine.compareOffers(listOf(offerA, offerB))
        var inspectedId: String? = null

        composeRule.setContent {
            CompPrismTheme {
                CompPrismWorkbenchScreen(
                    state = CompPrismUiState(
                        isLoading = false,
                        allOffers = listOf(offerA, offerB),
                        comparisonSummary = summary,
                    ),
                    onOpenCreateOffer = {},
                    onOpenEditOffer = {},
                    onToggleOfferComparison = {},
                    onLoadSamples = {},
                    onOpenExtractor = {},
                    onOpenVestingDrawer = { inspectedId = it },
                    onStockMultiplierChange = {},
                    onColaOverrideChange = {},
                    onTaxOverrideChange = {},
                    onResetScenario = {},
                    onToggleColaMode = {},
                    onToggleStretchBonus = {},
                    onOpenCounterOffer = {},
                    onOpenExport = {},
                    onOpenPaywall = {},
                    onOpenSettings = {},
                    onClearSnackbar = {},
                )
            }
        }

        composeRule.onNodeWithTag("matrix_grid_card").assertIsDisplayed()
        composeRule.onNodeWithTag("workbench_list").performTouchInput { swipeUp() }
        composeRule.onNodeWithTag("btn_inspect_vesting_0")
            .assertIsDisplayed()
            .performClick()
        assertEquals("a", inspectedId)
    }

    @Test
    fun roomDatabaseUpsertAndReadWorksInMemory() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CompPrismDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val offer = JobOffer(id = "room-1", companyName = "RoomTest", roleTitle = "Eng")
            db.jobOfferDao().upsert(JobOfferEntity.fromDomain(offer))
            val stored = db.jobOfferDao().getAllOnce()
            assertEquals(1, stored.size)
            assertEquals("RoomTest", stored.first().companyName)
        } finally {
            db.close()
        }
    }
}
