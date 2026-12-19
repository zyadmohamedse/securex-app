package com.securex.feature.permissioninspector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.health.AppInspector
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.ui.health.HealthStateController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
data class InspectorUiState(
    val report: AppInspection? = null,
    val busy: Boolean = false,
    val failed: Boolean = false,
    val newlyVisible: Set<String> = emptySet(),
    val query: String = "",
    val enabledSpecialAccessOnly: Boolean = false,
    val selectedPackage: String? = null,
    val fromGroup: Boolean = false,
    val focusedCluster: PermissionCluster? = null
)

internal fun InspectorUiState.appsWithReportedSpecialAccess() = report?.apps.orEmpty().filter {
    it.reportedEnabledSpecialAccess.isNotEmpty()
}

internal fun InspectorUiState.visibleApps(): List<InspectedApp> {
    val apps = if (enabledSpecialAccessOnly) {
        appsWithReportedSpecialAccess()
    } else {
        report?.apps.orEmpty()
    }
    return apps.filter {
        it.packageName.contains(query, ignoreCase = true) ||
            it.displayName.orEmpty().contains(query, ignoreCase = true)
    }
}

@HiltViewModel
class PermissionInspectorViewModel @Inject constructor(
    private val inspector: AppInspector,
    repository: HealthRepository,
    calculate: CalculateSecurityHealth,
    refreshHealth: RunSecurityHealthRefresh
) : ViewModel() {
    private val assessmentController = HealthStateController(
        scope = viewModelScope,
        snapshots = repository.snapshot,
        refreshHealth = { refreshHealth() },
        summarize = calculate::invoke,
        refreshWithProgress = { progress -> refreshHealth(progress) },
        sharedProgress = refreshHealth.progress,
        sharedFailure = refreshHealth.failed
    )
    val assessment = assessmentController.state

    /** This separate explicit action updates the saved overview; inspect() itself never saves it. */
    fun updateOverview() {
        if (!mutable.value.busy) assessmentController.refresh()
    }
    fun retryOverview() {
        if (!mutable.value.busy) assessmentController.retry()
    }
    private val mutable = MutableStateFlow(InspectorUiState(report = inspector.latest.value))
    val state = mutable.asStateFlow()
    private var previousPackages: Set<String>? = null

    init {
        viewModelScope.launch {
            inspector.latest.collect { report -> mutable.update { it.copy(report = report) } }
        }
    }

    fun search(query: String) {
        mutable.update { it.copy(query = query.take(120)) }
    }
    fun filter(enabledSpecialAccessOnly: Boolean) {
        mutable.update { it.copy(enabledSpecialAccessOnly = enabledSpecialAccessOnly) }
    }
    fun select(packageName: String?) {
        mutable.update {
            it.copy(selectedPackage = packageName, focusedCluster = null, fromGroup = false)
        }
    }
    fun openGrant(name: String, cluster: PermissionCluster) {
        mutable.update {
            it.copy(selectedPackage = name, focusedCluster = cluster, fromGroup = true)
        }
    }

    fun focus(cluster: PermissionCluster?) {
        mutable.update { it.copy(focusedCluster = cluster) }
    }

    fun refresh() {
        if (mutable.value.busy || assessment.value.busy) return
        mutable.update { it.copy(busy = true, failed = false) }
        viewModelScope.launch {
            try {
                val report = withTimeoutOrNull(10_000) { inspector.inspect() }
                    ?: error("Inspection timeout")
                val packages = report.apps.map { it.packageName }.toSet()
                val newPackages = previousPackages?.let { packages - it }.orEmpty()
                previousPackages = packages
                mutable.update {
                    it.copy(
                        report = report,
                        newlyVisible = newPackages,
                        selectedPackage = it.selectedPackage?.takeIf { selected ->
                            selected in packages
                        },
                        focusedCluster = it.focusedCluster?.takeIf { focused ->
                            report.apps.firstOrNull { app -> app.packageName == it.selectedPackage }
                                ?.let { app -> focused in app.observedClusters } == true
                        }
                    )
                }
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
