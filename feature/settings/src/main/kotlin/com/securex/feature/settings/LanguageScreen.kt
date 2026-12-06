package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.model.preferences.AppLanguage

@Composable
internal fun LanguageRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LanguageScreen(state.selectedLanguage, viewModel::setLanguage, onBack, state, viewModel::reload)
}

@Composable
internal fun LanguageScreen(
    selected: AppLanguage?,
    onSelect: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    state: SettingsUiState = SettingsUiState(loading = false),
    onReload: () -> Unit = {}
) {
    val current = effectiveLanguage(selected)
    SettingsScaffold(stringResource(R.string.language_title), onBack) {
        SettingsStatus(state, onReload)
        SettingsFeature(
            stringResource(current.labelRes),
            stringResource(R.string.gallery_current_language),
            R.drawable.settings_ic_language
        )
        Column(Modifier.selectableGroup()) {
            SettingsChoiceRow(
                R.drawable.settings_ic_language,
                stringResource(AppLanguage.ARABIC.labelRes),
                stringResource(R.string.language_arabic_body),
                current == AppLanguage.ARABIC,
                state.canChange
            ) { onSelect(AppLanguage.ARABIC) }
            SettingsDivider()
            SettingsChoiceRow(
                R.drawable.settings_ic_language,
                stringResource(AppLanguage.ENGLISH.labelRes),
                stringResource(R.string.language_english_body),
                current == AppLanguage.ENGLISH,
                state.canChange
            ) { onSelect(AppLanguage.ENGLISH) }
        }
    }
}
