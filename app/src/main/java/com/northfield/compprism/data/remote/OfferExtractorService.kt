package com.northfield.compprism.data.remote

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.compprism.domain.engine.OfferTextParser
import com.northfield.compprism.domain.model.ColaPresets
import com.northfield.compprism.domain.model.ExtractedOfferDraft
import com.northfield.compprism.domain.model.VestingCurve
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class AiOfferPayload(
    val companyName: String = "Extracted Offer",
    val roleTitle: String = "Senior Engineer",
    val cityName: String = "Remote (US Avg)",
    val baseSalary: Double = 180_000.0,
    val targetBonusPct: Double = 15.0,
    val signOnTotal: Double = 0.0,
    val relocationBonus: Double = 0.0,
    val rsuTotalGrant: Double = 200_000.0,
    val vestingPattern: String = "STANDARD_EQUAL",
    val hasOneYearCliff: Boolean = true,
)

class OfferExtractorService(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun extractFromText(
        rawText: String,
        useLiveAi: Boolean,
    ): ExtractedOfferDraft = withContext(Dispatchers.IO) {
        val offlineDraft = OfferTextParser.parse(rawText, sourceLabel = "Offline Offer Parser")
        if (!useLiveAi || !FirebaseAvailability.isInitialized(context)) {
            return@withContext offlineDraft
        }
        return@withContext runCatching {
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val prompt = buildExtractionPrompt(rawText)
            val response = model.generateContent(prompt)
            val responseText = response.text.orEmpty()
            parseAiJson(responseText, sourceLabel = "Gemini 2.5 Flash") ?: offlineDraft
        }.getOrElse { offlineDraft }
    }

    suspend fun extractFromAttachment(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
        useLiveAi: Boolean,
    ): ExtractedOfferDraft = withContext(Dispatchers.IO) {
        val safeFallback = OfferTextParser.parse(
            rawText = fileName.replace('_', ' ').replace('-', ' '),
            sourceLabel = "Offline Attachment Preview ($fileName)",
        )
        if (!useLiveAi || !FirebaseAvailability.isInitialized(context) || bytes.isEmpty()) {
            return@withContext safeFallback
        }
        return@withContext runCatching {
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val prompt = content {
                inlineData(bytes, mimeType)
                text(buildExtractionPrompt("Analyze the attached offer document ($fileName)."))
            }
            val response = model.generateContent(prompt)
            parseAiJson(response.text.orEmpty(), sourceLabel = "Gemini 2.5 Flash ($fileName)")
                ?: safeFallback
        }.getOrElse { safeFallback }
    }

    private fun parseAiJson(raw: String, sourceLabel: String): ExtractedOfferDraft? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        val jsonSlice = raw.substring(start, end + 1)
        val payload = runCatching { json.decodeFromString<AiOfferPayload>(jsonSlice) }.getOrNull()
            ?: return null
        val preset = ColaPresets.findByCityName(payload.cityName) ?: ColaPresets.cities.first()
        val curve = runCatching { VestingCurve.valueOf(payload.vestingPattern) }
            .getOrDefault(VestingCurve.STANDARD_EQUAL)
        return ExtractedOfferDraft(
            companyName = payload.companyName.ifBlank { "Extracted Offer" },
            roleTitle = payload.roleTitle.ifBlank { "Senior Engineer" },
            cityName = preset.cityName,
            colaIndex = preset.colaIndex,
            baseSalary = payload.baseSalary.coerceAtLeast(0.0),
            targetBonusPct = payload.targetBonusPct.coerceIn(0.0, 200.0),
            signOnTotal = payload.signOnTotal.coerceAtLeast(0.0),
            relocationBonus = payload.relocationBonus.coerceAtLeast(0.0),
            rsuTotalGrant = payload.rsuTotalGrant.coerceAtLeast(0.0),
            vestingCurve = curve,
            hasOneYearCliff = payload.hasOneYearCliff,
            effectiveTaxRatePct = preset.suggestedTaxPct,
            sourceLabel = sourceLabel,
            usedLiveAi = true,
        )
    }

    private fun buildExtractionPrompt(sourceContent: String): String = """
        Extract compensation offer terms into strict JSON only (no markdown fences) with keys:
        companyName (string), roleTitle (string), cityName (string), baseSalary (number, annual USD),
        targetBonusPct (number, 0-100), signOnTotal (number), relocationBonus (number),
        rsuTotalGrant (number, 4-year total USD), vestingPattern (one of STANDARD_EQUAL, FRONT_LOADED,
        BACK_LOADED, STEPPED_33), hasOneYearCliff (boolean).
        Offer content:
        $sourceContent
    """.trimIndent()
}
