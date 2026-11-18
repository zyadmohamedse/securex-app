package com.securex.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Remembers that the first-run introduction was completed, so it is shown only once. */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val state = MutableStateFlow(OnboardingUiState())
    val uiState = state.asStateFlow()

    /** Saves the flag first, then calls [onSaved] (which navigates to Home). */
    fun completeOnboarding(onSaved: () -> Unit) {
        if (state.value.busy || state.value.completed) return
        state.value = OnboardingUiState(busy = true)
        viewModelScope.launch {
            try {
                preferencesRepository.setOnboardingCompleted(true)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                state.value = OnboardingUiState(failed = true)
                return@launch
            } finally {
                state.update { it.copy(busy = false) }
            }
            state.value = OnboardingUiState(completed = true)
            onSaved()
        }
    }
}

data class OnboardingUiState(
    val busy: Boolean = false,
    val failed: Boolean = false,
    val completed: Boolean = false
)
