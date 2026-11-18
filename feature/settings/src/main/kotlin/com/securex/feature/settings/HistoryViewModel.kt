package com.securex.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.model.UrlHistoryEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val entries: List<UrlHistoryEntry> = emptyList(),
    val enabled: Boolean = false,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val failed: Boolean = false,
    val confirmClear: Boolean = false
)

@HiltViewModel
class HistoryViewModel @Inject constructor(private val repository: UrlHistoryRepository) :
    ViewModel() {
    private val state = MutableStateFlow(HistoryUiState())
    val uiState = state.asStateFlow()
    private var observer: Job? = null
    init {
        retry()
    }

    fun retry() {
        observer?.cancel()
        state.update { it.copy(loading = true, failed = false) }
        observer = viewModelScope.launch {
            try {
                combine(repository.entries, repository.enabled) { entries, enabled ->
                    entries to
                        enabled
                }
                    .collect { (entries, enabled) ->
                        state.update {
                            it.copy(entries = entries, enabled = enabled, loading = false)
                        }
                    }
            } catch (
                e: CancellationException
            ) {
                throw e
            } catch (
                _: Exception
            ) {
                state.update { it.copy(loading = false, failed = true) }
            }
        }
    }

    fun setEnabled(enabled: Boolean) = mutate { repository.setEnabled(enabled) }
    fun requestClear() {
        if (!state.value.busy) state.update { it.copy(confirmClear = true) }
    }
    fun cancelClear() {
        state.update { it.copy(confirmClear = false) }
    }
    fun confirmClear() {
        if (!state.value.confirmClear) return
        cancelClear()
        mutate { repository.clear() }
    }

    private fun mutate(action: suspend () -> Unit) {
        if (state.value.busy || state.value.loading) return
        state.update { it.copy(busy = true, failed = false) }
        viewModelScope.launch {
            try {
                action()
            } catch (
                e: CancellationException
            ) {
                throw e
            } catch (
                _: Exception
            ) {
                state.update { it.copy(failed = true) }
            } finally {
                state.update { it.copy(busy = false) }
            }
        }
    }
}
