package com.northfield.compprism.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.ui.state.CompPrismUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompPrismWorkbenchScreen(
    state: CompPrismUiState,
    onOpenCreateOffer: () -> Unit,
    onOpenEditOffer: (JobOffer) -> Unit,
    onToggleOfferComparison: (JobOffer) -> Unit,
    onLoadSamples: () -> Unit,
    onOpenExtractor: () -> Unit,
    onOpenVestingDrawer: (String) -> Unit,
    onStockMultiplierChange: (Double) -> Unit,
    onColaOverrideChange: (Double?) -> Unit,
    onTaxOverrideChange: (Double?) -> Unit,
    onResetScenario: () -> Unit,
    onToggleColaMode: () -> Unit,
    onToggleStretchBonus: () -> Unit,
    onOpenCounterOffer: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearSnackbar: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = state.snackbarMessage ?: state.billing.statusMessage ?: state.cloudSync.statusMessage
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onClearSnackbar()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .testTag("workbench_root"),
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TerminalTopBar(
                    isPro = state.isPro,
                    hasOffers = state.allOffers.isNotEmpty(),
                    onOpenCounterOffer = onOpenCounterOffer,
                    onOpenExport = onOpenExport,
                    onOpenPaywall = onOpenPaywall,
                    onOpenSettings = onOpenSettings,
                )
            },
            floatingActionButton = {
                if (state.allOffers.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = onOpenCreateOffer,
                        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_offer)) },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("fab_add_offer"),
                    )
                }
            },
        ) { innerPadding ->
            if (state.allOffers.isEmpty()) {
                EmptyTerminalState(
                    onOpenCreateOffer = onOpenCreateOffer,
                    onLoadSamples = onLoadSamples,
                    onOpenExtractor = onOpenExtractor,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .testTag("workbench_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.allOffers.forEachIndexed { index, offer ->
                                FilterChip(
                                    selected = offer.isActiveInComparison,
                                    onClick = { onToggleOfferComparison(offer) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("offer_chip_$index"),
                                    label = {
                                        Text(
                                            text = offer.companyName,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                )
                            }
                            AssistChip(
                                onClick = onOpenExtractor,
                                leadingIcon = {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                                },
                                label = { Text(stringResource(R.string.action_paste_offer_letter)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_open_extractor"),
                            )
                        }
                    }

                    item {
                        ExecutiveSummaryBanner(
                            summary = state.comparisonSummary,
                            onOpenVestingDrawer = onOpenVestingDrawer,
                        )
                    }

                    item {
                        MatrixGridWorkbenchCard(
                            summary = state.comparisonSummary,
                            showColaNormalized = state.showColaNormalizedColumns,
                            includeStretchBonus = state.scenario.includeStretchBonus,
                            isPro = state.isPro,
                            onToggleColaMode = onToggleColaMode,
                            onToggleStretchBonus = onToggleStretchBonus,
                            onEditOffer = onOpenEditOffer,
                            onInspectVesting = onOpenVestingDrawer,
                            onOpenPaywall = onOpenPaywall,
                        )
                    }

                    item {
                        RsuSensitivityCanvasCard(
                            projections = state.comparisonSummary.projections,
                            scenario = state.scenario,
                            onStockMultiplierChange = onStockMultiplierChange,
                            onColaOverrideChange = onColaOverrideChange,
                            onTaxOverrideChange = onTaxOverrideChange,
                            onResetScenario = onResetScenario,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalTopBar(
    isPro: Boolean,
    hasOffers: Boolean,
    onOpenCounterOffer: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasOffers) {
                    IconButton(
                        onClick = onOpenCounterOffer,
                        modifier = Modifier.testTag("top_bar_counter_offer"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                            contentDescription = stringResource(R.string.cd_counter_offer),
                        )
                    }
                    IconButton(
                        onClick = onOpenExport,
                        modifier = Modifier.testTag("top_bar_export"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileUpload,
                            contentDescription = stringResource(R.string.cd_export),
                        )
                    }
                }
                AssistChip(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("top_bar_pro_badge"),
                    label = {
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.badge_pro_active)
                            } else {
                                stringResource(R.string.badge_upgrade_pro)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("top_bar_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTerminalState(
    onOpenCreateOffer: () -> Unit,
    onLoadSamples: () -> Unit,
    onOpenExtractor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.empty_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.empty_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onOpenCreateOffer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_create_offer"),
                ) {
                    Text(stringResource(R.string.action_create_first_offer))
                }
                OutlinedButton(
                    onClick = onLoadSamples,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_load_samples"),
                ) {
                    Text(stringResource(R.string.action_load_sample_offers))
                }
                OutlinedButton(
                    onClick = onOpenExtractor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_extractor"),
                ) {
                    Text(stringResource(R.string.action_paste_offer_letter))
                }
            }
        }
    }
}
