package com.northfield.compprism.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class VestingCurve(val weights: List<Double>, val codeLabel: String) {
    STANDARD_EQUAL(listOf(0.25, 0.25, 0.25, 0.25), "25/25/25/25"),
    FRONT_LOADED(listOf(0.40, 0.30, 0.20, 0.10), "40/30/20/10"),
    BACK_LOADED(listOf(0.05, 0.15, 0.40, 0.40), "5/15/40/40"),
    STEPPED_33(listOf(0.33, 0.33, 0.22, 0.12), "33/33/22/12"),
}

@Serializable
enum class TaxFilingPreset(val defaultEffectivePct: Double) {
    SINGLE_HIGH_TAX(34.0),
    SINGLE_NO_STATE(25.0),
    MARRIED_JOINT(26.0),
    CUSTOM(30.0),
}

data class ColaCityPreset(
    val id: String,
    val cityName: String,
    val colaIndex: Double,
    val suggestedTaxPct: Double,
)

object ColaPresets {
    val cities: List<ColaCityPreset> = listOf(
        ColaCityPreset("us_avg", "Remote (US Avg)", 100.0, 28.0),
        ColaCityPreset("austin", "Austin, TX", 102.0, 24.5),
        ColaCityPreset("seattle", "Seattle, WA", 118.0, 25.0),
        ColaCityPreset("denver", "Denver, CO", 108.0, 29.0),
        ColaCityPreset("chicago", "Chicago, IL", 109.0, 30.0),
        ColaCityPreset("boston", "Boston, MA", 128.0, 31.5),
        ColaCityPreset("san_francisco", "San Francisco, CA", 145.0, 35.5),
        ColaCityPreset("new_york", "New York, NY", 148.0, 36.0),
        ColaCityPreset("london", "London, UK", 132.0, 37.0),
    )

    fun findByCityName(name: String): ColaCityPreset? {
        val normalized = name.trim().lowercase()
        return cities.firstOrNull { preset ->
            preset.cityName.lowercase().contains(normalized) ||
                normalized.contains(preset.cityName.substringBefore(",").lowercase())
        }
    }
}

@Serializable
data class JobOffer(
    val id: String,
    val companyName: String,
    val roleTitle: String,
    val cityName: String = "Seattle, WA",
    val colaIndex: Double = 118.0,
    val baseSalary: Double = 185_000.0,
    val annualBaseGrowthPct: Double = 3.0,
    val targetBonusPct: Double = 15.0,
    val stretchBonusPct: Double = 22.5,
    val signOnTotal: Double = 25_000.0,
    val signOnClawbackMonths: Int = 12,
    val relocationBonus: Double = 0.0,
    val match401kPct: Double = 4.0,
    val rsuTotalGrant: Double = 240_000.0,
    val vestingCurve: VestingCurve = VestingCurve.STANDARD_EQUAL,
    val hasOneYearCliff: Boolean = true,
    val effectiveTaxRatePct: Double = 28.0,
    val isActiveInComparison: Boolean = true,
    val updatedAtEpochMs: Long = 0L,
)

data class SensitivityScenario(
    val stockMultiplier: Double = 1.0,
    val includeStretchBonus: Boolean = false,
    val overrideColaIndex: Double? = null,
    val overrideTaxRatePct: Double? = null,
)

data class VestingQuarterEvent(
    val yearNumber: Int,
    val quarterNumber: Int,
    val monthNumber: Int,
    val vestPctOfGrant: Double,
    val grossValue: Double,
    val isCliffEvent: Boolean,
)

data class YearlyCompBreakdown(
    val yearNumber: Int,
    val baseSalary: Double,
    val bonusAmount: Double,
    val rsuVestedAmount: Double,
    val signOnAndRelocation: Double,
    val match401k: Double,
    val grossTotalComp: Double,
    val estimatedTaxDrag: Double,
    val netTakeHome: Double,
    val colaNormalizedPurchasingPower: Double,
    val quarterEvents: List<VestingQuarterEvent>,
)

data class OfferProjection(
    val offer: JobOffer,
    val yearlyBreakdowns: List<YearlyCompBreakdown>,
    val fourYearGrossTotal: Double,
    val fourYearNetTotal: Double,
    val fourYearColaNormalizedTotal: Double,
    val averageAnnualGross: Double,
    val averageAnnualNet: Double,
    val averageAnnualColaNormalized: Double,
    val yearOneCliffAmount: Double,
    val effectiveTaxPaidFourYear: Double,
)

data class ComparisonMatrixSummary(
    val projections: List<OfferProjection>,
    val winnerOfferId: String?,
    val fourYearColaAdvantageVsSecond: Double,
)

data class CounterOfferDelta(
    val baseDeltaPct: Double = 10.0,
    val rsuDeltaPct: Double = 25.0,
    val signOnDeltaAmount: Double = 20_000.0,
)

data class ExtractedOfferDraft(
    val companyName: String,
    val roleTitle: String,
    val cityName: String,
    val colaIndex: Double,
    val baseSalary: Double,
    val targetBonusPct: Double,
    val signOnTotal: Double,
    val relocationBonus: Double,
    val rsuTotalGrant: Double,
    val vestingCurve: VestingCurve,
    val hasOneYearCliff: Boolean,
    val effectiveTaxRatePct: Double,
    val sourceLabel: String,
    val usedLiveAi: Boolean,
)
