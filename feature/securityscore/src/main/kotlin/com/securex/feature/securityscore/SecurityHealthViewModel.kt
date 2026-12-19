package com.securex.feature.securityscore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.ui.health.HealthStateController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SecurityHealthViewModel @Inject constructor(
    repository: HealthRepository,
    calculate: CalculateSecurityHealth,
    refreshHealth: RunSecurityHealthRefresh
) : ViewModel() {
    private val controller = HealthStateController(
        scope = viewModelScope,
        snapshots = repository.snapshot,
        refreshHealth = { refreshHealth() },
        summarize = calculate::invoke,
        refreshWithProgress = { progress -> refreshHealth(progress) },
        sharedProgress = refreshHealth.progress,
        sharedFailure = refreshHealth.failed,
        verifySaved = refreshHealth::verify
    )
    val state = controller.state
    fun reload() = controller.retry()
    fun refresh() = controller.refresh()
    fun verify(id: com.securex.core.model.health.HealthCheckId) = controller.verify(id)
}
