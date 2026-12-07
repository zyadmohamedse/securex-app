package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import com.securex.core.ui.R as UiR

internal data class SettingsActions(
    val onOpenLanguage: () -> Unit = {},
    val onOpenAppearance: () -> Unit = {},
    val onOpenHistory: () -> Unit = {},
    val onOpenDataControls: () -> Unit = {},
    val onOpenCapabilities: () -> Unit = {},
    val onOpenAbout: () -> Unit = {},
    val onOpenPrivacy: () -> Unit = {},
    val onOpenTimeline: () -> Unit = {},
    val onReplayIntroduction: () -> Unit = {}
)

@Composable
internal fun SettingsRoute(
    actions: SettingsActions,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state,
        actions,
        onReload = viewModel::reload,
        onTheme = viewModel::setThemeMode,
        onLanguage = viewModel::setLanguage
    )
}

@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    onReload: () -> Unit = {},
    onTheme: (ThemeMode) -> Unit = {},
    onLanguage: (AppLanguage) -> Unit = {}
) {
    SettingsScaffold(stringResource(R.string.consumer_settings_title)) {
        if (state.error == SettingsError.WRITE_FAILED) {
            AppearanceFailure(state, onTheme)
        } else {
            SettingsStatus(state, onReload)
            SettingsSectionTitle(stringResource(R.string.settings_language), actions.onOpenLanguage)
            val languages = listOf(AppLanguage.ARABIC, AppLanguage.ENGLISH)
            SettingsSegments(
                labels = languages.map { stringResource(it.labelRes) },
                selected = languages.indexOf(effectiveLanguage(state.selectedLanguage)),
                enabled = state.canChange,
                onSelect = { onLanguage(languages[it]) }
            )
            SettingsSectionTitle(
                stringResource(R.string.settings_appearance),
                actions.onOpenAppearance
            )
            ThemeSegments(state, onTheme)
            SettingsSectionTitle(stringResource(R.string.settings_section_privacy))
            Column {
                SettingsRow(
                    SecureXIcons.Clock,
                    stringResource(R.string.history_title),
                    onClick = actions.onOpenHistory
                )
                SettingsDivider()
                SettingsRow(
                    SecureXIcons.Database,
                    stringResource(R.string.data_title),
                    onClick = actions.onOpenDataControls
                )
                SettingsDivider()
                SettingsRow(
                    SecureXIcons.Clock,
                    stringResource(R.string.settings_fidelity_changes),
                    onClick = actions.onOpenTimeline
                )
            }
            SettingsSectionTitle(stringResource(R.string.gallery_about_section))
            SettingsHelp(actions)
        }
    }
}

@Composable
private fun SettingsHelp(actions: SettingsActions) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val expansion = stringResource(
        if (expanded) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
    )
    Column {
        SettingsRow(
            SecureXIcons.Book,
            stringResource(R.string.gallery_help_title),
            stringResource(R.string.gallery_help_caption),
            modifier = Modifier.semantics { stateDescription = expansion },
            onClick = { expanded = !expanded },
            trailing = {
                SettingsEndIcon(
                    if (expanded) SecureXIcons.ChevronForward else SecureXIcons.ChevronDown
                )
            }
        )
        if (expanded) {
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Shield,
                stringResource(R.string.capabilities_title),
                onClick = actions.onOpenCapabilities
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Info,
                stringResource(R.string.about_title),
                onClick = actions.onOpenAbout
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Lock,
                stringResource(R.string.privacy_title),
                onClick = actions.onOpenPrivacy
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Book,
                stringResource(R.string.consumer_replay_intro),
                onClick = actions.onReplayIntroduction
            )
        }
    }
}

@Composable
internal fun ThemeSegments(state: SettingsUiState, onTheme: (ThemeMode) -> Unit) {
    val modes = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)
    val selection = if (state.loading || state.error == SettingsError.READ_FAILED) {
        -1
    } else {
        modes.indexOf(state.themeMode)
    }
    SettingsSegments(
        labels = modes.map { stringResource(it.labelRes) },
        selected = selection,
        enabled = state.canChange,
        onSelect = { onTheme(modes[it]) }
    )
}

@Composable
internal fun AppearanceFailure(state: SettingsUiState, onTheme: (ThemeMode) -> Unit) {
    val colors = SecureXTheme.colors
    SettingsFeature(
        stringResource(R.string.gallery_appearance_failed),
        stringResource(R.string.gallery_appearance_previous),
        SecureXIcons.SettingsGear
    )
    SettingsSwatches()
    SettingsNote(
        SecureXIcons.Info,
        stringResource(R.string.gallery_appearance_retry),
        background = colors.amberSoft,
        foreground = colors.amberText
    )
    ThemeSegments(state, onTheme)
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
