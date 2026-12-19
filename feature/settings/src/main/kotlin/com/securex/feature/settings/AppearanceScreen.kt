package com.securex.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.Tone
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
        SettingsStatus(state, onReload)
        ThemeSegments(state.copy(themeMode = selected), onSelect)
        val known = !state.loading && state.error != SettingsError.READ_FAILED
        if (known) {
            val description = when (selected) {
                ThemeMode.SYSTEM -> R.string.appearance_system_body
                ThemeMode.LIGHT -> R.string.appearance_light_body
                ThemeMode.DARK -> R.string.appearance_dark_body
            }
            SettingsRow(
                title = stringResource(selected.labelRes),
                supporting = stringResource(description),
                tone = Tone.BRAND,
                icon = when (selected) {
                    ThemeMode.LIGHT -> SecureXIcons.Sun
                    ThemeMode.DARK -> SecureXIcons.Moon
                    ThemeMode.SYSTEM -> SecureXIcons.DevicePhone
                }
            )
        }
    }
}
