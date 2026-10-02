package com.securex.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode

/** Callbacks for every Settings destination, wired in navigation/SettingsNavigation.kt. */
internal data class SettingsActions(
    val onOpenLanguage: () -> Unit,
    val onOpenAppearance: () -> Unit,
    val onOpenHistory: () -> Unit,
    val onOpenDataControls: () -> Unit,
    val onOpenCapabilities: () -> Unit,
    val onOpenAbout: () -> Unit,
)

@Composable
internal fun SettingsRoute(actions: SettingsActions, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(state, actions)
}

/** The Settings tab (design: settings.png). */
@Composable
internal fun SettingsScreen(state: SettingsUiState, actions: SettingsActions) {
    SettingsScaffold(
        title = stringResource(R.string.settings_title),
        eyebrow = stringResource(R.string.settings_eyebrow),
        subtitle = stringResource(R.string.settings_subtitle),
    ) {
        SecureXSectionTitle(stringResource(R.string.settings_section_appearance))
        SecureXListGroup {
            SecureXNavRow(
                SecureXIcons.Globe,
                stringResource(R.string.settings_language),
                supporting = stringResource(effectiveLanguage(state.selectedLanguage).labelRes),
                tone = Tone.POSITIVE,
                onClick = actions.onOpenLanguage,
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Moon,
                stringResource(R.string.settings_appearance),
                supporting = stringResource(state.themeMode.labelRes),
                tone = Tone.NEUTRAL,
                onClick = actions.onOpenAppearance,
            )
        }

        SecureXSectionTitle(stringResource(R.string.settings_section_privacy))
        SecureXListGroup {
            SecureXNavRow(SecureXIcons.Clock, stringResource(R.string.settings_history), supporting = stringResource(R.string.settings_history_body), tone = Tone.CAUTION, onClick = actions.onOpenHistory)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Trash, stringResource(R.string.settings_data_controls), supporting = stringResource(R.string.settings_data_controls_body), tone = Tone.INFO, onClick = actions.onOpenDataControls)
        }

        SecureXSectionTitle(stringResource(R.string.settings_section_about))
        SecureXListGroup {
            SecureXNavRow(SecureXIcons.Shield, stringResource(R.string.settings_capabilities), supporting = stringResource(R.string.settings_capabilities_body), tone = Tone.POSITIVE, onClick = actions.onOpenCapabilities)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Info, stringResource(R.string.settings_about), supporting = stringResource(R.string.settings_about_body), tone = Tone.NEUTRAL, onClick = actions.onOpenAbout)
        }

        SecureXNote(
            icon = SecureXIcons.Alert,
            title = stringResource(R.string.settings_engine_title),
            body = stringResource(R.string.settings_engine_body),
            tone = Tone.CAUTION,
        )
        SecureXNote(
            icon = SecureXIcons.Lock,
            title = stringResource(R.string.settings_offline_title),
            body = stringResource(R.string.settings_offline_body),
            tone = Tone.POSITIVE,
        )
    }
}

internal val AppLanguage.labelRes: Int
    get() = when (this) {
        AppLanguage.ARABIC -> R.string.settings_language_arabic
        AppLanguage.ENGLISH -> R.string.settings_language_english
    }

internal val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }

@Preview(locale = "ar")
@Composable
private fun SettingsScreenPreview() {
    SecureXTheme { SettingsScreen(SettingsUiState(), SettingsActions({}, {}, {}, {}, {}, {})) }
}
