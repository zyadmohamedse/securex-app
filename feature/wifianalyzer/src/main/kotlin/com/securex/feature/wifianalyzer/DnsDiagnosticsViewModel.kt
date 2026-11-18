package com.securex.feature.wifianalyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.network.DnsDiagnostics
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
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
        refresh?.cancel()
        mutableState.update { it.copy(loading = true, observation = null) }
        refresh = viewModelScope.launch {
            val facts = diagnostics.readFacts()
            mutableState.update { it.copy(facts = facts, loading = false) }
        }
    }

    fun test() {
        if (!state.value.facts.canTest || task?.isActive == true) return
        mutableState.update { it.copy(running = true, observation = null) }
        task = viewModelScope.launch {
            val result = diagnostics.test()
            val facts = diagnostics.readFacts()
            mutableState.update { it.copy(running = false, observation = result, facts = facts) }
        }
    }

    fun cancel() {
        task?.cancel()
        refresh?.cancel()
        mutableState.update { it.copy(running = false, observation = null) }
    }
}
