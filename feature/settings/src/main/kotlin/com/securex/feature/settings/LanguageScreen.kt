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
import com.securex.core.model.preferences.AppLanguage

@Composable
internal fun LanguageRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LanguageScreen(
        selected = state.selectedLanguage,
        onSelect = viewModel::setLanguage,
        onBack = onBack,
        state = state,
        onReload = viewModel::reload
    )
}

/**
 * Language choice (design: language.png). Choosing a language makes Android redraw the app
 * in that language and direction: Arabic right-to-left, English left-to-right.
 */
@Composable
internal fun LanguageScreen(
    selected: AppLanguage?,
    onSelect: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    state: SettingsUiState = SettingsUiState(loading = false),
    onReload: () -> Unit = {}
) {
    val current = effectiveLanguage(selected)
    SettingsScaffold(
        title = stringResource(R.string.language_title),
        eyebrow = stringResource(R.string.language_eyebrow),
        subtitle = stringResource(R.string.language_subtitle),
        onBack = onBack
    ) {
        SettingsStatus(state, onReload)
        SecureXSectionTitle(stringResource(R.string.language_available))
        SecureXChoiceCard(
            icon = SecureXIcons.Globe,
            title = stringResource(R.string.settings_language_arabic),
            supporting = stringResource(R.string.language_arabic_body),
            selected = current == AppLanguage.ARABIC,
            onSelect = { onSelect(AppLanguage.ARABIC) },
            tone = Tone.POSITIVE,
            enabled = state.canChange
        )
        SecureXChoiceCard(
            icon = SecureXIcons.Globe,
            title = stringResource(R.string.settings_language_english),
            supporting = stringResource(R.string.language_english_body),
            selected = current == AppLanguage.ENGLISH,
            onSelect = { onSelect(AppLanguage.ENGLISH) },
            tone = Tone.INFO,
            enabled = state.canChange
        )
        SecureXNote(
            icon = SecureXIcons.Info,
            title = stringResource(R.string.language_note_title),
            body = stringResource(R.string.language_note_body),
            tone = Tone.INFO
        )
        SecureXPrimaryButton(stringResource(R.string.settings_back_to_settings), onClick = onBack)
    }
}

@Preview(locale = "ar")
@Composable
private fun LanguageScreenPreview() {
    SecureXTheme { LanguageScreen(AppLanguage.ARABIC, {}, {}) }
}
