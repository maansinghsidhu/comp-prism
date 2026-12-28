package com.northfield.compprism.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.model.OfferProjection
import com.northfield.compprism.ui.theme.TabularNumeralStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VestingDrawerSheet(
    projection: OfferProjection,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("vesting_drawer_root")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val offer = projection.offer
            Text(
                text = stringResource(R.string.drawer_title_format, offer.companyName),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    R.string.drawer_subtitle_format,
                    offer.cityName,
                    offer.colaIndex.toInt(),
                    offer.vestingCurve.codeLabel,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DrawerBadgePill(
                    text = if (offer.hasOneYearCliff) {
                        stringResource(R.string.drawer_cliff_badge)
                    } else {
                        stringResource(R.string.drawer_quarterly_badge)
                    },
                )
                if (offer.signOnTotal > 0.0 && offer.signOnClawbackMonths > 0) {
                    DrawerBadgePill(
                        text = stringResource(
                            R.string.drawer_clawback_format,
                            offer.signOnClawbackMonths,
                        ),
                    )
                }
            }

            projection.yearlyBreakdowns.forEach { yr ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vesting_year_card_${yr.yearNumber}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.drawer_year_header, yr.yearNumber),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            val colaLabel = stringResource(R.string.drawer_cola_label)
                            val colaValue = CompFormatters.currency(yr.colaNormalizedPurchasingPower)
                            Text(
                                text = "$colaLabel: $colaValue",
                                style = TabularNumeralStyle.copy(
                                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                                    color = MaterialTheme.colorScheme.secondary,
                                ),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            YearMetricPill(
                                label = stringResource(R.string.drawer_gross_label),
                                value = CompFormatters.currency(yr.grossTotalComp),
                            )
                            YearMetricPill(
                                label = stringResource(R.string.drawer_tax_label),
                                value = "-${CompFormatters.currency(yr.estimatedTaxDrag)}",
                            )
                            YearMetricPill(
                                label = stringResource(R.string.drawer_net_label),
                                value = CompFormatters.currency(yr.netTakeHome),
                            )
                        }

                        HorizontalDivider()

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            yr.quarterEvents.forEach { q ->
                                val qText = stringResource(
                                    R.string.drawer_quarter_format,
                                    q.quarterNumber,
                                    q.monthNumber,
                                    CompFormatters.compactCurrency(q.grossValue),
                                )
                                Text(
                                    text = qText,
                                    style = TabularNumeralStyle.copy(
                                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                                        color = if (q.isCliffEvent) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerBadgePill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun YearMetricPill(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = TabularNumeralStyle.copy(
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                color = MaterialTheme.colorScheme.onSurface,
            ),
        )
    }
}
