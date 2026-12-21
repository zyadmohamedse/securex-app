package com.securex.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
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
    val onOpenAssessment: () -> Unit = {},
    val onReplayIntroduction: () -> Unit = {}
)

@Composable
internal fun SettingsRoute(
    actions: SettingsActions,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshLanguage() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.historyPreference.collectAsStateWithLifecycle(
        HistoryPreference.LOADING
    )
    SettingsScreen(
        state,
        actions,
        onReload = viewModel::reload,
        onTheme = viewModel::setThemeMode,
        onLanguage = viewModel::setLanguage,
        history = history
    )
}

@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    onReload: () -> Unit = {},
    onTheme: (ThemeMode) -> Unit = {},
    onLanguage: (AppLanguage) -> Unit = {},
    history: HistoryPreference = HistoryPreference.LOADING
) {
    SettingsScaffold(stringResource(R.string.consumer_settings_title)) {
        SettingsSectionTitle(stringResource(R.string.settings_language), actions.onOpenLanguage)
        if (state.error == SettingsError.LANGUAGE_FAILED) SettingsStatus(state, onReload)
        val languages = listOf(AppLanguage.ARABIC, AppLanguage.ENGLISH)
        SettingsSegments(
            labels = languages.map { stringResource(it.labelRes) },
            selected = languages.indexOf(effectiveLanguage(state.selectedLanguage)),
            enabled = state.canChange,
            onSelect = { onLanguage(languages[it]) }
        )
        SettingsSectionTitle(stringResource(R.string.settings_appearance), actions.onOpenAppearance)
        if (state.error != SettingsError.LANGUAGE_FAILED) SettingsStatus(state, onReload)
        ThemeSegments(state, onTheme)
        SettingsSectionTitle(stringResource(R.string.settings_section_privacy))
        DataShortcuts(actions, history)
        SettingsSectionTitle(stringResource(R.string.gallery_about_section))
        SettingsHelp(actions)
    }
}

@Composable
private fun DataShortcuts(actions: SettingsActions, history: HistoryPreference) {
    val saving = stringResource(
        when (history) {
            HistoryPreference.LOADING -> R.string.gallery_history_reading
            HistoryPreference.UNAVAILABLE -> R.string.gallery_history_unavailable
            HistoryPreference.ON -> R.string.settings_saving_on
            HistoryPreference.OFF -> R.string.settings_saving_off
        }
    )
    val inline = LocalDensity.current.fontScale <= 1.3f &&
        (history == HistoryPreference.ON || history == HistoryPreference.OFF)
    Column {
        SettingsRow(
            Art.drawable.sx_solar_key,
            stringResource(R.string.capabilities_title),
            tone = Tone.CAUTION,
            onClick = actions.onOpenCapabilities
        )
        SettingsDivider()
        SettingsRow(
            Art.drawable.sx_solar_box,
            stringResource(R.string.data_title),
            tone = Tone.BRAND,
            onClick = actions.onOpenDataControls
        )
    }
    SettingsSectionTitle(stringResource(R.string.scan_history))
    Column {
        SettingsRow(
            Art.drawable.sx_solar_checklist,
            stringResource(R.string.scan_history_latest),
            supporting = stringResource(R.string.scan_history_scope),
            onClick = actions.onOpenAssessment
        )
        SettingsDivider()
        SettingsRow(
            Art.drawable.sx_solar_layers,
            stringResource(R.string.settings_fidelity_changes),
            tone = Tone.POSITIVE,
            onClick = actions.onOpenTimeline
        )
        SettingsDivider()
        SettingsRow(
            Art.drawable.sx_solar_history,
            stringResource(R.string.history_title),
            supporting = if (inline) null else saving,
            onClick = actions.onOpenHistory,
            trailing = {
                if (inline) {
                    Text(
                        saving,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecureXTheme.colors.muted
                    )
                }
                SettingsEndIcon(SecureXIcons.ChevronForward)
            }
        )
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
            Art.drawable.sx_solar_protection,
            stringResource(R.string.gallery_help_title),
            stringResource(R.string.gallery_help_caption),
            modifier = Modifier.clip(SecureXShapes.card)
                .background(SecureXTheme.colors.mint)
                .semantics { stateDescription = expansion },
            tone = Tone.POSITIVE,
            inset = true,
            onClick = { expanded = !expanded },
            trailing = { SettingsExpansionIcon(expanded) }
        )
        if (expanded) {
            SettingsRow(
                Art.drawable.sx_solar_lock,
                stringResource(R.string.privacy_title),
                stringResource(R.string.privacy_summary),
                onClick = actions.onOpenPrivacy
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_info,
                stringResource(R.string.about_title),
                stringResource(R.string.settings_about_body),
                onClick = actions.onOpenAbout
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_refresh,
                stringResource(R.string.consumer_replay_intro),
                tone = Tone.CAUTION,
                onClick = actions.onReplayIntroduction
            )
        }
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
