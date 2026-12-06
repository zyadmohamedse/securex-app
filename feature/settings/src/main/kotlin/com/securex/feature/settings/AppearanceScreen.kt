package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.preferences.ThemeMode

@Composable
internal fun AppearanceRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppearanceScreen(state.themeMode, viewModel::setThemeMode, onBack, state, viewModel::reload)
}

@Composable
internal fun AppearanceScreen(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    state: SettingsUiState = SettingsUiState(loading = false),
    onReload: () -> Unit = {}
) {
    SettingsScaffold(stringResource(R.string.appearance_title), onBack) {
        if (state.error == SettingsError.WRITE_FAILED) {
            AppearanceFailure(state, onSelect)
        } else {
            SettingsStatus(state, onReload)
            SettingsSwatches()
            SettingsSectionTitle(stringResource(R.string.appearance_choose))
            Column(Modifier.selectableGroup()) {
                val known = !state.loading && state.error != SettingsError.READ_FAILED
                SettingsChoiceRow(
                    SecureXIcons.DevicePhone,
                    stringResource(ThemeMode.SYSTEM.labelRes),
                    stringResource(R.string.appearance_system_body),
                    known && selected == ThemeMode.SYSTEM,
                    state.canChange
                ) { onSelect(ThemeMode.SYSTEM) }
                SettingsDivider()
                SettingsChoiceRow(
                    SecureXIcons.Sun,
                    stringResource(ThemeMode.LIGHT.labelRes),
                    null,
                    known && selected == ThemeMode.LIGHT,
                    state.canChange
                ) { onSelect(ThemeMode.LIGHT) }
                SettingsDivider()
                SettingsChoiceRow(
                    SecureXIcons.Moon,
                    stringResource(ThemeMode.DARK.labelRes),
                    null,
                    known && selected == ThemeMode.DARK,
                    state.canChange
                ) { onSelect(ThemeMode.DARK) }
            }
        }
    }
}
