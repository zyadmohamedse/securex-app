package com.securex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.preferences.UserPreferencesRepository
import com.securex.core.model.preferences.UserPreferences
import com.securex.share.SharedAnalysisInput
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** App-wide state needed before the first screen can be drawn. */
sealed interface MainUiState {
    /** Preferences are still being read from disk: keep the splash screen visible. */
    data object Loading : MainUiState

    /** Stored settings are unavailable; never infer onboarding or consent from a failure. */
    data object Failed : MainUiState

    data class Ready(val preferences: UserPreferences) : MainUiState
}

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val pendingShare = MutableStateFlow<SharedAnalysisInput?>(null)
    val sharedInput = pendingShare.asStateFlow()
    fun enqueueShare(input: SharedAnalysisInput) {
        pendingShare.value = input
    }
    fun consumeShare() {
        pendingShare.value = null
    }

    private val state = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = state.asStateFlow()
    private var preferencesJob: Job? = null

    init {
        retryPreferences()
    }

    fun retryPreferences() {
        preferencesJob?.cancel()
        state.value = MainUiState.Loading
        preferencesJob = viewModelScope.launch {
            try {
                preferencesRepository.preferences.collect { state.value = MainUiState.Ready(it) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                state.value = MainUiState.Failed
            }
        }
    }
}
