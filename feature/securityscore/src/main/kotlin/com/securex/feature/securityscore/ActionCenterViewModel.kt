package com.securex.feature.securityscore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthActions
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.ui.health.HealthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ActionCenterUiState(
    val health: HealthUiState = HealthUiState(),
    val actions: HealthActions? = null
)

@HiltViewModel
class ActionCenterViewModel @Inject constructor(
    private val repository: HealthRepository,
    private val calculate: CalculateSecurityHealth,
    private val project: ProjectHealthActions
) : ViewModel() {
    private val mutable = MutableStateFlow(ActionCenterUiState())
    val state = mutable.asStateFlow()
    private var observer: Job? = null

    init {
        retry()
    }

    fun retry() {
        observer?.cancel()
        mutable.value = ActionCenterUiState()
        observer = viewModelScope.launch {
            try {
                repository.snapshot.collect { snapshot ->
                    mutable.value = ActionCenterUiState(
                        health = HealthUiState(
                            snapshot = snapshot,
                            summary = calculate(snapshot),
                            loading = false
                        ),
                        actions = snapshot?.let(project::invoke)
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.value =
                    ActionCenterUiState(health = HealthUiState(loading = false, readFailed = true))
            }
        }
    }
}
