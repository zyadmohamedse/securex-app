package com.securex.feature.settings

import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import com.securex.core.testing.FakeAppLanguageController
import com.securex.core.testing.FakeUrlHistoryRepository
import com.securex.core.testing.FakeUserPreferencesRepository
import com.securex.core.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakeUserPreferencesRepository()
    private val language = FakeAppLanguageController()

    // Created on first use inside a test, i.e. AFTER MainDispatcherRule has replaced the main
    // dispatcher. Creating it as a plain property would run its coroutines on the wrong dispatcher.
    private val viewModel by lazy {
        SettingsViewModel(preferences, language, FakeUrlHistoryRepository())
    }

    @Test
    fun `choosing dark mode is saved and shown`() = runTest(mainDispatcherRule.testDispatcher) {
        backgroundScope.launch { viewModel.uiState.collect {} } // keep the state flow active
        runCurrent()
        viewModel.setThemeMode(ThemeMode.DARK)
        advanceUntilIdle()

        assertEquals(ThemeMode.DARK, preferences.preferences.first().themeMode)
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
    }

    @Test
    fun `choosing a language applies it and updates the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()
            viewModel.setLanguage(AppLanguage.ENGLISH)
            advanceUntilIdle()

            assertEquals(AppLanguage.ENGLISH, language.selectedLanguage())
            assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.selectedLanguage)
        }

    @Test
    fun `follows the device language when nothing was chosen`() {
        assertEquals(null, viewModel.uiState.value.selectedLanguage)
    }

    @Test fun appearanceWriteFailurePreservesSelectionAndCanRetry() = runTest {
        val viewModel = viewModel
        runCurrent()
        preferences.writeFailure = IOException("test")
        viewModel.setThemeMode(ThemeMode.DARK)
        runCurrent()
        assertEquals(SettingsError.WRITE_FAILED, viewModel.uiState.value.error)
        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)
        preferences.writeFailure = null
        viewModel.setThemeMode(ThemeMode.DARK)
        runCurrent()
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertEquals(null, viewModel.uiState.value.error)
    }

    @Test fun `read failure is recoverable and does not allow a preference write`() = runTest {
        preferences.readFailure = IOException("test")
        val viewModel = viewModel
        runCurrent()
        assertEquals(SettingsError.READ_FAILED, viewModel.uiState.value.error)
        viewModel.setThemeMode(ThemeMode.DARK)
        preferences.readFailure = null
        viewModel.reload()
        runCurrent()
        assertEquals(null, viewModel.uiState.value.error)
        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)
    }

    @Test fun `language failure does not claim the new language was applied`() = runTest {
        val viewModel = viewModel
        runCurrent()
        language.failure = IllegalStateException("test")
        viewModel.setLanguage(AppLanguage.ENGLISH)
        assertEquals(SettingsError.LANGUAGE_FAILED, viewModel.uiState.value.error)
        assertEquals(null, viewModel.uiState.value.selectedLanguage)
    }

    @Test fun returningFromNestedLanguageChoiceReflectsTheAppliedLocale() = runTest {
        val vm = viewModel
        runCurrent()
        vm.setLanguage(AppLanguage.ARABIC)
        language.setLanguage(AppLanguage.ENGLISH)
        vm.refreshLanguage()
        assertEquals(AppLanguage.ENGLISH, vm.uiState.value.selectedLanguage)
    }

    @Test fun busyThemeWriteRejectsASecondChoice() = runTest {
        val vm = viewModel
        runCurrent()
        vm.setThemeMode(ThemeMode.DARK)
        vm.setThemeMode(ThemeMode.LIGHT)
        runCurrent()
        assertEquals(ThemeMode.DARK, vm.uiState.value.themeMode)
    }
}
