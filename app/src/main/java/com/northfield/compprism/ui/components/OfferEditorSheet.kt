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
import androidx.compose.runtime.Stable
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

@Stable
private class OfferFormState(private val initial: JobOffer) {
    var company by mutableStateOf(initial.companyName)
    var role by mutableStateOf(initial.roleTitle)
    var cityName by mutableStateOf(initial.cityName)
    var colaIndexText by mutableStateOf(initial.colaIndex.toInt().toString())
    var baseSalaryText by mutableStateOf(initial.baseSalary.toLong().toString())
    var baseGrowthText by mutableStateOf(initial.annualBaseGrowthPct.toString())
    var bonusPctText by mutableStateOf(initial.targetBonusPct.toString())
    var stretchBonusPctText by mutableStateOf(initial.stretchBonusPct.toString())
    var signOnText by mutableStateOf(initial.signOnTotal.toLong().toString())
    var clawbackMonthsText by mutableStateOf(initial.signOnClawbackMonths.toString())
    var relocationText by mutableStateOf(initial.relocationBonus.toLong().toString())
    var match401kText by mutableStateOf(initial.match401kPct.toString())
    var rsuGrantText by mutableStateOf(initial.rsuTotalGrant.toLong().toString())
    var taxRateText by mutableStateOf(initial.effectiveTaxRatePct.toString())
    var selectedCurve by mutableStateOf(initial.vestingCurve)
    var hasOneYearCliff by mutableStateOf(initial.hasOneYearCliff)

    fun toOffer(): JobOffer = initial.copy(
        companyName = company,
        roleTitle = role,
        cityName = cityName,
        colaIndex = colaIndexText.toDoubleOrNull()?.coerceIn(50.0, 250.0) ?: initial.colaIndex,
        baseSalary = baseSalaryText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: initial.baseSalary,
        annualBaseGrowthPct = baseGrowthText.toDoubleOrNull()?.coerceIn(0.0, 25.0)
            ?: initial.annualBaseGrowthPct,
        targetBonusPct = bonusPctText.toDoubleOrNull()?.coerceIn(0.0, 200.0)
            ?: initial.targetBonusPct,
        stretchBonusPct = stretchBonusPctText.toDoubleOrNull()?.coerceIn(0.0, 250.0)
            ?: initial.stretchBonusPct,
        signOnTotal = signOnText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: initial.signOnTotal,
        signOnClawbackMonths = clawbackMonthsText.toIntOrNull()?.coerceIn(0, 48)
            ?: initial.signOnClawbackMonths,
        relocationBonus = relocationText.toDoubleOrNull()?.coerceAtLeast(0.0)
            ?: initial.relocationBonus,
        match401kPct = match401kText.toDoubleOrNull()?.coerceIn(0.0, 25.0) ?: initial.match401kPct,
        rsuTotalGrant = rsuGrantText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: initial.rsuTotalGrant,
        vestingCurve = selectedCurve,
        hasOneYearCliff = hasOneYearCliff,
        effectiveTaxRatePct = taxRateText.toDoubleOrNull()?.coerceIn(0.0, 65.0)
            ?: initial.effectiveTaxRatePct,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferEditorSheet(
    initialOffer: JobOffer,
    isExistingOffer: Boolean,
    onSave: (JobOffer) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val form = remember(initialOffer.id) { OfferFormState(initialOffer) }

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

            OfferIdentitySection(form)
            OfferNumericFieldsSection(form)
            OfferVestingSection(form)

            Button(
                onClick = { onSave(form.toOffer()) },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfferIdentitySection(form: OfferFormState) {
    OutlinedTextField(
        value = form.company,
        onValueChange = { form.company = it },
        label = { Text(stringResource(R.string.field_company)) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_company"),
    )

    OutlinedTextField(
        value = form.role,
        onValueChange = { form.role = it },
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
                selected = form.cityName == preset.cityName,
                onClick = {
                    form.cityName = preset.cityName
                    form.colaIndexText = preset.colaIndex.toInt().toString()
                    form.taxRateText = preset.suggestedTaxPct.toString()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("city_preset_${preset.id}"),
                label = {
                    Text("${preset.cityName.substringBefore(",")} (${preset.colaIndex.toInt()})")
                },
            )
        }
    }
}

@Composable
private fun OfferNumericFieldsSection(form: OfferFormState) {
    NumericFieldPair(
        leftValue = form.baseSalaryText,
        onLeftChange = { form.baseSalaryText = it },
        leftLabel = stringResource(R.string.field_base_salary),
        leftTag = "input_base_salary",
        rightValue = form.bonusPctText,
        onRightChange = { form.bonusPctText = it },
        rightLabel = stringResource(R.string.field_target_bonus),
        rightTag = "input_bonus_pct",
    )
    NumericFieldPair(
        leftValue = form.rsuGrantText,
        onLeftChange = { form.rsuGrantText = it },
        leftLabel = stringResource(R.string.field_rsu_grant),
        leftTag = "input_rsu_grant",
        rightValue = form.signOnText,
        onRightChange = { form.signOnText = it },
        rightLabel = stringResource(R.string.field_sign_on),
        rightTag = "input_sign_on",
    )
    NumericFieldPair(
        leftValue = form.taxRateText,
        onLeftChange = { form.taxRateText = it },
        leftLabel = stringResource(R.string.field_effective_tax),
        leftTag = "input_tax_rate",
        rightValue = form.colaIndexText,
        onRightChange = { form.colaIndexText = it },
        rightLabel = stringResource(R.string.field_cola_index),
        rightTag = "input_cola_index",
    )
    NumericFieldPair(
        leftValue = form.baseGrowthText,
        onLeftChange = { form.baseGrowthText = it },
        leftLabel = stringResource(R.string.field_base_growth),
        leftTag = null,
        rightValue = form.match401kText,
        onRightChange = { form.match401kText = it },
        rightLabel = stringResource(R.string.field_match_401k),
        rightTag = null,
    )
    NumericFieldPair(
        leftValue = form.stretchBonusPctText,
        onLeftChange = { form.stretchBonusPctText = it },
        leftLabel = stringResource(R.string.field_stretch_bonus),
        leftTag = null,
        rightValue = form.clawbackMonthsText,
        onRightChange = { form.clawbackMonthsText = it },
        rightLabel = stringResource(R.string.field_clawback_months),
        rightTag = null,
    )
    OutlinedTextField(
        value = form.relocationText,
        onValueChange = { form.relocationText = it },
        label = { Text(stringResource(R.string.field_relocation)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun NumericFieldPair(
    leftValue: String,
    onLeftChange: (String) -> Unit,
    leftLabel: String,
    leftTag: String?,
    rightValue: String,
    onRightChange: (String) -> Unit,
    rightLabel: String,
    rightTag: String?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = leftValue,
            onValueChange = onLeftChange,
            label = { Text(leftLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = if (leftTag != null) Modifier.weight(1f).testTag(leftTag) else Modifier.weight(1f),
        )
        OutlinedTextField(
            value = rightValue,
            onValueChange = onRightChange,
            label = { Text(rightLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = if (rightTag != null) Modifier.weight(1f).testTag(rightTag) else Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfferVestingSection(form: OfferFormState) {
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
                selected = form.selectedCurve == curve,
                onClick = { form.selectedCurve = curve },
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
            checked = form.hasOneYearCliff,
            onCheckedChange = { form.hasOneYearCliff = it },
            modifier = Modifier.testTag("switch_one_year_cliff"),
        )
    }
}
