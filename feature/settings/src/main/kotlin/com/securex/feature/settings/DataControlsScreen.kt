package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSwitchIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as HealthR

@Composable
internal fun DataControlsRoute(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
    healthViewModel: HealthDataViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val healthState by healthViewModel.state.collectAsStateWithLifecycle()
    DataControlsScreen(
        state = state,
        onBack = onBack,
        onEnabled = viewModel::setEnabled,
        onClear = viewModel::requestClear,
        onConfirm = viewModel::confirmClear,
        onCancel = viewModel::cancelClear,
        onRetry = viewModel::retry,
        health = HealthDataControls(
            healthState,
            healthViewModel::requestClear,
            healthViewModel::confirmClear,
            healthViewModel::cancelClear,
            healthViewModel::retry
        )
    )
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
    health: HealthDataControls? = null
) {
    when {
        state.confirmClear -> {
            DeletionPage(DeletionScope.LINKS, onConfirm, onCancel)
            return
        }

        health?.state?.confirm == true -> {
            DeletionPage(DeletionScope.HEALTH, health.onConfirm, health.onCancel)
            return
        }
    }

    SettingsScaffold(stringResource(R.string.data_title), onBack) {
        HistoryStatus(state, onRetry)
        val enabled = !state.loading && !state.busy && !state.failed
        val historyLabel = when {
            state.loading -> R.string.gallery_history_reading
            state.failed -> R.string.gallery_history_unavailable
            state.enabled -> R.string.gallery_history_on
            else -> R.string.gallery_history_off
        }
        SettingsRow(
            SecureXIcons.Clock,
            stringResource(R.string.history_enable),
            stringResource(historyLabel),
            modifier = Modifier.toggleable(
                value = state.enabled,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onEnabled
            ),
            enabled = enabled,
            trailing = { SecureXSwitchIndicator(state.enabled, enabled) }
        )
        SettingsNote(SecureXIcons.Info, stringResource(R.string.gallery_history_consent))
        SettingsSectionTitle(stringResource(R.string.data_stored))
        Column {
            SettingsRow(
                SecureXIcons.Clock,
                stringResource(R.string.history_clear),
                stringResource(R.string.gallery_history_delete_summary),
                enabled = enabled,
                onClick = onClear,
                trailing = { SettingsEndIcon(SecureXIcons.Trash) }
            )
            if (health != null) {
                SettingsDivider()
                HealthDataRow(health)
            }
        }
        SettingsNote(SecureXIcons.Lock, stringResource(R.string.gallery_data_no_raw))
    }
}

internal data class HealthDataControls(
    val state: HealthDataState,
    val onClear: () -> Unit,
    val onConfirm: () -> Unit,
    val onCancel: () -> Unit,
    val onRetry: () -> Unit
)

@Composable
private fun HealthDataRow(health: HealthDataControls) {
    val state = health.state
    SettingsRow(
        SecureXIcons.DevicePhone,
        stringResource(R.string.gallery_health_clear),
        stringResource(R.string.gallery_health_clear_summary),
        enabled = state.hasData && !state.loading && !state.busy && !state.failed,
        onClick = health.onClear,
        trailing = { SettingsEndIcon(SecureXIcons.Trash) }
    )
    if (state.loading || state.busy) {
        CircularProgressIndicator(color = SecureXTheme.colors.brand)
    }
    if (state.failed) {
        SettingsNote(
            SecureXIcons.Alert,
            stringResource(HealthR.string.health_error),
            SecureXTheme.colors.amberSoft,
            SecureXTheme.colors.amberText
        )
        SecureXPrimaryButton(stringResource(HealthR.string.health_retry), health.onRetry)
    }
}

@Composable
internal fun HistoryStatus(state: HistoryUiState, onRetry: () -> Unit) {
    if (state.loading || state.busy) CircularProgressIndicator(color = SecureXTheme.colors.brand)
    if (state.failed) {
        SettingsNote(
            SecureXIcons.Alert,
            stringResource(R.string.history_error),
            SecureXTheme.colors.amberSoft,
            SecureXTheme.colors.amberText
        )
        SecureXPrimaryButton(stringResource(R.string.history_retry), onRetry)
    }
}
