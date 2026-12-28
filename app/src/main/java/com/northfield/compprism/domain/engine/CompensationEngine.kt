package com.northfield.compprism.domain.engine

import com.northfield.compprism.domain.model.ComparisonMatrixSummary
import com.northfield.compprism.domain.model.CounterOfferDelta
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.OfferProjection
import com.northfield.compprism.domain.model.SensitivityScenario
import com.northfield.compprism.domain.model.VestingQuarterEvent
import com.northfield.compprism.domain.model.YearlyCompBreakdown
import kotlin.math.pow
import kotlin.math.roundToLong

object CompensationEngine {

    private const val YEARS_HORIZON = 4
    private const val QUARTERS_PER_YEAR = 4
    private const val MONTHS_PER_QUARTER = 3
    private const val BASE_COLA_INDEX = 100.0
    private const val MIN_COLA_INDEX = 50.0
    private const val MAX_COLA_INDEX = 250.0
    private const val MAX_TAX_PCT = 65.0

    fun project(
        offer: JobOffer,
        scenario: SensitivityScenario = SensitivityScenario(),
    ): OfferProjection {
        val multiplier = scenario.stockMultiplier.coerceIn(0.1, 5.0)
        val effectiveTaxPct = (scenario.overrideTaxRatePct ?: offer.effectiveTaxRatePct)
            .coerceIn(0.0, MAX_TAX_PCT)
        val effectiveCola = (scenario.overrideColaIndex ?: offer.colaIndex)
            .coerceIn(MIN_COLA_INDEX, MAX_COLA_INDEX)
        val growthFactor = 1.0 + (offer.annualBaseGrowthPct.coerceIn(0.0, 25.0) / 100.0)
        val bonusPct = if (scenario.includeStretchBonus) {
            offer.stretchBonusPct.coerceAtLeast(offer.targetBonusPct)
        } else {
            offer.targetBonusPct
        }.coerceIn(0.0, 200.0)

        val weights = offer.vestingCurve.weights
        val adjustedRsuTotal = offer.rsuTotalGrant.coerceAtLeast(0.0) * multiplier

        val yearlyBreakdowns = (0 until YEARS_HORIZON).map { yearIdx ->
            val yearNum = yearIdx + 1
            val yearBase = roundDollars(offer.baseSalary.coerceAtLeast(0.0) * growthFactor.pow(yearIdx))
            val yearBonus = roundDollars(yearBase * (bonusPct / 100.0))
            val yearWeight = weights.getOrElse(yearIdx) { 0.25 }
            val yearRsu = roundDollars(adjustedRsuTotal * yearWeight)
            val signOnAndRelo = if (yearNum == 1) {
                roundDollars(offer.signOnTotal.coerceAtLeast(0.0) + offer.relocationBonus.coerceAtLeast(0.0))
            } else {
                0.0
            }
            val match401k = roundDollars(yearBase * (offer.match401kPct.coerceIn(0.0, 25.0) / 100.0))

            val taxableGross = yearBase + yearBonus + yearRsu + signOnAndRelo
            val grossTotal = roundDollars(taxableGross + match401k)
            val taxDrag = roundDollars(taxableGross * (effectiveTaxPct / 100.0))
            val netTakeHome = roundDollars((taxableGross - taxDrag) + match401k)
            val colaNormalized = roundDollars(netTakeHome * (BASE_COLA_INDEX / effectiveCola))

            val quarterEvents = buildQuarterEvents(
                yearNumber = yearNum,
                yearWeight = yearWeight,
                yearRsuAmount = yearRsu,
                hasOneYearCliff = offer.hasOneYearCliff,
            )

            YearlyCompBreakdown(
                yearNumber = yearNum,
                baseSalary = yearBase,
                bonusAmount = yearBonus,
                rsuVestedAmount = yearRsu,
                signOnAndRelocation = signOnAndRelo,
                match401k = match401k,
                grossTotalComp = grossTotal,
                estimatedTaxDrag = taxDrag,
                netTakeHome = netTakeHome,
                colaNormalizedPurchasingPower = colaNormalized,
                quarterEvents = quarterEvents,
            )
        }

        val fourYearGross = roundDollars(yearlyBreakdowns.sumOf { it.grossTotalComp })
        val fourYearNet = roundDollars(yearlyBreakdowns.sumOf { it.netTakeHome })
        val fourYearCola = roundDollars(yearlyBreakdowns.sumOf { it.colaNormalizedPurchasingPower })
        val fourYearTax = roundDollars(yearlyBreakdowns.sumOf { it.estimatedTaxDrag })
        val y1Cliff = yearlyBreakdowns.firstOrNull()?.rsuVestedAmount ?: 0.0

        return OfferProjection(
            offer = offer,
            yearlyBreakdowns = yearlyBreakdowns,
            fourYearGrossTotal = fourYearGross,
            fourYearNetTotal = fourYearNet,
            fourYearColaNormalizedTotal = fourYearCola,
            averageAnnualGross = roundDollars(fourYearGross / YEARS_HORIZON),
            averageAnnualNet = roundDollars(fourYearNet / YEARS_HORIZON),
            averageAnnualColaNormalized = roundDollars(fourYearCola / YEARS_HORIZON),
            yearOneCliffAmount = y1Cliff,
            effectiveTaxPaidFourYear = fourYearTax,
        )
    }

