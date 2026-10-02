package com.securex.feature.settings

import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import com.securex.core.testing.FakeAppLanguageController
import com.securex.core.testing.FakeUserPreferencesRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakeUserPreferencesRepository()
    private val language = FakeAppLanguageController()

    // Created on first use inside a test, i.e. AFTER MainDispatcherRule has replaced the main
    // dispatcher. Creating it as a plain property would run its coroutines on the wrong dispatcher.
    private val viewModel by lazy { SettingsViewModel(preferences, language) }

    @Test
    fun `choosing dark mode is saved and shown`() = runTest(mainDispatcherRule.testDispatcher) {
        backgroundScope.launch { viewModel.uiState.collect {} } // keep the state flow active
        viewModel.setThemeMode(ThemeMode.DARK)
        advanceUntilIdle()

        assertEquals(ThemeMode.DARK, preferences.preferences.first().themeMode)
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
    }

    @Test
    fun `choosing a language applies it and updates the state`() = runTest(mainDispatcherRule.testDispatcher) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.setLanguage(AppLanguage.ENGLISH)
        advanceUntilIdle()

        assertEquals(AppLanguage.ENGLISH, language.selectedLanguage())
        assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.selectedLanguage)
    }

    @Test
    fun `follows the device language when nothing was chosen`() {
        assertEquals(null, viewModel.uiState.value.selectedLanguage)
    }
}
