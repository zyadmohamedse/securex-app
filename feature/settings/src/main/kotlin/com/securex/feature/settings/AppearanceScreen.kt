package com.securex.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXChoiceCard
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.ThemeMode

@Composable
internal fun AppearanceRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppearanceScreen(
        selected = state.themeMode,
        onSelect = viewModel::setThemeMode,
        onBack = onBack,
        state = state,
        onReload = viewModel::reload
    )
}

/** Appearance choice (design: appearance.png). The whole app recolors immediately. */
@Composable
internal fun AppearanceScreen(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    state: SettingsUiState = SettingsUiState(loading = false),
    onReload: () -> Unit = {}
) {
    SettingsScaffold(
        title = stringResource(R.string.appearance_title),
        eyebrow = stringResource(R.string.appearance_eyebrow),
        subtitle = stringResource(R.string.appearance_subtitle),
        onBack = onBack
    ) {
        SettingsStatus(state, onReload)
        SecureXSectionTitle(stringResource(R.string.appearance_choose))
        ThemeOption(
            ThemeMode.SYSTEM,
            SecureXIcons.Settings,
            R.string.appearance_system_body,
            Tone.NEUTRAL,
            selected,
            onSelect,
            state.canChange
        )
        ThemeOption(
            ThemeMode.LIGHT,
            SecureXIcons.Sun,
            R.string.appearance_light_body,
            Tone.NEUTRAL,
            selected,
            onSelect,
            state.canChange
        )
        ThemeOption(
            ThemeMode.DARK,
            SecureXIcons.Moon,
            R.string.appearance_dark_body,
            Tone.NEUTRAL,
            selected,
            onSelect,
            state.canChange
        )
        SecureXNote(
            icon = SecureXIcons.Eye,
            title = stringResource(R.string.appearance_accessibility_title),
            body = stringResource(R.string.appearance_accessibility_body),
            tone = Tone.INFO
        )
        SecureXPrimaryButton(stringResource(R.string.settings_back_to_settings), onClick = onBack)
    }
}

@Composable
private fun ThemeOption(
    mode: ThemeMode,
    icon: Int,
    bodyRes: Int,
    tone: Tone,
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    enabled: Boolean
) {
    SecureXChoiceCard(
        icon = icon,
        title = stringResource(mode.labelRes),
        supporting = stringResource(bodyRes),
        selected = mode == selected,
        onSelect = { onSelect(mode) },
        tone = tone,
        enabled = enabled
    )
}

@Preview(locale = "ar")
@Composable
private fun AppearanceScreenPreview() {
    SecureXTheme(darkTheme = true) { AppearanceScreen(ThemeMode.DARK, {}, {}) }
}
