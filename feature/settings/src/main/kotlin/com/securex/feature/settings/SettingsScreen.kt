package com.securex.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
    val onOpenPrivacy: () -> Unit = {},
    val onOpenActions: () -> Unit = {},
    val onReplayIntroduction: () -> Unit = {}
)

@Composable
internal fun SettingsRoute(
    actions: SettingsActions,
    onBack: (() -> Unit)? = null,
    reviewContent: @Composable () -> Unit = {},
    timelineContent: @Composable () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state,
        actions,
        onReload = viewModel::reload,
        onBack = onBack,
        onTheme = viewModel::setThemeMode,
        onLanguage = viewModel::setLanguage,
        reviewContent = reviewContent,
        timelineContent = timelineContent,
        dataContent = { DataControlsRoute(onBack = {}) },
        historyContent = { HistoryRoute(onBack = {}) }
    )
}

/** The Settings tab (design: settings.png). */
@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    onReload: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onTheme: (ThemeMode) -> Unit = {},
    onLanguage: (AppLanguage) -> Unit = {},
    reviewContent: @Composable () -> Unit = {},
    dataContent: @Composable () -> Unit = {},
    historyContent: @Composable () -> Unit = {},
    timelineContent: @Composable () -> Unit = {}
) {
    SettingsScaffold(
        title = stringResource(R.string.consumer_settings_title),
        eyebrow = stringResource(R.string.settings_eyebrow),
        subtitle = stringResource(R.string.settings_subtitle),
        onBack = onBack
    ) {
        SettingsStatus(state, onReload)
        com.securex.core.designsystem.component.SecureXCard {
            androidx.compose.material3.Text(
                stringResource(R.string.settings_fidelity_appearance),
                style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                color = SecureXTheme.colors.ink
            )
            androidx.compose.material3.Text(
                stringResource(R.string.settings_fidelity_change_here),
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
            com.securex.core.designsystem.component.SecureXSegments(
                listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM).map { mode ->
                    com.securex.core.designsystem.component.SecureXSegment(
                        stringResource(
                            if (mode ==
                                ThemeMode.SYSTEM
                            ) {
                                R.string.consumer_system
                            } else {
                                mode.labelRes
                            }
                        ),
                        when (mode) {
                            ThemeMode.LIGHT -> SecureXIcons.Sun
                            ThemeMode.DARK -> SecureXIcons.Moon
                            ThemeMode.SYSTEM -> SecureXIcons.DevicePhone
                        }
                    )
                },
                listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM).indexOf(state.themeMode),
                { onTheme(listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)[it]) },
                enabled = state.canChange
            )
            androidx.compose.material3.HorizontalDivider(color = SecureXTheme.colors.line)
            SettingsLanguageRow {
                com.securex.core.designsystem.component.SecureXSegments(
                    listOf(
                        com.securex.core.designsystem.component.SecureXSegment(
                            stringResource(R.string.settings_language_arabic)
                        ),
                        com.securex.core.designsystem.component.SecureXSegment(
                            stringResource(R.string.settings_language_english)
                        )
                    ),
                    if (effectiveLanguage(state.selectedLanguage) == AppLanguage.ARABIC) 0 else 1,
                    { onLanguage(if (it == 0) AppLanguage.ARABIC else AppLanguage.ENGLISH) },
                    enabled = state.canChange
                )
            }
        }
        InlineSettingsSection(
            stringResource(R.string.settings_section_privacy),
            icon = SecureXIcons.Database
        ) {
            dataContent()
            InlineSettingsSection(
                stringResource(R.string.settings_history),
                icon = SecureXIcons.Clock
            ) {
                historyContent()
            }
        }
        InlineSettingsSection(
            stringResource(R.string.settings_fidelity_changes),
            icon = SecureXIcons.Clock
        ) {
            timelineContent()
        }
        InlineSettingsSection(stringResource(R.string.consumer_help)) {
            SecureXNavRow(
                SecureXIcons.Book,
                stringResource(R.string.consumer_replay_intro),
                onClick = actions.onReplayIntroduction
            )
            SecureXNavRow(
                SecureXIcons.Shield,
                stringResource(R.string.settings_capabilities),
                onClick = actions.onOpenCapabilities
            )
            SecureXNavRow(
                SecureXIcons.Info,
                stringResource(R.string.settings_about),
                onClick = actions.onOpenAbout
            )
            SecureXNavRow(
                SecureXIcons.Lock,
                stringResource(R.string.privacy_title),
                onClick = actions.onOpenPrivacy
            )
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(R.string.settings_engine_title),
                body = stringResource(R.string.settings_engine_body),
                tone = Tone.CAUTION
            )
        }
    }
}

@Composable
private fun InlineSettingsSection(
    title: String,
    icon: Int = SecureXIcons.Info,
    content: @Composable () -> Unit
) {
    var expanded by androidx.compose.runtime.saveable.rememberSaveable {
        androidx.compose.runtime.mutableStateOf(false)
    }
    com.securex.core.designsystem.component.SecureXDisclosure(
        title,
        expanded,
        { expanded = !expanded },
        stringResource(
            if (expanded) {
                com.securex.core.ui.R.string.redesign_expanded
            } else {
                com.securex.core.ui.R.string.redesign_collapsed
            }
        ),
        icon = icon
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalInlineSettings provides true) {
            content()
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

@Preview(locale = "ar")
@Composable
private fun SettingsScreenPreview() {
    SecureXTheme { SettingsScreen(SettingsUiState(), SettingsActions({}, {}, {}, {}, {}, {})) }
}

@Composable
private fun SettingsLanguageRow(content: @Composable () -> Unit) {
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    androidx.compose.foundation.layout.BoxWithConstraints {
        if (large || maxWidth < androidx.compose.ui.unit.Dp(300f)) {
            androidx.compose.foundation.layout.Column {
                androidx.compose.material3.Text(
                    stringResource(R.string.settings_language),
                    style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                    color = SecureXTheme.colors.ink
                )
                content()
            }
        } else {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.weight(1f)) {
                    androidx.compose.material3.Text(
                        stringResource(R.string.settings_language),
                        style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                        color = SecureXTheme.colors.ink
                    )
                }
                androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.weight(1.4f)) {
                    content()
                }
            }
        }
    }
}