    fun compareOffers(
        offers: List<JobOffer>,
        scenario: SensitivityScenario = SensitivityScenario(),
    ): ComparisonMatrixSummary {
        val projections = offers.map { project(it, scenario) }
        val sortedByCola = projections.sortedByDescending { it.fourYearColaNormalizedTotal }
        val winner = sortedByCola.firstOrNull()
        val runnerUp = sortedByCola.getOrNull(1)
        val advantage = if (winner != null && runnerUp != null) {
            roundDollars(winner.fourYearColaNormalizedTotal - runnerUp.fourYearColaNormalizedTotal)
        } else {
            0.0
        }
        return ComparisonMatrixSummary(
            projections = projections,
            winnerOfferId = winner?.offer?.id,
            fourYearColaAdvantageVsSecond = advantage,
        )
    }

    fun applyCounterOffer(offer: JobOffer, delta: CounterOfferDelta): JobOffer {
        val newBase = roundDollars(offer.baseSalary * (1.0 + delta.baseDeltaPct / 100.0))
        val newRsu = roundDollars(offer.rsuTotalGrant * (1.0 + delta.rsuDeltaPct / 100.0))
        val newSignOn = roundDollars((offer.signOnTotal + delta.signOnDeltaAmount).coerceAtLeast(0.0))
        return offer.copy(
            baseSalary = newBase,
            rsuTotalGrant = newRsu,
            signOnTotal = newSignOn,
        )
    }

    private fun buildQuarterEvents(
        yearNumber: Int,
        yearWeight: Double,
        yearRsuAmount: Double,
        hasOneYearCliff: Boolean,
    ): List<VestingQuarterEvent> {
        return (1..QUARTERS_PER_YEAR).map { q ->
            val month = ((yearNumber - 1) * 12) + (q * MONTHS_PER_QUARTER)
            val isCliffYear = yearNumber == 1 && hasOneYearCliff
            val (pct, amount, isCliff) = when {
                isCliffYear && q < QUARTERS_PER_YEAR -> Triple(0.0, 0.0, false)
                isCliffYear && q == QUARTERS_PER_YEAR -> Triple(yearWeight * 100.0, yearRsuAmount, true)
                else -> Triple(
                    (yearWeight * 100.0) / QUARTERS_PER_YEAR,
                    roundDollars(yearRsuAmount / QUARTERS_PER_YEAR),
                    false,
                )
            }
            VestingQuarterEvent(
                yearNumber = yearNumber,
                quarterNumber = q,
                monthNumber = month,
                vestPctOfGrant = pct,
                grossValue = amount,
                isCliffEvent = isCliff,
            )
        }
    }

    private fun roundDollars(value: Double): Double {
        if (!value.isFinite()) return 0.0
        return value.roundToLong().toDouble()
    }
}
