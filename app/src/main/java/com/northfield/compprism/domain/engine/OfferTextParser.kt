package com.northfield.compprism.domain.engine

import com.northfield.compprism.domain.model.ColaPresets
import com.northfield.compprism.domain.model.ExtractedOfferDraft
import com.northfield.compprism.domain.model.VestingCurve

object OfferTextParser {

    private const val AMOUNT_PATTERN = """\$\s*([0-9][0-9,]*(?:\.[0-9]+)?)\s*([kK])?"""
    private val baseRegex = Regex(
        """(?i)(?:base(?:\s+salary)?|annual\s+salary|salary)\s*[:=\-]?\s*$AMOUNT_PATTERN""",
    )
    private val bonusRegex = Regex(
        """(?i)(?:target\s+)?bonus\s*[:=\-]?\s*([0-9]{1,3}(?:\.[0-9]+)?)\s*%""",
    )
    private val bonusPctBeforeRegex = Regex(
        """(?i)([0-9]{1,3}(?:\.[0-9]+)?)\s*%\s*(?:target\s+)?bonus""",
    )
    private val signOnRegex = Regex(
        """(?i)(?:sign[\s-]*on|signing\s+bonus)\s*[:=\-]?\s*$AMOUNT_PATTERN""",
    )
    private val reloRegex = Regex(
        """(?i)(?:relocation|relo)\s*(?:stipend|bonus)?\s*[:=\-]?\s*$AMOUNT_PATTERN""",
    )
    private val rsuRegex = Regex(
        """(?i)(?:rsu|equity|stock\s+grant|grant)\s*(?:value)?\s*[:=\-]?\s*$AMOUNT_PATTERN""",
    )
    private val rsuAmountBeforeRegex = Regex(
        """(?i)$AMOUNT_PATTERN\s*(?:in\s+)?(?:rsu|rsus|equity|stock)""",
    )
    private val companyAtRegex = Regex(
        """(?i)(?:offer\s+from|company\s*:|at)\s+([A-Z][A-Za-z0-9&.\- ]{1,30}?)(?=\s+(?:in|for|,|\n|$))""",
    )
    private val roleRegex = Regex(
        """(?i)(?:role|title|position)\s*[:=\-]\s*([A-Za-z0-9 /,&\-]{3,48})""",
    )

    fun parse(
        rawText: String,
        sourceLabel: String = "Offline Parser",
    ): ExtractedOfferDraft {
        val text = rawText.trim()
        val matchedCity = matchCity(text)
        return ExtractedOfferDraft(
            companyName = extractGroup(companyAtRegex, text) ?: "Extracted Offer",
            roleTitle = extractGroup(roleRegex, text) ?: "Senior Engineer",
            cityName = matchedCity.cityName,
            colaIndex = matchedCity.colaIndex,
            baseSalary = extractDollarAmount(baseRegex.find(text)) ?: 180_000.0,
            targetBonusPct = extractBonusPct(text),
            signOnTotal = extractDollarAmount(signOnRegex.find(text)) ?: 0.0,
            relocationBonus = extractDollarAmount(reloRegex.find(text)) ?: 0.0,
            rsuTotalGrant = extractDollarAmount(
                rsuRegex.find(text) ?: rsuAmountBeforeRegex.find(text),
            ) ?: 200_000.0,
            vestingCurve = extractCurve(text),
            hasOneYearCliff = !text.contains("no cliff", ignoreCase = true),
            effectiveTaxRatePct = matchedCity.suggestedTaxPct,
            sourceLabel = sourceLabel,
            usedLiveAi = false,
        )
    }

    private fun extractGroup(regex: Regex, text: String): String? =
        regex.find(text)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }

    private fun extractBonusPct(text: String): Double {
        val match = bonusRegex.find(text) ?: bonusPctBeforeRegex.find(text)
        return match?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 15.0
    }

    private fun extractCurve(text: String): VestingCurve = when {
        text.contains("5/15/40/40", ignoreCase = true) ||
            text.contains("back-loaded", ignoreCase = true) -> VestingCurve.BACK_LOADED
        text.contains("40/30/20/10", ignoreCase = true) ||
            text.contains("front-loaded", ignoreCase = true) -> VestingCurve.FRONT_LOADED
        text.contains("33/33/22/12", ignoreCase = true) -> VestingCurve.STEPPED_33
        else -> VestingCurve.STANDARD_EQUAL
    }

    private fun matchCity(text: String) = ColaPresets.cities.firstOrNull { preset ->
        val shortName = preset.cityName.substringBefore(",")
        text.contains(shortName, ignoreCase = true)
    } ?: ColaPresets.cities.first()

    private fun extractDollarAmount(match: MatchResult?): Double? {
        if (match == null) return null
        val numeric = match.groupValues.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            ?: return null
        val isK = match.groupValues.getOrNull(2)?.equals("k", ignoreCase = true) == true
        return if (isK) numeric * 1_000.0 else numeric
    }
}
