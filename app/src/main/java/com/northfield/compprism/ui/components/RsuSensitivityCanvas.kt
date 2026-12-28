package com.northfield.compprism.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.model.OfferProjection
import com.northfield.compprism.domain.model.SensitivityScenario
import com.northfield.compprism.ui.theme.ChartBaseIndigo
import com.northfield.compprism.ui.theme.ChartBonusSky
import com.northfield.compprism.ui.theme.ChartRsuMint
import com.northfield.compprism.ui.theme.ChartTaxRose
import com.northfield.compprism.ui.theme.TabularNumeralStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RsuSensitivityCanvasCard(
    projections: List<OfferProjection>,
    scenario: SensitivityScenario,
    onStockMultiplierChange: (Double) -> Unit,
    onColaOverrideChange: (Double?) -> Unit,
    onTaxOverrideChange: (Double?) -> Unit,
    onResetScenario: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var lastHapticStep by remember { mutableIntStateOf(10) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.canvas_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.canvas_section_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onResetScenario,
                    modifier = Modifier.testTag("btn_reset_scenario"),
                ) {
                    Text(text = stringResource(R.string.action_reset_sensitivity))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LegendPill(ChartBaseIndigo, stringResource(R.string.canvas_legend_base))
                LegendPill(ChartBonusSky, stringResource(R.string.canvas_legend_bonus))
                LegendPill(ChartRsuMint, stringResource(R.string.canvas_legend_rsu))
                LegendPill(ChartTaxRose, stringResource(R.string.canvas_legend_tax))
            }

            val gridLineColor = MaterialTheme.colorScheme.outlineVariant
            val labelDotColor = MaterialTheme.colorScheme.secondary

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("rsu_sensitivity_canvas")
                    .pointerInput(scenario.stockMultiplier) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            val delta = dragAmount / 320.0
                            val updated = (scenario.stockMultiplier + delta).coerceIn(0.5, 3.0)
                            val step = (updated * 10.0).roundToInt()
                            if (step != lastHapticStep) {
                                lastHapticStep = step
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onStockMultiplierChange(updated)
                        }
                    },
            ) {
                val width = size.width
                val height = size.height
                val chartBottom = height - 24f
                val chartTop = 16f
                val chartHeight = (chartBottom - chartTop).coerceAtLeast(40f)

                val maxGross = projections
                    .flatMap { it.yearlyBreakdowns }
                    .maxOfOrNull { it.grossTotalComp }
                    ?.coerceAtLeast(1.0) ?: 1.0

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                for (i in 0..3) {
                    val y = chartTop + (chartHeight * (i / 3f))
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.5f,
                        pathEffect = if (i < 3) dashEffect else null,
                    )
                }

                if (projections.isEmpty()) return@Canvas

                val yearSlots = 4
                val groupWidth = width / yearSlots
                val visibleOffers = projections.take(4)
                val offerCount = visibleOffers.size
                val innerPadding = 12f
                val barWidth = ((groupWidth - innerPadding * 2) / offerCount.coerceAtLeast(1) - 6f)
                    .coerceIn(14f, 44f)

                for (yearIdx in 0 until yearSlots) {
                    val groupStart = yearIdx * groupWidth + innerPadding
                    visibleOffers.forEachIndexed { offerIdx, proj ->
                        val yr = proj.yearlyBreakdowns.getOrNull(yearIdx) ?: return@forEachIndexed
                        val x = groupStart + offerIdx * (barWidth + 6f)

                        val baseH = ((yr.baseSalary + yr.match401k) / maxGross).toFloat() * chartHeight
                        val bonusH = ((yr.bonusAmount + yr.signOnAndRelocation) / maxGross).toFloat() * chartHeight
                        val rsuH = (yr.rsuVestedAmount / maxGross).toFloat() * chartHeight

                        var cursorY = chartBottom
                        if (baseH > 0f) {
                            drawRoundRect(
                                color = ChartBaseIndigo,
                                topLeft = Offset(x, cursorY - baseH),
                                size = Size(barWidth, baseH),
                                cornerRadius = CornerRadius(4f, 4f),
                            )
                            cursorY -= baseH
                        }
                        if (bonusH > 0f) {
                            drawRect(
                                color = ChartBonusSky,
                                topLeft = Offset(x, cursorY - bonusH),
                                size = Size(barWidth, bonusH),
                            )
                            cursorY -= bonusH
                        }
                        if (rsuH > 0f) {
                            drawRoundRect(
                                color = ChartRsuMint,
                                topLeft = Offset(x, cursorY - rsuH),
                                size = Size(barWidth, rsuH),
                                cornerRadius = CornerRadius(4f, 4f),
                            )
                        }

                        // Tax drag marker notch + COLA net marker dot
                        val taxRatio = (yr.estimatedTaxDrag / maxGross).toFloat() * chartHeight
                        val taxY = (chartBottom - (baseH + bonusH + rsuH) + taxRatio).coerceAtMost(chartBottom)
                        drawLine(
                            color = ChartTaxRose,
                            start = Offset(x, taxY),
                            end = Offset(x + barWidth, taxY),
                            strokeWidth = 3f,
                        )

                        val colaY = chartBottom - ((yr.colaNormalizedPurchasingPower / maxGross).toFloat() * chartHeight)
                        drawCircle(
                            color = labelDotColor,
                            radius = 5f,
                            center = Offset(x + barWidth / 2f, colaY.coerceIn(chartTop, chartBottom)),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                for (year in 1..4) {
                    Text(
                        text = stringResource(R.string.drawer_year_header, year),
                        style = TabularNumeralStyle.copy(
                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }

            // Stock Multiplier Slider (-50% to +200%)
            Column {
                Text(
                    text = stringResource(
                        R.string.label_stock_multiplier,
                        CompFormatters.stockDeltaLabel(scenario.stockMultiplier),
                    ),
                    style = TabularNumeralStyle.copy(
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.primary,
                    ),
                )
                Slider(
                    value = scenario.stockMultiplier.toFloat(),
                    onValueChange = { raw ->
                        val step = (raw * 10f).roundToInt()
                        if (step != lastHapticStep) {
                            lastHapticStep = step
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onStockMultiplierChange(raw.toDouble())
                    },
                    valueRange = 0.5f..3.0f,
                    modifier = Modifier.testTag("slider_stock_multiplier"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }

            // COLA Index Waterfall Slider
            Column {
                val colaLabel = scenario.overrideColaIndex?.let {
                    stringResource(R.string.label_cola_override, it.roundToInt().toString())
                } ?: stringResource(R.string.label_cola_default)
                Text(
                    text = colaLabel,
                    style = TabularNumeralStyle.copy(
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.secondary,
                    ),
                )
                Slider(
                    value = (scenario.overrideColaIndex ?: 118.0).toFloat(),
                    onValueChange = { onColaOverrideChange(it.toDouble()) },
                    valueRange = 80f..180f,
                    modifier = Modifier.testTag("slider_cola_override"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.secondary,
                        activeTrackColor = MaterialTheme.colorScheme.secondary,
                    ),
                )
            }

            // Marginal Tax Drag Slider
            Column {
                val taxLabel = scenario.overrideTaxRatePct?.let {
                    stringResource(R.string.label_tax_override, CompFormatters.percent(it))
                } ?: stringResource(R.string.label_tax_default)
                Text(
                    text = taxLabel,
                    style = TabularNumeralStyle.copy(
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.tertiary,
                    ),
                )
                Slider(
                    value = (scenario.overrideTaxRatePct ?: 28.0).toFloat(),
                    onValueChange = { onTaxOverrideChange(it.toDouble()) },
                    valueRange = 15f..50f,
                    modifier = Modifier.testTag("slider_tax_override"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.tertiary,
                        activeTrackColor = MaterialTheme.colorScheme.tertiary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun LegendPill(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color = color, shape = CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(modifier = Modifier.size(2.dp))
}
