package com.northfield.compprism.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.engine.CompensationEngine
import com.northfield.compprism.domain.model.CounterOfferDelta
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.ui.theme.TabularNumeralStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CounterOfferSheet(
    offers: List<JobOffer>,
    selectedOfferId: String?,
    delta: CounterOfferDelta,
    onSelectTarget: (String) -> Unit,
    onDeltaChange: (CounterOfferDelta) -> Unit,
    onApplyAsNewOffer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val targetOffer = offers.firstOrNull { it.id == selectedOfferId } ?: offers.firstOrNull()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("counter_offer_sheet_root")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.counter_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.counter_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (offers.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.counter_target_offer),
                    style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    offers.forEach { offer ->
                        FilterChip(
                            selected = offer.id == targetOffer?.id,
                            onClick = { onSelectTarget(offer.id) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text(offer.companyName) },
                        )
                    }
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.counter_base_delta, delta.baseDeltaPct.roundToInt()),
                    style = TabularNumeralStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize),
                )
                Slider(
                    value = delta.baseDeltaPct.toFloat(),
                    onValueChange = { onDeltaChange(delta.copy(baseDeltaPct = it.toDouble())) },
                    valueRange = 0f..35f,
                )
            }

            Column {
                Text(
                    text = stringResource(R.string.counter_rsu_delta, delta.rsuDeltaPct.roundToInt()),
                    style = TabularNumeralStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize),
                )
                Slider(
                    value = delta.rsuDeltaPct.toFloat(),
                    onValueChange = { onDeltaChange(delta.copy(rsuDeltaPct = it.toDouble())) },
                    valueRange = 0f..75f,
                )
            }

            Column {
                Text(
                    text = stringResource(
                        R.string.counter_signon_delta,
                        CompFormatters.currency(delta.signOnDeltaAmount),
                    ),
                    style = TabularNumeralStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize),
                )
                Slider(
                    value = delta.signOnDeltaAmount.toFloat(),
                    onValueChange = { onDeltaChange(delta.copy(signOnDeltaAmount = it.toDouble())) },
                    valueRange = 0f..100_000f,
                )
            }

            if (targetOffer != null) {
                val upgraded = CompensationEngine.applyCounterOffer(targetOffer, delta)
                val projected = CompensationEngine.project(upgraded)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ) {
                    Text(
                        text = stringResource(
                            R.string.counter_new_4y_cola,
                            CompFormatters.currency(projected.fourYearColaNormalizedTotal),
                        ),
                        style = TabularNumeralStyle.copy(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        modifier = Modifier.padding(14.dp),
                    )
                }

                Button(
                    onClick = onApplyAsNewOffer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_apply_counter_offer"),
                ) {
                    Text(stringResource(R.string.action_save_counter_offer))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
