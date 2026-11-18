package com.securex.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXSwitchIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.Verdict

@Composable
internal fun HistoryRoute(onBack: () -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state,
        onBack,
        viewModel::requestClear,
        viewModel::confirmClear,
        viewModel::cancelClear,
        viewModel::retry
    )
}

@Composable
internal fun DataControlsRoute(onBack: () -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val healthViewModel: HealthDataViewModel = hiltViewModel()
    val healthState by healthViewModel.state.collectAsStateWithLifecycle()
    DataControlsScreen(
        state,
        onBack,
        viewModel::setEnabled,
        viewModel::requestClear,
        viewModel::confirmClear,
        viewModel::cancelClear,
        viewModel::retry
    ) {
        HealthDataSection(
            healthState,
            healthViewModel::requestClear,
            healthViewModel::confirmClear,
            healthViewModel::cancelClear,
            healthViewModel::retry
        )
    }
}

@Composable
internal fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    SettingsScaffold(
        title = stringResource(R.string.history_title),
        eyebrow = stringResource(R.string.history_eyebrow),
        subtitle = stringResource(R.string.history_subtitle),
        onBack = onBack
    ) {
        HistoryStatus(state, onRetry)
        if (!state.loading && !state.failed &&
            state.entries.isEmpty()
        ) {
            SecureXNote(
                SecureXIcons.List,
                stringResource(R.string.history_empty_title),
                body = stringResource(R.string.history_empty_body),
                tone = Tone.NEUTRAL
            )
        }
        state.entries.forEach { entry ->
            Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xxs)) {
                Text(
                    entry.host,
                    color = SecureXTheme.colors.ink,
                    style = MaterialTheme.typography.titleSmall.merge(
                        TextStyle(textDirection = TextDirection.Ltr)
                    )
                )
                Text(stringResource(entry.verdict.historyLabel), color = SecureXTheme.colors.ink)
                Text(
                    secureXDateTime(entry.checkedAtMillis, short = true),
                    color = SecureXTheme.colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    stringResource(
                        R.string.history_versions,
                        entry.engineVersion,
                        entry.policyVersion
                    ),
                    color = SecureXTheme.colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            SecureXListDivider()
        }
        SecureXNote(
            SecureXIcons.Lock,
            stringResource(R.string.history_minimal_title),
            body = stringResource(R.string.history_minimal_body),
            tone = Tone.INFO
        )
        if (state.entries.isNotEmpty()) {
            SecureXNavRow(
                SecureXIcons.Trash,
                stringResource(R.string.history_clear),
                tone = Tone.REVIEW,
                onClick = if (!state.busy) onClear else null
            )
        }
    }
    ClearHistoryDialog(state.confirmClear, onConfirm, onCancel)
}

@Composable
internal fun DataControlsScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onEnabled: (Boolean) -> Unit,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    healthControls: @Composable () -> Unit = {}
) {
    SettingsScaffold(
        title = stringResource(R.string.data_title),
        eyebrow = stringResource(R.string.data_eyebrow),
        subtitle = stringResource(R.string.data_subtitle),
        onBack = onBack
    ) {
        HistoryStatus(state, onRetry)
        SecureXNote(
            SecureXIcons.Lock,
            stringResource(R.string.data_on_device_title),
            body = stringResource(R.string.data_on_device_body),
            tone = Tone.POSITIVE
        )
        Row(
            Modifier.fillMaxWidth().toggleable(
                value = state.enabled,
                enabled = !state.loading && !state.busy && !state.failed,
                role = Role.Switch,
                onValueChange = onEnabled
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.history_enable), color = SecureXTheme.colors.ink)
                Text(
                    stringResource(R.string.history_enable_body),
                    color = SecureXTheme.colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            SecureXSwitchIndicator(
                state.enabled,
                enabled =
                    !state.loading && !state.busy && !state.failed
            )
        }
        SecureXSectionTitle(stringResource(R.string.data_stored))
        SecureXListGroup {
            SecureXNavRow(
                SecureXIcons.Clock,
                stringResource(R.string.data_results),
                supporting = stringResource(R.string.data_results_body),
                tone = Tone.CAUTION
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Message,
                stringResource(R.string.data_messages),
                supporting = stringResource(R.string.data_messages_body),
                tone = Tone.POSITIVE
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Link,
                stringResource(R.string.data_links),
                supporting = stringResource(R.string.data_links_body),
                tone = Tone.INFO
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Settings,
                stringResource(R.string.data_preferences),
                supporting = stringResource(R.string.data_preferences_body),
                tone = Tone.NEUTRAL
            )
        }
        SecureXNavRow(
            SecureXIcons.Trash,
            stringResource(R.string.history_clear),
            tone = Tone.REVIEW,
            onClick = if (!state.loading && !state.busy && !state.failed) onClear else null
        )
        SecureXNote(
            SecureXIcons.Info,
            stringResource(R.string.data_delete_title),
            body = stringResource(R.string.data_delete_body),
            tone = Tone.INFO
        )
        healthControls()
    }
    ClearHistoryDialog(state.confirmClear, onConfirm, onCancel)
}

@Composable
private fun HistoryStatus(state: HistoryUiState, onRetry: () -> Unit) {
    if (state.loading || state.busy) CircularProgressIndicator(color = SecureXTheme.colors.brand)
    if (state.failed) {
        SecureXNote(SecureXIcons.Alert, stringResource(R.string.history_error), tone = Tone.CAUTION)
        SecureXPrimaryButton(stringResource(R.string.history_retry), onRetry)
    }
}

@Composable
private fun ClearHistoryDialog(show: Boolean, onConfirm: () -> Unit, onCancel: () -> Unit) {
    if (show) {
        AlertDialog(
            onDismissRequest = onCancel,
            containerColor = SecureXTheme.colors.paper,
            title = {
                Text(stringResource(R.string.history_clear_title), color = SecureXTheme.colors.ink)
            },
            text = {
                Text(stringResource(R.string.history_clear_body), color = SecureXTheme.colors.ink)
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(
                        stringResource(R.string.history_clear),
                        color = SecureXTheme.colors.coralText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.history_cancel), color = SecureXTheme.colors.ink)
                }
            }
        )
    }
}

private val Verdict.historyLabel: Int
    get() = when (this) {
        Verdict.UNCERTAIN -> R.string.history_uncertain
        Verdict.SUSPICIOUS -> R.string.history_suspicious
        Verdict.PHISHING -> R.string.history_phishing
        Verdict.NO_SIGNIFICANT_RISK -> R.string.history_no_risk
    }
