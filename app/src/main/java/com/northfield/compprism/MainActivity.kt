package com.northfield.compprism

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.compprism.ui.components.CompPrismWorkbenchScreen
import com.northfield.compprism.ui.components.CounterOfferSheet
import com.northfield.compprism.ui.components.ExportSheet
import com.northfield.compprism.ui.components.OfferEditorSheet
import com.northfield.compprism.ui.components.OfferExtractorSheet
import com.northfield.compprism.ui.components.PaywallSheet
import com.northfield.compprism.ui.components.SettingsSyncSheet
import com.northfield.compprism.ui.components.VestingDrawerSheet
import com.northfield.compprism.ui.state.ActiveSheet
import com.northfield.compprism.ui.state.CompPrismUiState
import com.northfield.compprism.ui.state.CompPrismViewModel
import com.northfield.compprism.ui.theme.CompPrismTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CompPrismViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CompPrismTheme(
                themeMode = state.preferences.themeMode,
                useDynamicColor = state.preferences.useDynamicColor,
            ) {
                CompPrismAppRoot(
                    state = state,
                    activity = this,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPurchases()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!sharedText.isNullOrBlank()) {
                    viewModel.openExtractor(sharedText)
                    return
                }
                val streamUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (streamUri != null) {
                    viewModel.openExtractor()
                    viewModel.extractOfferFromUri(
                        uri = streamUri,
                        mimeType = intent.type ?: "application/pdf",
                    )
                }
            }
            "com.northfield.compprism.ACTION_NEW_OFFER" -> viewModel.openCreateOffer()
            "com.northfield.compprism.ACTION_EXTRACT_OFFER" -> viewModel.openExtractor()
        }
    }
}

@Composable
private fun CompPrismAppRoot(
    state: CompPrismUiState,
    activity: ComponentActivity,
    viewModel: CompPrismViewModel,
) {
    CompPrismWorkbenchScreen(
        state = state,
        onOpenCreateOffer = viewModel::openCreateOffer,
        onOpenEditOffer = viewModel::openEditOffer,
        onToggleOfferComparison = viewModel::toggleOfferInComparison,
        onLoadSamples = viewModel::loadSampleComparison,
        onOpenExtractor = { viewModel.openExtractor() },
        onOpenVestingDrawer = viewModel::openVestingDrawer,
        onStockMultiplierChange = viewModel::updateStockMultiplier,
        onColaOverrideChange = viewModel::updateColaOverride,
        onTaxOverrideChange = viewModel::updateTaxOverride,
        onResetScenario = viewModel::resetScenario,
        onToggleColaMode = viewModel::toggleColaColumnMode,
        onToggleStretchBonus = viewModel::toggleStretchBonus,
        onOpenCounterOffer = viewModel::openCounterOffer,
        onOpenExport = viewModel::openExportSheet,
        onOpenPaywall = viewModel::openPaywall,
        onOpenSettings = viewModel::openSettingsSync,
        onClearSnackbar = viewModel::clearSnackbar,
    )

    when (state.activeSheet) {
        ActiveSheet.NONE -> Unit
        ActiveSheet.OFFER_EDITOR -> {
            val editing = state.editingOffer
            if (editing != null) {
                val exists = state.allOffers.any { it.id == editing.id }
                OfferEditorSheet(
                    initialOffer = editing,
                    isExistingOffer = exists,
                    onSave = viewModel::saveOffer,
                    onDelete = viewModel::deleteOffer,
                    onDismiss = viewModel::closeSheet,
                )
            }
        }
        ActiveSheet.VESTING_DRAWER -> {
            val projection = state.comparisonSummary.projections
                .firstOrNull { it.offer.id == state.drawerOfferId }
                ?: state.comparisonSummary.projections.firstOrNull()
            if (projection != null) {
                VestingDrawerSheet(
                    projection = projection,
                    onDismiss = viewModel::closeSheet,
                )
            }
        }
        ActiveSheet.OFFER_EXTRACTOR -> {
            OfferExtractorSheet(
                isPro = state.isPro,
                isExtracting = state.isExtracting,
                extractedDraft = state.extractedDraft,
                onExtractText = viewModel::extractOfferFromText,
                onExtractDocument = viewModel::extractOfferFromUri,
                onApplyDraft = viewModel::applyExtractedDraft,
                onDismiss = viewModel::closeSheet,
            )
        }
        ActiveSheet.COUNTER_OFFER -> {
            CounterOfferSheet(
                offers = state.allOffers,
                selectedOfferId = state.counterOfferTargetId,
                delta = state.counterOfferDelta,
                onSelectTarget = viewModel::selectCounterOfferTarget,
                onDeltaChange = viewModel::updateCounterOfferDelta,
                onApplyAsNewOffer = viewModel::applyCounterOfferAsNewOffer,
                onDismiss = viewModel::closeSheet,
            )
        }
        ActiveSheet.EXPORT_SHARE -> {
            ExportSheet(
                isPro = state.isPro,
                onExportPng = { viewModel.exportPngAndShare(activity) },
                onExportCsv = { viewModel.exportCsvAndShare(activity) },
                onExportMarkdown = { viewModel.exportMarkdownAndShare(activity) },
                onExportPdf = { viewModel.exportPdfAndShare(activity) },
                onDismiss = viewModel::closeSheet,
            )
        }
        ActiveSheet.PAYWALL -> {
            PaywallSheet(
                billing = state.billing,
                onPurchasePlan = { pid -> viewModel.launchPurchase(activity, pid) },
                onRestorePurchases = viewModel::restorePurchases,
                onDismiss = viewModel::closeSheet,
            )
        }
        ActiveSheet.SETTINGS_SYNC -> {
            SettingsSyncSheet(
                preferences = state.preferences,
                cloudSync = state.cloudSync,
                onThemeModeChange = viewModel::setThemeMode,
                onDynamicColorChange = viewModel::setUseDynamicColor,
                onTestProPreviewChange = viewModel::setTestProPreview,
                onSignInWithGoogle = { viewModel.signInWithGoogle(activity) },
                onSignOut = viewModel::signOut,
                onSyncNow = viewModel::syncToCloud,
                onDismiss = viewModel::closeSheet,
            )
        }
    }
}
