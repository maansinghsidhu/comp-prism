package com.northfield.compprism.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.compprism.R
import com.northfield.compprism.data.local.ThemeModePreference
import com.northfield.compprism.data.local.UserPreferences
import com.northfield.compprism.data.remote.CloudSyncState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSyncSheet(
    preferences: UserPreferences,
    cloudSync: CloudSyncState,
    onThemeModeChange: (ThemeModePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onTestProPreviewChange: (Boolean) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("settings_sheet_root")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
            )

            Text(
                text = stringResource(R.string.settings_appearance_section),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = preferences.themeMode == ThemeModePreference.SYSTEM,
                    onClick = { onThemeModeChange(ThemeModePreference.SYSTEM) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    label = { Text(stringResource(R.string.theme_system)) },
                )
                FilterChip(
                    selected = preferences.themeMode == ThemeModePreference.LIGHT,
                    onClick = { onThemeModeChange(ThemeModePreference.LIGHT) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    label = { Text(stringResource(R.string.theme_light)) },
                )
                FilterChip(
                    selected = preferences.themeMode == ThemeModePreference.DARK,
                    onClick = { onThemeModeChange(ThemeModePreference.DARK) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    label = { Text(stringResource(R.string.theme_dark)) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferences.useDynamicColor,
                    onCheckedChange = onDynamicColorChange,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_cloud_section),
                style = MaterialTheme.typography.titleMedium,
            )
            val signedInEmail = cloudSync.signedInEmail
            Text(
                text = if (signedInEmail != null) {
                    stringResource(R.string.settings_cloud_signed_in, signedInEmail)
                } else {
                    stringResource(R.string.settings_cloud_signed_out)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (cloudSync.signedInUid == null) {
                OutlinedButton(
                    onClick = onSignInWithGoogle,
                    enabled = !cloudSync.isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.action_google_signin))
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudSync.isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_cloud_sync"),
                    ) {
                        Text(stringResource(R.string.action_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.action_google_signout))
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_qa_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_test_pro_toggle),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferences.testProPreview,
                    onCheckedChange = onTestProPreviewChange,
                    modifier = Modifier.testTag("switch_test_pro_preview"),
                )
            }

            Text(
                text = stringResource(R.string.settings_privacy_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = {
                    val policyUrl =
                        "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#comp-prism"
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(policyUrl),
                    )
                    runCatching { context.startActivity(intent) }
                },
            ) {
                Text(stringResource(R.string.action_open_privacy_policy))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
