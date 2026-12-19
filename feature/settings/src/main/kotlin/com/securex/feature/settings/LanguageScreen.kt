package com.securex.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.AppLanguage

@Composable
internal fun LanguageRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshLanguage() }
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
        LanguageSpecimen(current)
        Column(Modifier.selectableGroup()) {
            SettingsChoiceRow(
                Art.drawable.sx_solar_globe,
                stringResource(AppLanguage.ARABIC.labelRes),
                stringResource(R.string.language_arabic_body),
                current == AppLanguage.ARABIC,
                state.canChange
            ) { onSelect(AppLanguage.ARABIC) }
            SettingsDivider()
            SettingsChoiceRow(
                Art.drawable.sx_solar_globe,
                stringResource(AppLanguage.ENGLISH.labelRes),
                stringResource(R.string.language_english_body),
                current == AppLanguage.ENGLISH,
                state.canChange
            ) { onSelect(AppLanguage.ENGLISH) }
        }
        SettingsNote(Art.drawable.sx_solar_info, stringResource(R.string.language_note_body))
    }
}

@Composable
private fun LanguageSpecimen(current: AppLanguage) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().background(colors.sky, SecureXShapes.card).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                stringResource(current.labelRes),
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink
            )
            Text(
                stringResource(R.string.gallery_current_language),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.blueText
            )
        }
        Text(
            stringResource(
                if (current == AppLanguage.ARABIC) {
                    R.string.arabic_specimen
                } else {
                    R.string.english_specimen
                }
            ),
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.headlineLarge,
            color = colors.blueText
        )
    }
}
