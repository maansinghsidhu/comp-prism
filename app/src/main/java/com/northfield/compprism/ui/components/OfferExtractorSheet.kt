package com.northfield.compprism.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.domain.model.ExtractedOfferDraft
import com.northfield.compprism.ui.theme.TabularNumeralStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferExtractorSheet(
    isPro: Boolean,
    isExtracting: Boolean,
    extractedDraft: ExtractedOfferDraft?,
    onExtractText: (String) -> Unit,
    onExtractDocument: (Uri, String) -> Unit,
    onApplyDraft: (ExtractedOfferDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by rememberSaveable { mutableStateOf("") }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "application/pdf"
            onExtractDocument(uri, mime)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("extractor_sheet_root")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.extractor_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = if (isPro) {
                    stringResource(R.string.extractor_subtitle_pro)
                } else {
                    stringResource(R.string.extractor_subtitle_free)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(stringResource(R.string.extractor_input_hint)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_extractor_text"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onExtractText(inputText) },
                    enabled = inputText.isNotBlank() && !isExtracting,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_run_extract"),
                ) {
                    Text(stringResource(R.string.action_extract_terms))
                }
                OutlinedButton(
                    onClick = {
                        docPicker.launch(arrayOf("application/pdf", "image/*"))
                    },
                    enabled = !isExtracting,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_document"),
                ) {
                    Text(stringResource(R.string.action_pick_pdf_image))
                }
            }

            if (isExtracting) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (extractedDraft != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.extractor_preview_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${extractedDraft.companyName} — ${extractedDraft.roleTitle}",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "${extractedDraft.cityName} · ${extractedDraft.vestingCurve.codeLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val baseLbl = stringResource(R.string.matrix_row_base_y1)
                        val rsuLbl = stringResource(R.string.matrix_row_rsu_4y)
                        val baseAmt = CompFormatters.currency(extractedDraft.baseSalary)
                        val rsuAmt = CompFormatters.currency(extractedDraft.rsuTotalGrant)
                        Text(
                            text = "$baseLbl: $baseAmt · $rsuLbl: $rsuAmt",
                            style = TabularNumeralStyle.copy(
                                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                color = MaterialTheme.colorScheme.secondary,
                            ),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { onApplyDraft(extractedDraft) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_apply_extracted"),
                        ) {
                            Text(stringResource(R.string.action_add_extracted_offer))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
