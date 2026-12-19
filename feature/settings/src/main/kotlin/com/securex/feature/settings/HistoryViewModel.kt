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
    val confirmClear: Boolean = false,
    val failedWrite: Boolean = false,
    val clearing: Boolean = false,
    val cleared: Boolean = false
) {
    val canEdit: Boolean get() = !loading && !busy && !failed
    val consentKnown: Boolean get() = !loading && (!failed || failedWrite)
}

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
        if (state.value.busy) return
        observer?.cancel()
        state.value = HistoryUiState()
        observer = viewModelScope.launch {
            try {
                combine(repository.entries, repository.enabled) { entries, enabled ->
                    entries to enabled
                }
                    .collect { (entries, enabled) ->
                        state.update {
                            it.copy(
                                entries = entries,
                                enabled = enabled,
                                loading = false,
                                cleared = it.cleared && entries.isEmpty()
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                state.value = HistoryUiState(loading = false, failed = true)
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        if (state.value.confirmClear || state.value.enabled == enabled) return
        mutate { repository.setEnabled(enabled) }
    }

    fun requestClear() {
        if (state.value.canEdit) state.update { it.copy(confirmClear = true) }
    }
    fun cancelClear() {
        state.update { it.copy(confirmClear = false) }
    }
    fun confirmClear() {
        if (!state.value.confirmClear || !state.value.canEdit) return
        mutate(clearing = true) { repository.clear() }
    }

    private fun mutate(clearing: Boolean = false, action: suspend () -> Unit) {
        if (!state.value.canEdit) return
        state.update {
            it.copy(busy = true, confirmClear = false, clearing = clearing, cleared = false)
        }
        viewModelScope.launch {
            try {
                action()
                if (clearing) state.update { it.copy(cleared = !it.failed) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                state.update {
                    if (it.failed) it else it.copy(failed = true, failedWrite = true)
                }
            } finally {
                state.update { it.copy(busy = false, clearing = false) }
            }
        }
    }
}
