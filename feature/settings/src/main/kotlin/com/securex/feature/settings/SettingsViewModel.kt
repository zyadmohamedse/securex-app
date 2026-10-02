package com.securex.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.preferences.AppLanguageController
import com.securex.core.domain.preferences.UserPreferencesRepository
import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What the Settings screens show. [selectedLanguage] is null when the app follows the device. */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedLanguage: AppLanguage? = null,
)

/**
 * Shared by the Settings, Language and Appearance screens. It only reads and writes
 * preferences through domain ports; it does not know about DataStore or AppCompat.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val languageController: AppLanguageController,
) : ViewModel() {

    private val selectedLanguage = MutableStateFlow(languageController.selectedLanguage())

    val uiState: StateFlow<SettingsUiState> =
        combine(preferencesRepository.preferences, selectedLanguage) { prefs, language ->
            SettingsUiState(themeMode = prefs.themeMode, selectedLanguage = language)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(selectedLanguage = selectedLanguage.value),
        )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        selectedLanguage.value = language
        languageController.setLanguage(language) // Android redraws the app in the new language.
    }
}
