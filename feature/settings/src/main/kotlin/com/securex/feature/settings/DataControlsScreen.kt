package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSwitchIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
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
        val enabled = state.canEdit
        val checked = state.consentKnown && state.enabled
        val historyLabel = when {
            state.loading -> R.string.gallery_history_reading
            !state.consentKnown -> R.string.gallery_history_unavailable
            state.enabled -> R.string.gallery_history_on
            else -> R.string.gallery_history_off
        }
        SettingsRow(
            Art.drawable.sx_solar_history,
            stringResource(R.string.history_enable),
            stringResource(historyLabel),
            modifier = Modifier.toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onEnabled
            ),
            enabled = enabled,
            trailing = { SecureXSwitchIndicator(checked, enabled) }
        )
        SettingsNote(Art.drawable.sx_solar_info, stringResource(R.string.gallery_history_consent))
        SettingsSectionTitle(stringResource(R.string.data_stored))
        Column {
            SettingsRow(
                Art.drawable.sx_solar_history,
                stringResource(R.string.history_clear),
                stringResource(
                    if (state.cleared) {
                        R.string.settings_history_cleared
                    } else {
                        R.string.gallery_history_delete_summary
                    }
                ),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                enabled = enabled,
                tone = Tone.REVIEW,
                onClick = onClear,
                trailing = { SettingsEndIcon(SecureXIcons.Trash) }
            )
            if (health != null) {
                SettingsDivider()
                HealthDataRow(health)
            }
        }
        SettingsNote(Art.drawable.sx_solar_lock, stringResource(R.string.gallery_data_no_raw))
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
        Art.drawable.sx_solar_device,
        stringResource(R.string.gallery_health_clear),
        stringResource(
            if (!state.hasData && !state.loading && !state.failed && !state.busy) {
                R.string.settings_health_empty
            } else {
                R.string.gallery_health_clear_summary
            }
        ),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        tone = Tone.REVIEW,
        enabled = state.hasData && !state.loading && !state.busy && !state.failed,
        onClick = health.onClear,
        trailing = { SettingsEndIcon(SecureXIcons.Trash) }
    )
    if (state.loading || state.busy) {
        SettingsProgress(if (state.busy) R.string.settings_deleting else R.string.settings_loading)
    }
    if (state.failed) {
        SettingsFailure(R.string.settings_health_failed)
        SecureXPrimaryButton(stringResource(HealthR.string.health_retry), health.onRetry)
    }
}

@Composable
internal fun HistoryStatus(state: HistoryUiState, onRetry: () -> Unit) {
    if (state.loading || state.busy) {
        SettingsProgress(
            when {
                state.loading -> R.string.settings_history_loading
                state.clearing -> R.string.settings_deleting
                else -> R.string.settings_saving
            }
        )
    }
    if (state.failed) {
        SettingsFailure(
            if (state.failedWrite) R.string.history_error else R.string.settings_history_failed
        )
        SecureXPrimaryButton(stringResource(R.string.history_retry), onRetry)
    }
}
