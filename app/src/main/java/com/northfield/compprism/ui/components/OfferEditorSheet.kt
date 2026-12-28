package com.northfield.compprism.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.model.ColaPresets
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.VestingCurve

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OfferEditorSheet(
    initialOffer: JobOffer,
    isExistingOffer: Boolean,
    onSave: (JobOffer) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var company by remember(initialOffer.id) { mutableStateOf(initialOffer.companyName) }
    var role by remember(initialOffer.id) { mutableStateOf(initialOffer.roleTitle) }
    var cityName by remember(initialOffer.id) { mutableStateOf(initialOffer.cityName) }
    var colaIndexText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.colaIndex.toInt().toString())
    }
    var baseSalaryText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.baseSalary.toLong().toString())
    }
    var baseGrowthText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.annualBaseGrowthPct.toString())
    }
    var bonusPctText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.targetBonusPct.toString())
    }
    var stretchBonusPctText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.stretchBonusPct.toString())
    }
    var signOnText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.signOnTotal.toLong().toString())
    }
    var clawbackMonthsText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.signOnClawbackMonths.toString())
    }
    var relocationText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.relocationBonus.toLong().toString())
    }
    var match401kText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.match401kPct.toString())
    }
    var rsuGrantText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.rsuTotalGrant.toLong().toString())
    }
    var taxRateText by remember(initialOffer.id) {
        mutableStateOf(initialOffer.effectiveTaxRatePct.toString())
    }
    var selectedCurve by remember(initialOffer.id) { mutableStateOf(initialOffer.vestingCurve) }
    var hasOneYearCliff by remember(initialOffer.id) { mutableStateOf(initialOffer.hasOneYearCliff) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("editor_sheet_root")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isExistingOffer) {
                    stringResource(R.string.editor_title_edit)
                } else {
                    stringResource(R.string.editor_title_new)
                },
                style = MaterialTheme.typography.headlineMedium,
            )

            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text(stringResource(R.string.field_company)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_company"),
            )

            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text(stringResource(R.string.field_role)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_role"),
            )

            Text(
                text = stringResource(R.string.field_city_preset),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ColaPresets.cities.forEach { preset ->
                    FilterChip(
                        selected = cityName == preset.cityName,
                        onClick = {
                            cityName = preset.cityName
                            colaIndexText = preset.colaIndex.toInt().toString()
                            taxRateText = preset.suggestedTaxPct.toString()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("city_preset_${preset.id}"),
                        label = { Text("${preset.cityName.substringBefore(",")} (${preset.colaIndex.toInt()})") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = baseSalaryText,
                    onValueChange = { baseSalaryText = it },
                    label = { Text(stringResource(R.string.field_base_salary)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_base_salary"),
                )
                OutlinedTextField(
                    value = bonusPctText,
                    onValueChange = { bonusPctText = it },
                    label = { Text(stringResource(R.string.field_target_bonus)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_bonus_pct"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = rsuGrantText,
                    onValueChange = { rsuGrantText = it },
                    label = { Text(stringResource(R.string.field_rsu_grant)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_rsu_grant"),
                )
                OutlinedTextField(
                    value = signOnText,
                    onValueChange = { signOnText = it },
                    label = { Text(stringResource(R.string.field_sign_on)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_sign_on"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = taxRateText,
                    onValueChange = { taxRateText = it },
                    label = { Text(stringResource(R.string.field_effective_tax)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_tax_rate"),
                )
                OutlinedTextField(
                    value = colaIndexText,
                    onValueChange = { colaIndexText = it },
                    label = { Text(stringResource(R.string.field_cola_index)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_cola_index"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = baseGrowthText,
                    onValueChange = { baseGrowthText = it },
                    label = { Text(stringResource(R.string.field_base_growth)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = match401kText,
                    onValueChange = { match401kText = it },
                    label = { Text(stringResource(R.string.field_match_401k)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = stretchBonusPctText,
                    onValueChange = { stretchBonusPctText = it },
                    label = { Text(stringResource(R.string.field_stretch_bonus)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = clawbackMonthsText,
                    onValueChange = { clawbackMonthsText = it },
                    label = { Text(stringResource(R.string.field_clawback_months)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = relocationText,
                onValueChange = { relocationText = it },
                label = { Text(stringResource(R.string.field_relocation)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = stringResource(R.string.field_vesting_curve),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VestingCurve.entries.forEach { curve ->
                    FilterChip(
                        selected = selectedCurve == curve,
                        onClick = { selectedCurve = curve },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("curve_${curve.name}"),
                        label = { Text(curve.codeLabel) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.field_one_year_cliff),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = hasOneYearCliff,
                    onCheckedChange = { hasOneYearCliff = it },
                    modifier = Modifier.testTag("switch_one_year_cliff"),
                )
            }

            Button(
                onClick = {
                    val offer = initialOffer.copy(
                        companyName = company,
                        roleTitle = role,
                        cityName = cityName,
                        colaIndex = colaIndexText.toDoubleOrNull()?.coerceIn(50.0, 250.0)
                            ?: initialOffer.colaIndex,
                        baseSalary = baseSalaryText.toDoubleOrNull()?.coerceAtLeast(0.0)
                            ?: initialOffer.baseSalary,
                        annualBaseGrowthPct = baseGrowthText.toDoubleOrNull()?.coerceIn(0.0, 25.0)
                            ?: initialOffer.annualBaseGrowthPct,
                        targetBonusPct = bonusPctText.toDoubleOrNull()?.coerceIn(0.0, 200.0)
                            ?: initialOffer.targetBonusPct,
                        stretchBonusPct = stretchBonusPctText.toDoubleOrNull()?.coerceIn(0.0, 250.0)
                            ?: initialOffer.stretchBonusPct,
                        signOnTotal = signOnText.toDoubleOrNull()?.coerceAtLeast(0.0)
                            ?: initialOffer.signOnTotal,
                        signOnClawbackMonths = clawbackMonthsText.toIntOrNull()?.coerceIn(0, 48)
                            ?: initialOffer.signOnClawbackMonths,
                        relocationBonus = relocationText.toDoubleOrNull()?.coerceAtLeast(0.0)
                            ?: initialOffer.relocationBonus,
                        match401kPct = match401kText.toDoubleOrNull()?.coerceIn(0.0, 25.0)
                            ?: initialOffer.match401kPct,
                        rsuTotalGrant = rsuGrantText.toDoubleOrNull()?.coerceAtLeast(0.0)
                            ?: initialOffer.rsuTotalGrant,
                        vestingCurve = selectedCurve,
                        hasOneYearCliff = hasOneYearCliff,
                        effectiveTaxRatePct = taxRateText.toDoubleOrNull()?.coerceIn(0.0, 65.0)
                            ?: initialOffer.effectiveTaxRatePct,
                    )
                    onSave(offer)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_offer"),
            ) {
                Text(stringResource(R.string.action_save_offer))
            }

            if (isExistingOffer) {
                OutlinedButton(
                    onClick = { onDelete(initialOffer.id) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_delete_offer"),
                ) {
                    Text(stringResource(R.string.action_delete_offer))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
