package com.securex.core.testing

import com.securex.core.domain.preferences.AppLanguageController
import com.securex.core.domain.preferences.UserPreferencesRepository
import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import com.securex.core.model.preferences.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

/** In-memory replacement for the DataStore repository. */
class FakeUserPreferencesRepository(initial: UserPreferences = UserPreferences()) :
    UserPreferencesRepository {
    private val state = MutableStateFlow(initial)
    var readFailure: Exception? = null
    var writeFailure: Exception? = null
    var writeDelayMillis: Long = 0
    var onboardingWrites: Int = 0
        private set

    override val preferences: Flow<UserPreferences> = flow {
        readFailure?.let { throw it }
        emitAll(state)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        delay(writeDelayMillis)
        writeFailure?.let { throw it }
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        onboardingWrites++
        delay(writeDelayMillis)
        writeFailure?.let { throw it }
        state.update { it.copy(onboardingCompleted = completed) }
    }
}

/** Records language changes instead of calling Android. */
class FakeAppLanguageController(private var selected: AppLanguage? = null) : AppLanguageController {
    var failure: Exception? = null
    override fun selectedLanguage(): AppLanguage? = selected

    override fun setLanguage(language: AppLanguage) {
        failure?.let { throw it }
        selected = language
    }
}
