package com.securex.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.preferences.AppLanguageController
import com.securex.core.domain.preferences.UserPreferencesRepository
import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the Settings screens show. [selectedLanguage] is null when the app follows the device. */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedLanguage: AppLanguage? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val error: SettingsError? = null
) {
    val canChange: Boolean get() = !loading && !busy && error != SettingsError.READ_FAILED
}

enum class SettingsError { READ_FAILED, WRITE_FAILED, LANGUAGE_FAILED }

/**
 * Shared by the Settings, Language and Appearance screens. It only reads and writes
 * preferences through domain ports; it does not know about DataStore or AppCompat.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val languageController: AppLanguageController
) : ViewModel() {

    private val state =
        MutableStateFlow(SettingsUiState(selectedLanguage = languageController.selectedLanguage()))
    val uiState: StateFlow<SettingsUiState> = state.asStateFlow()
    private var observer: Job? = null

    init {
        reload()
    }

    fun reload() {
        observer?.cancel()
        state.update { it.copy(loading = true, error = null) }
        observer = viewModelScope.launch {
            try {
                preferencesRepository.preferences.collect { preferences ->
                    state.update { it.copy(themeMode = preferences.themeMode, loading = false) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                state.update { it.copy(loading = false, error = SettingsError.READ_FAILED) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        if (!state.value.canChange) return
        state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                preferencesRepository.setThemeMode(mode)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                state.update { it.copy(error = SettingsError.WRITE_FAILED) }
            } finally {
                state.update { it.copy(busy = false) }
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        if (!state.value.canChange) return
        try {
            languageController.setLanguage(language) // Android redraws the app in the new language.
            state.update { it.copy(selectedLanguage = language, error = null) }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            state.update { it.copy(error = SettingsError.LANGUAGE_FAILED) }
        }
    }
}
