package com.northfield.compprism.ui.state

import com.northfield.compprism.data.billing.BillingState
import com.northfield.compprism.data.local.UserPreferences
import com.northfield.compprism.data.remote.CloudSyncState
import com.northfield.compprism.domain.model.ComparisonMatrixSummary
import com.northfield.compprism.domain.model.CounterOfferDelta
import com.northfield.compprism.domain.model.ExtractedOfferDraft
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.SensitivityScenario

enum class ActiveSheet {
    NONE,
    OFFER_EDITOR,
    VESTING_DRAWER,
    OFFER_EXTRACTOR,
    COUNTER_OFFER,
    EXPORT_SHARE,
    PAYWALL,
    SETTINGS_SYNC,
}

data class CompPrismUiState(
    val isLoading: Boolean = true,
    val allOffers: List<JobOffer> = emptyList(),
    val comparisonSummary: ComparisonMatrixSummary = ComparisonMatrixSummary(
        projections = emptyList(),
        winnerOfferId = null,
        fourYearColaAdvantageVsSecond = 0.0,
    ),
    val scenario: SensitivityScenario = SensitivityScenario(),
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val editingOffer: JobOffer? = null,
    val drawerOfferId: String? = null,
    val extractedDraft: ExtractedOfferDraft? = null,
    val isExtracting: Boolean = false,
    val counterOfferTargetId: String? = null,
    val counterOfferDelta: CounterOfferDelta = CounterOfferDelta(),
    val preferences: UserPreferences = UserPreferences(),
    val billing: BillingState = BillingState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val snackbarMessage: String? = null,
    val showColaNormalizedColumns: Boolean = true,
) {
    val isPro: Boolean
        get() = billing.isPro

    val visibleComparisonOffers: List<JobOffer>
        get() = if (isPro) {
            allOffers.filter { it.isActiveInComparison }
        } else {
            allOffers.filter { it.isActiveInComparison }.take(2)
        }
}
