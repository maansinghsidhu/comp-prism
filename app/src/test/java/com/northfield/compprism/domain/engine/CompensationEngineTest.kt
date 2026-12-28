package com.northfield.compprism.domain.engine

import com.northfield.compprism.domain.model.CounterOfferDelta
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.SensitivityScenario
import com.northfield.compprism.domain.model.VestingCurve
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompensationEngineTest {

    private val baselineOffer = JobOffer(
        id = "offer-a",
        companyName = "Apex",
        roleTitle = "Staff Engineer",
        cityName = "Austin, TX",
        colaIndex = 100.0,
        baseSalary = 200_000.0,
        annualBaseGrowthPct = 0.0,
        targetBonusPct = 10.0,
        stretchBonusPct = 20.0,
        signOnTotal = 20_000.0,
        signOnClawbackMonths = 12,
        relocationBonus = 5_000.0,
        match401kPct = 5.0,
        rsuTotalGrant = 400_000.0,
        vestingCurve = VestingCurve.STANDARD_EQUAL,
        hasOneYearCliff = true,
        effectiveTaxRatePct = 25.0,
    )

    @Test
    fun `year 1 cliff concentrates all Y1 RSU in Q4 month 12`() {
        val projection = CompensationEngine.project(baselineOffer)
        val y1 = projection.yearlyBreakdowns.first()
        assertEquals(100_000.0, y1.rsuVestedAmount, 0.01)
        assertEquals(4, y1.quarterEvents.size)
        assertEquals(0.0, y1.quarterEvents[0].grossValue, 0.01)
        assertEquals(0.0, y1.quarterEvents[1].grossValue, 0.01)
        assertEquals(0.0, y1.quarterEvents[2].grossValue, 0.01)
        assertEquals(100_000.0, y1.quarterEvents[3].grossValue, 0.01)
        assertTrue(y1.quarterEvents[3].isCliffEvent)
        assertEquals(12, y1.quarterEvents[3].monthNumber)
    }

    @Test
    fun `no cliff distributes Y1 RSU evenly across four quarters`() {
        val noCliff = baselineOffer.copy(hasOneYearCliff = false)
        val projection = CompensationEngine.project(noCliff)
        val y1 = projection.yearlyBreakdowns.first()
        y1.quarterEvents.forEach { q ->
            assertEquals(25_000.0, q.grossValue, 0.01)
            assertFalse(q.isCliffEvent)
        }
    }

    @Test
    fun `back loaded vesting curve applies 5-15-40-40 schedule`() {
        val backLoaded = baselineOffer.copy(
            vestingCurve = VestingCurve.BACK_LOADED,
            rsuTotalGrant = 200_000.0,
        )
        val projection = CompensationEngine.project(backLoaded)
        assertEquals(10_000.0, projection.yearlyBreakdowns[0].rsuVestedAmount, 0.01)
        assertEquals(30_000.0, projection.yearlyBreakdowns[1].rsuVestedAmount, 0.01)
        assertEquals(80_000.0, projection.yearlyBreakdowns[2].rsuVestedAmount, 0.01)
        assertEquals(80_000.0, projection.yearlyBreakdowns[3].rsuVestedAmount, 0.01)
    }

    @Test
    fun `tax drag excludes 401k match and COLA scales net take home`() {
        val highColaOffer = baselineOffer.copy(
            colaIndex = 125.0,
            signOnTotal = 0.0,
            relocationBonus = 0.0,
            rsuTotalGrant = 0.0,
            targetBonusPct = 0.0,
            match401kPct = 5.0,
            effectiveTaxRatePct = 25.0,
        )
        val projection = CompensationEngine.project(highColaOffer)
        val y1 = projection.yearlyBreakdowns.first()
        // Base 200k taxed 25% -> 150k net + 10k 401k match = 160k net
        assertEquals(210_000.0, y1.grossTotalComp, 0.01)
        assertEquals(50_000.0, y1.estimatedTaxDrag, 0.01)
        assertEquals(160_000.0, y1.netTakeHome, 0.01)
        // COLA 125 -> 160k * (100/125) = 128k
        assertEquals(128_000.0, y1.colaNormalizedPurchasingPower, 0.01)
    }

    @Test
    fun `stock sensitivity multiplier scales RSU vesting linearly`() {
        val doubled = CompensationEngine.project(
            baselineOffer,
            SensitivityScenario(stockMultiplier = 2.0, includeStretchBonus = true),
        )
        assertEquals(200_000.0, doubled.yearlyBreakdowns[0].rsuVestedAmount, 0.01)
        assertEquals(40_000.0, doubled.yearlyBreakdowns[0].bonusAmount, 0.01)
    }

    @Test
    fun `compareOffers ranks by 4Y COLA purchasing power and computes delta`() {
        val sfOffer = baselineOffer.copy(id = "sf", cityName = "SF", colaIndex = 150.0)
        val austinOffer = baselineOffer.copy(id = "atx", cityName = "Austin", colaIndex = 100.0)
        val summary = CompensationEngine.compareOffers(listOf(sfOffer, austinOffer))
        assertEquals("atx", summary.winnerOfferId)
        assertTrue(summary.fourYearColaAdvantageVsSecond > 0.0)
    }

    @Test
    fun `applyCounterOffer boosts base, RSU, and sign-on`() {
        val upgraded = CompensationEngine.applyCounterOffer(
            baselineOffer,
            CounterOfferDelta(baseDeltaPct = 10.0, rsuDeltaPct = 25.0, signOnDeltaAmount = 15_000.0),
        )
        assertEquals(220_000.0, upgraded.baseSalary, 0.01)
        assertEquals(500_000.0, upgraded.rsuTotalGrant, 0.01)
        assertEquals(35_000.0, upgraded.signOnTotal, 0.01)
    }
}
