package com.securex.feature.wifianalyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.network.DnsDiagnostics
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class DnsDiagnosticsUiState(
    val facts: ResolverNetworkFacts = ResolverNetworkFacts(),
    val loading: Boolean = true,
    val running: Boolean = false,
    val observation: ResolverObservation? = null
)

@HiltViewModel
internal class DnsDiagnosticsViewModel @Inject constructor(
    private val diagnostics: DnsDiagnostics
) : ViewModel() {
    private val mutableState = MutableStateFlow(DnsDiagnosticsUiState())
    val state = mutableState.asStateFlow()
    private var task: Job? = null
    private var refresh: Job? = null

    fun refresh() {
        task?.cancel()
        refresh?.cancel()
        mutableState.value = DnsDiagnosticsUiState()
        refresh = viewModelScope.launch {
            val facts = readFacts()
            mutableState.update { it.copy(facts = facts, loading = false) }
        }
    }

    fun test() {
        if (state.value.loading || !state.value.facts.canTest || task?.isActive == true) return
        mutableState.update { it.copy(running = true, observation = null) }
        task = viewModelScope.launch {
            val result = diagnosticRead(ResolverObservation(ResolverOutcome.UNAVAILABLE)) {
                diagnostics.test()
            }
            val facts = readFacts()
            mutableState.update { it.copy(running = false, observation = result, facts = facts) }
        }
    }

    fun cancel() {
        task?.cancel()
        refresh?.cancel()
        mutableState.update { it.copy(loading = false, running = false, observation = null) }
    }

    private suspend fun readFacts() = diagnosticRead(ResolverNetworkFacts()) {
        diagnostics.readFacts()
    }
}
