package com.securex.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.RunSecurityHealthRefresh
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class HealthDataState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val failed: Boolean = false,
    val hasData: Boolean = false,
    val confirm: Boolean = false
)

@HiltViewModel
internal class HealthDataViewModel @Inject constructor(
    private val repository: HealthRepository,
    private val refresh: RunSecurityHealthRefresh
) : ViewModel() {
    private val mutable = MutableStateFlow(HealthDataState())
    val state = mutable.asStateFlow()
    private var observer: Job? = null
    init {
        retry()
    }
    fun retry() {
        if (mutable.value.busy) return
        observer?.cancel()
        mutable.update { it.copy(loading = true, failed = false, confirm = false) }
        observer = viewModelScope.launch {
            try {
                repository.snapshot.collect { snapshot ->
                    mutable.update {
                        it.copy(
                            loading = false,
                            hasData = snapshot != null,
                            confirm = it.confirm && snapshot != null
                        )
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(loading = false, failed = true, confirm = false) }
            }
        }
    }
    fun requestClear() {
        val current = mutable.value
        if (!current.loading && !current.busy && !current.failed && current.hasData) {
            mutable.update { it.copy(confirm = true) }
        }
    }
    fun cancelClear() {
        mutable.update { it.copy(confirm = false) }
    }
    fun confirmClear() {
        val current = mutable.value
        if (!current.confirm || current.busy || current.loading || current.failed ||
            !current.hasData
        ) {
            return
        }
        mutable.update { it.copy(confirm = false, busy = true) }
        viewModelScope.launch {
            try {
                refresh.clearSavedResults()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(failed = true) }
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }
}
