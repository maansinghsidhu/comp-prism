package com.northfield.compprism.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.model.ComparisonMatrixSummary
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.OfferProjection
import com.northfield.compprism.ui.theme.TabularNumeralStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatrixGridWorkbenchCard(
    summary: ComparisonMatrixSummary,
    showColaNormalized: Boolean,
    includeStretchBonus: Boolean,
    isPro: Boolean,
    onToggleColaMode: () -> Unit,
    onToggleStretchBonus: () -> Unit,
    onEditOffer: (JobOffer) -> Unit,
    onInspectVesting: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val projections = summary.projections
    if (projections.isEmpty()) return

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("matrix_grid_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.matrix_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = showColaNormalized,
                    onClick = onToggleColaMode,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_cola_mode"),
                    label = {
                        Text(
                            text = if (showColaNormalized) {
                                stringResource(R.string.matrix_mode_cola)
                            } else {
                                stringResource(R.string.matrix_mode_nominal)
                            },
                        )
                    },
                )
                FilterChip(
                    selected = includeStretchBonus,
                    onClick = onToggleStretchBonus,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_stretch_bonus"),
                    label = { Text(text = stringResource(R.string.matrix_stretch_bonus)) },
                )
            }

            val labelColumnWidth = 148.dp
            val offerColumnWidth = 164.dp
            val scrollState = rememberScrollState()

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.width(labelColumnWidth)) {
                    Box(modifier = Modifier.height(74.dp), contentAlignment = Alignment.BottomStart) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    MatrixRowLabel(stringResource(R.string.matrix_row_city_cola))
                    MatrixRowLabel(stringResource(R.string.matrix_row_base_y1))
                    MatrixRowLabel(stringResource(R.string.matrix_row_target_bonus))
                    MatrixRowLabel(stringResource(R.string.matrix_row_rsu_4y))
                    MatrixRowLabel(stringResource(R.string.matrix_row_vesting_curve))
                    MatrixRowLabel(stringResource(R.string.matrix_row_y1_cliff))
                    MatrixRowLabel(stringResource(R.string.matrix_row_signon_relo))
                    MatrixRowLabel(stringResource(R.string.matrix_row_401k))
                    MatrixRowLabel(stringResource(R.string.matrix_row_tax_drag))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    MatrixRowLabel(stringResource(R.string.matrix_row_4y_gross), bold = true)
                    MatrixRowLabel(stringResource(R.string.matrix_row_4y_net), bold = true)
                    MatrixRowLabel(stringResource(R.string.matrix_row_4y_cola), bold = true)
                    MatrixRowLabel(stringResource(R.string.matrix_row_avg_annual), bold = true)
                    Spacer(modifier = Modifier.height(52.dp))
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    projections.forEachIndexed { index, proj ->
                        OfferMatrixColumn(
                            index = index,
                            projection = proj,
                            isWinner = proj.offer.id == summary.winnerOfferId && projections.size > 1,
                            showColaNormalized = showColaNormalized,
                            columnWidth = offerColumnWidth,
                            onEditOffer = { onEditOffer(proj.offer) },
                            onInspectVesting = { onInspectVesting(proj.offer.id) },
                        )
                    }
                }
            }

            if (!isPro) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    onClick = onOpenPaywall,
                ) {
                    Text(
                        text = stringResource(R.string.free_tier_two_offer_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferMatrixColumn(
    index: Int,
    projection: OfferProjection,
    isWinner: Boolean,
    showColaNormalized: Boolean,
    columnWidth: androidx.compose.ui.unit.Dp,
    onEditOffer: () -> Unit,
    onInspectVesting: () -> Unit,
) {
    val offer = projection.offer
    val headerBg = if (isWinner) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Column(
        modifier = Modifier
            .width(columnWidth)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Surface(
            color = headerBg,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = offer.companyName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = offer.roleTitle,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onEditOffer,
                    modifier = Modifier.testTag("btn_edit_offer_$index"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit_offer),
                    )
                }
            }
        }

        val y1 = projection.yearlyBreakdowns.firstOrNull()
        val match4y = projection.yearlyBreakdowns.sumOf { it.match401k }
        MatrixCellValue("${offer.cityName.substringBefore(",")} (${offer.colaIndex.toInt()})")
        MatrixCellValue(CompFormatters.currency(offer.baseSalary))
        MatrixCellValue(CompFormatters.currency(y1?.bonusAmount ?: 0.0))
        MatrixCellValue(CompFormatters.currency(offer.rsuTotalGrant))
        MatrixCellValue(offer.vestingCurve.codeLabel)
        MatrixCellValue(CompFormatters.currency(projection.yearOneCliffAmount))
        MatrixCellValue(CompFormatters.currency(offer.signOnTotal + offer.relocationBonus))
        MatrixCellValue(CompFormatters.currency(match4y))
        MatrixCellValue("-${CompFormatters.currency(projection.effectiveTaxPaidFourYear)}")
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        MatrixCellValue(CompFormatters.currency(projection.fourYearGrossTotal), emphasize = true)
        MatrixCellValue(CompFormatters.currency(projection.fourYearNetTotal), emphasize = true)
        MatrixCellValue(
            value = CompFormatters.currency(projection.fourYearColaNormalizedTotal),
            emphasize = true,
            highlightMint = isWinner,
        )
        val avgDisplay = if (showColaNormalized) {
            projection.averageAnnualColaNormalized
        } else {
            projection.averageAnnualNet
        }
        MatrixCellValue(CompFormatters.currency(avgDisplay), emphasize = true)

        OutlinedButton(
            onClick = onInspectVesting,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .heightIn(min = 48.dp)
                .testTag("btn_inspect_vesting_$index"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Timeline,
                contentDescription = null,
                modifier = Modifier.padding(end = 4.dp),
            )
            Text(
                text = stringResource(R.string.matrix_inspect_vesting_cta),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MatrixRowLabel(label: String, bold: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MatrixCellValue(
    value: String,
    emphasize: Boolean = false,
    highlightMint: Boolean = false,
) {
    val textColor = when {
        highlightMint -> MaterialTheme.colorScheme.secondary
        emphasize -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = value,
            style = TabularNumeralStyle.copy(
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ExecutiveSummaryBanner(
    summary: ComparisonMatrixSummary,
    onOpenVestingDrawer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val winner = summary.projections.firstOrNull { it.offer.id == summary.winnerOfferId }
        ?: summary.projections.firstOrNull()
        ?: return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stringResource(R.string.summary_leader_prefix)} ${winner.offer.companyName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                val subtitle = if (summary.projections.size > 1) {
                    stringResource(
                        R.string.summary_advantage_format,
                        CompFormatters.currency(summary.fourYearColaAdvantageVsSecond),
                    )
                } else {
                    stringResource(R.string.summary_single_offer_hint)
                }
                Text(
                    text = subtitle,
                    style = TabularNumeralStyle.copy(
                        fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
            AssistChip(
                onClick = { onOpenVestingDrawer(winner.offer.id) },
                label = { Text(text = winner.offer.vestingCurve.codeLabel) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}
