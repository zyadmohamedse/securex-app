package com.securex.core.domain.preferences

import com.securex.core.model.preferences.ThemeMode
import com.securex.core.model.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * PORT: where user preferences come from. Implemented with DataStore in core:data.
 *
 * Exposed as a Flow: the single source of truth that every screen observes, so a change made
 * on the Appearance screen updates the whole app immediately.
 */
interface UserPreferencesRepository {
    /** Read failures propagate to a recoverable UI state; never reset consent on corruption. */
    val preferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setOnboardingCompleted(completed: Boolean)
}
