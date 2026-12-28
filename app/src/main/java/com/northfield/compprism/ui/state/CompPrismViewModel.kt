package com.northfield.compprism.ui.state

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.compprism.CompPrismApplication
import com.northfield.compprism.data.billing.BillingRepository
import com.northfield.compprism.data.local.OfferRepository
import com.northfield.compprism.data.local.PreferencesRepository
import com.northfield.compprism.data.local.ThemeModePreference
import com.northfield.compprism.data.remote.CloudSyncRepository
import com.northfield.compprism.data.remote.OfferExtractorService
import com.northfield.compprism.domain.engine.CompensationEngine
import com.northfield.compprism.domain.engine.ExportFormatter
import com.northfield.compprism.domain.model.CounterOfferDelta
import com.northfield.compprism.domain.model.ExtractedOfferDraft
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.SensitivityScenario
import com.northfield.compprism.domain.model.VestingCurve
import com.northfield.compprism.export.ComparisonExportManager
import com.northfield.compprism.widget.CompPrismWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class CompPrismViewModel @JvmOverloads constructor(
    application: Application,
    private val offerRepository: OfferRepository =
        (application as CompPrismApplication).container.offerRepository,
    private val preferencesRepository: PreferencesRepository =
        (application as CompPrismApplication).container.preferencesRepository,
    private val billingRepository: BillingRepository =
        (application as CompPrismApplication).container.billingRepository,
    private val extractorService: OfferExtractorService =
        (application as CompPrismApplication).container.offerExtractorService,
    private val cloudSyncRepository: CloudSyncRepository =
        (application as CompPrismApplication).container.cloudSyncRepository,
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CompPrismUiState())
    val uiState: StateFlow<CompPrismUiState> = _uiState.asStateFlow()

    private val scenarioFlow = MutableStateFlow(SensitivityScenario())

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                billingRepository.setTestProOverride(prefs.testProPreview)
            }
        }
        viewModelScope.launch {
            combine(
                offerRepository.observeOffers(),
                preferencesRepository.preferencesFlow,
                billingRepository.state,
                cloudSyncRepository.state,
                scenarioFlow,
            ) { offers, prefs, billing, sync, scenario ->
                val effectiveBilling = billing.copy(testProOverride = prefs.testProPreview)
                val isPro = effectiveBilling.isPro
                val activeOffers = offers.filter { it.isActiveInComparison }
                val comparedOffers = if (isPro) activeOffers else activeOffers.take(2)
                val summary = CompensationEngine.compareOffers(comparedOffers, scenario)
                Triple(offers, prefs, effectiveBilling) to Triple(sync, scenario, summary)
            }.collect { (firstTriple, secondTriple) ->
                val (offers, prefs, billing) = firstTriple
                val (sync, scenario, summary) = secondTriple
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        allOffers = offers,
                        comparisonSummary = summary,
                        scenario = scenario,
                        preferences = prefs,
                        billing = billing,
                        cloudSync = sync,
                    )
                }
            }
        }
    }

    fun openCreateOffer() {
        val currentCount = _uiState.value.allOffers.size
        if (currentCount >= 2 && !_uiState.value.isPro) {
            _uiState.update { it.copy(activeSheet = ActiveSheet.PAYWALL) }
            return
        }
        val prefs = _uiState.value.preferences
        val blank = JobOffer(
            id = UUID.randomUUID().toString(),
            companyName = "",
            roleTitle = "",
            cityName = "Seattle, WA",
            colaIndex = prefs.defaultColaIndex,
            effectiveTaxRatePct = prefs.defaultTaxRatePct,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        _uiState.update {
            it.copy(
                editingOffer = blank,
                activeSheet = ActiveSheet.OFFER_EDITOR,
            )
        }
    }

    fun openEditOffer(offer: JobOffer) {
        _uiState.update {
            it.copy(
                editingOffer = offer,
                activeSheet = ActiveSheet.OFFER_EDITOR,
            )
        }
    }

    fun saveOffer(offer: JobOffer) {
        viewModelScope.launch {
            val sanitized = offer.copy(
                id = offer.id.ifBlank { UUID.randomUUID().toString() },
                companyName = offer.companyName.trim().ifBlank { "New Offer" },
                roleTitle = offer.roleTitle.trim().ifBlank { "Engineer" },
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            offerRepository.upsertOffer(sanitized)
            _uiState.update {
                it.copy(
                    activeSheet = ActiveSheet.NONE,
                    editingOffer = null,
                    snackbarMessage = "Saved ${sanitized.companyName}",
                )
            }
            refreshWidget()
        }
    }

    fun deleteOffer(offerId: String) {
        viewModelScope.launch {
            offerRepository.deleteOffer(offerId)
            _uiState.update {
                it.copy(
                    activeSheet = ActiveSheet.NONE,
                    editingOffer = null,
                    drawerOfferId = null,
                )
            }
            refreshWidget()
        }
    }

    fun toggleOfferInComparison(offer: JobOffer) {
        viewModelScope.launch {
            val updated = offer.copy(
                isActiveInComparison = !offer.isActiveInComparison,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            offerRepository.upsertOffer(updated)
        }
    }

    fun loadSampleComparison() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val offerA = JobOffer(
                id = "sample-stripe-sf",
                companyName = "Apex Payments",
                roleTitle = "Staff Mobile Engineer",
                cityName = "San Francisco, CA",
                colaIndex = 145.0,
                baseSalary = 215_000.0,
                annualBaseGrowthPct = 3.0,
                targetBonusPct = 15.0,
                stretchBonusPct = 22.5,
                signOnTotal = 35_000.0,
                signOnClawbackMonths = 12,
                relocationBonus = 10_000.0,
                match401kPct = 4.0,
                rsuTotalGrant = 360_000.0,
                vestingCurve = VestingCurve.STANDARD_EQUAL,
                hasOneYearCliff = true,
                effectiveTaxRatePct = 35.5,
                isActiveInComparison = true,
                updatedAtEpochMs = now,
            )
            val offerB = JobOffer(
                id = "sample-cloud-atx",
                companyName = "EdgeScale Cloud",
                roleTitle = "Principal Android Lead",
                cityName = "Austin, TX",
                colaIndex = 102.0,
                baseSalary = 195_000.0,
                annualBaseGrowthPct = 3.5,
                targetBonusPct = 15.0,
                stretchBonusPct = 25.0,
                signOnTotal = 25_000.0,
                signOnClawbackMonths = 24,
                relocationBonus = 5_000.0,
                match401kPct = 5.0,
                rsuTotalGrant = 280_000.0,
                vestingCurve = VestingCurve.FRONT_LOADED,
                hasOneYearCliff = true,
                effectiveTaxRatePct = 24.5,
                isActiveInComparison = true,
                updatedAtEpochMs = now - 1000L,
            )
            offerRepository.upsertOffers(listOf(offerA, offerB))
            refreshWidget()
        }
    }

    fun openVestingDrawer(offerId: String) {
        _uiState.update {
            it.copy(
                drawerOfferId = offerId,
                activeSheet = ActiveSheet.VESTING_DRAWER,
            )
        }
    }

    fun updateStockMultiplier(multiplier: Double) {
        scenarioFlow.update { it.copy(stockMultiplier = multiplier.coerceIn(0.5, 3.0)) }
    }

    fun updateColaOverride(colaIndex: Double?) {
        scenarioFlow.update { it.copy(overrideColaIndex = colaIndex?.coerceIn(70.0, 200.0)) }
    }

    fun updateTaxOverride(taxRatePct: Double?) {
        scenarioFlow.update { it.copy(overrideTaxRatePct = taxRatePct?.coerceIn(10.0, 55.0)) }
    }

    fun toggleStretchBonus() {
        scenarioFlow.update { it.copy(includeStretchBonus = !it.includeStretchBonus) }
    }

    fun toggleColaColumnMode() {
        _uiState.update { it.copy(showColaNormalizedColumns = !it.showColaNormalizedColumns) }
    }

    fun resetScenario() {
        scenarioFlow.value = SensitivityScenario()
    }

    fun openExtractor(initialText: String? = null) {
        _uiState.update {
            it.copy(
                activeSheet = ActiveSheet.OFFER_EXTRACTOR,
                extractedDraft = null,
            )
        }
        if (!initialText.isNullOrBlank()) {
            extractOfferFromText(initialText)
        }
    }

    fun extractOfferFromText(rawText: String) {
        if (rawText.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExtracting = true) }
            val draft = extractorService.extractFromText(
                rawText = rawText,
                useLiveAi = _uiState.value.isPro,
            )
            _uiState.update {
                it.copy(
                    isExtracting = false,
                    extractedDraft = draft,
                )
            }
        }
    }

    fun extractOfferFromUri(uri: Uri, mimeType: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExtracting = true) }
            val maxAttachmentBytes = 8 * 1024 * 1024
            val bytes = withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                    val data = stream.readBytes()
                    if (data.size <= maxAttachmentBytes) data else ByteArray(0)
                } ?: ByteArray(0)
            }
            val name = uri.lastPathSegment ?: "offer_document"
            val draft = extractorService.extractFromAttachment(
                bytes = bytes,
                mimeType = mimeType,
                fileName = name,
                useLiveAi = _uiState.value.isPro,
            )
            _uiState.update {
                it.copy(
                    isExtracting = false,
                    extractedDraft = draft,
                )
            }
        }
    }

    fun applyExtractedDraft(draft: ExtractedOfferDraft) {
        if (_uiState.value.allOffers.size >= 2 && !_uiState.value.isPro) {
            _uiState.update { it.copy(activeSheet = ActiveSheet.PAYWALL) }
            return
        }
        val offer = JobOffer(
            id = UUID.randomUUID().toString(),
            companyName = draft.companyName,
            roleTitle = draft.roleTitle,
            cityName = draft.cityName,
            colaIndex = draft.colaIndex,
            baseSalary = draft.baseSalary,
            targetBonusPct = draft.targetBonusPct,
            signOnTotal = draft.signOnTotal,
            relocationBonus = draft.relocationBonus,
            rsuTotalGrant = draft.rsuTotalGrant,
            vestingCurve = draft.vestingCurve,
            hasOneYearCliff = draft.hasOneYearCliff,
            effectiveTaxRatePct = draft.effectiveTaxRatePct,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        saveOffer(offer)
    }

    fun openCounterOffer() {
        if (!_uiState.value.isPro) {
            _uiState.update { it.copy(activeSheet = ActiveSheet.PAYWALL) }
            return
        }
        val defaultId = _uiState.value.comparisonSummary.projections.firstOrNull()?.offer?.id
        _uiState.update {
            it.copy(
                counterOfferTargetId = defaultId,
                activeSheet = ActiveSheet.COUNTER_OFFER,
            )
        }
    }

    fun updateCounterOfferDelta(delta: CounterOfferDelta) {
        _uiState.update { it.copy(counterOfferDelta = delta) }
    }

    fun selectCounterOfferTarget(offerId: String) {
        _uiState.update { it.copy(counterOfferTargetId = offerId) }
    }

    fun applyCounterOfferAsNewOffer() {
        val target = _uiState.value.allOffers.firstOrNull {
            it.id == _uiState.value.counterOfferTargetId
        } ?: return
        val upgraded = CompensationEngine.applyCounterOffer(target, _uiState.value.counterOfferDelta)
            .copy(
                id = UUID.randomUUID().toString(),
                companyName = "${target.companyName} (Counter)",
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        saveOffer(upgraded)
    }

    fun openExportSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.EXPORT_SHARE) }
    }

    fun openPaywall() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.PAYWALL) }
    }

    fun openSettingsSync() {
        cloudSyncRepository.refreshSession()
        _uiState.update { it.copy(activeSheet = ActiveSheet.SETTINGS_SYNC) }
    }

    fun closeSheet() {
        _uiState.update {
            it.copy(
                activeSheet = ActiveSheet.NONE,
                editingOffer = null,
                drawerOfferId = null,
            )
        }
    }

    fun exportCsvAndShare(activity: Activity) {
        viewModelScope.launch {
            val csv = ExportFormatter.toCsv(_uiState.value.comparisonSummary.projections)
            val uri = ComparisonExportManager.exportTextFile(activity, "compprism_offers.csv", csv)
            ComparisonExportManager.launchShareIntent(activity, uri, "text/csv", "Share CSV")
        }
    }

    fun exportMarkdownAndShare(activity: Activity) {
        viewModelScope.launch {
            val md = ExportFormatter.toMarkdown(_uiState.value.comparisonSummary.projections)
            val uri = ComparisonExportManager.exportTextFile(activity, "compprism_offers.md", md)
            ComparisonExportManager.launchShareIntent(activity, uri, "text/markdown", "Share Markdown")
        }
    }

    fun exportPngAndShare(activity: Activity) {
        viewModelScope.launch {
            val uri = ComparisonExportManager.exportComparisonPng(
                activity,
                _uiState.value.comparisonSummary,
            )
            ComparisonExportManager.launchShareIntent(activity, uri, "image/png", "Share Scorecard PNG")
        }
    }

    fun exportPdfAndShare(activity: Activity) {
        if (!_uiState.value.isPro) {
            _uiState.update { it.copy(activeSheet = ActiveSheet.PAYWALL) }
            return
        }
        viewModelScope.launch {
            val uri = ComparisonExportManager.exportExecutivePdf(
                activity,
                _uiState.value.comparisonSummary,
            )
            ComparisonExportManager.launchShareIntent(activity, uri, "application/pdf", "Share Executive PDF")
        }
    }

    fun importJsonBackup(rawJson: String) {
        viewModelScope.launch {
            ExportFormatter.parseJsonBackup(rawJson)
                .onSuccess { imported ->
                    offerRepository.upsertOffers(imported)
                    _uiState.update {
                        it.copy(snackbarMessage = "Imported ${imported.size} offer(s)")
                    }
                    refreshWidget()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.localizedMessage ?: "Invalid backup JSON")
                    }
                }
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingRepository.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun refreshPurchases() {
        billingRepository.refreshPurchases()
    }

    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseDynamicColor(enabled) }
    }

    fun setTestProPreview(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setTestProPreview(enabled) }
    }

    fun setDefaults(taxPct: Double, colaIndex: Double) {
        viewModelScope.launch { preferencesRepository.setDefaults(taxPct, colaIndex) }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
        }
    }

    fun signOut() {
        cloudSyncRepository.signOut()
    }

    fun syncToCloud() {
        if (!_uiState.value.isPro) {
            _uiState.update { it.copy(activeSheet = ActiveSheet.PAYWALL) }
            return
        }
        viewModelScope.launch {
            cloudSyncRepository.syncOffersToCloud(_uiState.value.allOffers)
                .onSuccess { ts ->
                    preferencesRepository.recordCloudSync(ts)
                }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
        billingRepository.clearStatusMessage()
    }

    private fun refreshWidget() {
        viewModelScope.launch {
            runCatching { CompPrismWidget().updateAll(getApplication()) }
        }
    }
}
