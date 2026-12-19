package com.securex.feature.wifianalyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.RunRouterSecurityCheck
import com.securex.core.domain.health.RunSecureConnectionCheck
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.ui.health.HealthStateController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class NetworkWork { IDLE, LOCAL, ROUTER, HTTPS }

internal data class NetworkTestSession(
    val work: NetworkWork = NetworkWork.IDLE,
    val result: SecureConnectionResult = SecureConnectionResult.NOT_REQUESTED,
    val checkedAtMillis: Long? = null,
    val consented: Boolean = false,
    val cancelled: Boolean = false,
    val routerAuthorized: Boolean = false,
    val routerActive: RouterService? = null,
    val routerResults: List<RouterServiceCheck> = emptyList(),
    val routerCheckedAtMillis: Long? = null
) {
    val busy: Boolean get() = work != NetworkWork.IDLE
}

@HiltViewModel
class NetworkPostureViewModel @Inject constructor(
    repository: HealthRepository,
    calculate: CalculateSecurityHealth,
    refreshHealth: RunSecurityHealthRefresh,
    private val secureConnectionCheck: RunSecureConnectionCheck,
    private val routerSecurityCheck: RunRouterSecurityCheck
) : ViewModel() {
    private val controller = HealthStateController(
        scope = viewModelScope,
        snapshots = repository.snapshot,
        refreshHealth = { refreshHealth() },
        summarize = calculate::invoke,
        refreshWithProgress = { progress -> refreshHealth(progress) },
        sharedProgress = refreshHealth.progress,
        sharedFailure = refreshHealth.failed
    )
    val state = controller.state
    private val mutableSession = MutableStateFlow(NetworkTestSession())
    internal val session = mutableSession.asStateFlow()
    private var scan: Job? = null
    private var scanGeneration = 0
    fun reload() = controller.retry()

    internal fun setOnlineEnabled(enabled: Boolean) {
        if (!mutableSession.value.busy) {
            mutableSession.value =
                mutableSession.value.copy(consented = enabled)
        }
    }

    internal fun setRouterEnabled(enabled: Boolean) {
        if (!mutableSession.value.busy) {
            if (enabled) {
                routerSecurityCheck.authorizeCurrentNetwork()
            } else {
                routerSecurityCheck.revokeAuthorization()
            }
            mutableSession.value =
                mutableSession.value.copy(routerAuthorized = enabled)
        }
    }

    fun refresh(online: Boolean = false, basicOnly: Boolean = false) {
        if (state.value.loading || state.value.busy || mutableSession.value.busy) return
        val generation = ++scanGeneration
        val runOnline = online && !basicOnly
        val routerAuthorized = mutableSession.value.routerAuthorized && !basicOnly
        mutableSession.value =
            NetworkTestSession(
                work = NetworkWork.LOCAL,
                consented = runOnline,
                routerAuthorized = routerAuthorized
            )
        scan = viewModelScope.launch {
            try {
                // Same serialized health refresh and save as other pages. No second finding store.
                if (!controller.refreshAndAwait() || state.value.failed) return@launch
                if (!routerAuthorized && !runOnline) return@launch
                if (routerAuthorized) {
                    mutableSession.value =
                        mutableSession.value.copy(work = NetworkWork.ROUTER)
                }
                val routerResults = routerSecurityCheck(
                    authorized = routerAuthorized,
                    onChecking = { service ->
                        if (generation == scanGeneration) {
                            mutableSession.value = mutableSession.value.copy(routerActive = service)
                        }
                    },
                    onResult = { result ->
                        if (generation == scanGeneration) {
                            val current = mutableSession.value
                            mutableSession.value = current.copy(
                                routerResults = current.routerResults + result
                            )
                        }
                    }
                )
                ensureActive()
                mutableSession.value = mutableSession.value.copy(
                    routerResults = routerResults,
                    routerAuthorized =
                        routerAuthorized &&
                            routerResults.none { it.result == RouterServiceResult.NOT_AUTHORIZED },
                    routerActive = null,
                    routerCheckedAtMillis = if (routerResults.any {
                            it.result != RouterServiceResult.NOT_APPLICABLE &&
                                it.result != RouterServiceResult.NOT_AUTHORIZED &&
                                it.result != RouterServiceResult.NOT_REQUESTED &&
                                it.result != RouterServiceResult.NETWORK_CHANGED
                        }
                    ) {
                        System.currentTimeMillis()
                    } else {
                        null
                    }
                )
                if (runOnline) {
                    mutableSession.value =
                        mutableSession.value.copy(work = NetworkWork.HTTPS)
                }
                val result = secureConnectionCheck(consented = runOnline)
                ensureActive()
                mutableSession.value = mutableSession.value.copy(
                    work = NetworkWork.IDLE,
                    result = result,
                    checkedAtMillis = if (runOnline) System.currentTimeMillis() else null
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (generation == scanGeneration) {
                    val current = mutableSession.value
                    mutableSession.value = current.copy(
                        work = NetworkWork.IDLE,
                        result = if (current.consented &&
                            current.result == SecureConnectionResult.NOT_REQUESTED
                        ) {
                            SecureConnectionResult.UNAVAILABLE
                        } else {
                            current.result
                        },
                        routerResults = if (current.routerAuthorized) {
                            RouterService.entries.map { service ->
                                current.routerResults.firstOrNull { it.service == service }
                                    ?: RouterServiceCheck(service, RouterServiceResult.UNCONFIRMED)
                            }
                        } else {
                            current.routerResults
                        },
                        routerActive = null
                    )
                }
            } finally {
                if (generation == scanGeneration && mutableSession.value.busy) {
                    mutableSession.value = mutableSession.value.copy(work = NetworkWork.IDLE)
                }
            }
        }
    }

    internal fun cancel() {
        scanGeneration++
        scan?.cancel()
        mutableSession.value = mutableSession.value.copy(
            work = NetworkWork.IDLE,
            result = SecureConnectionResult.NOT_REQUESTED,
            checkedAtMillis = null,
            routerResults = emptyList(),
            routerActive = null,
            routerCheckedAtMillis = null,
            cancelled = true
        )
    }

    internal fun stopActiveTests() {
        if (mutableSession.value.busy) cancel()
    }

    override fun onCleared() {
        routerSecurityCheck.revokeAuthorization()
        super.onCleared()
    }
}
