package com.securex.core.ui.health

import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthSummary
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Feature-scoped presentation only. The supplied repository remains the source of truth. */
class HealthStateController(
    private val scope: CoroutineScope,
    private val snapshots: Flow<HealthSnapshot?>,
    private val refreshHealth: suspend () -> HealthSnapshot,
    private val summarize: (HealthSnapshot?) -> HealthSummary?,
    private val refreshWithProgress: (
        suspend ((HealthRefreshProgress) -> Unit) -> HealthSnapshot
    )? = null,
    sharedProgress: Flow<HealthRefreshProgress?>? = null,
    sharedFailure: Flow<Boolean>? = null,
    private val verifySaved: (suspend (HealthSnapshot) -> HealthSnapshot?)? = null
) {
    private val mutable = MutableStateFlow(HealthUiState())
    val state = mutable.asStateFlow()
    private var observer: Job? = null
    private var localBusy = false
    private var globalProgress: HealthRefreshProgress? = null
    private var globalWriteFailed = false

    init {
        reload()
        sharedFailure?.let { failures ->
            scope.launch {
                failures.collect { failed ->
                    globalWriteFailed = failed
                    mutable.update { it.copy(writeFailed = failed) }
                }
            }
        }
        sharedProgress?.let { progress ->
            scope.launch {
                progress.collect { next ->
                    globalProgress = next
                    mutable.update {
                        it.copy(
                            busy = localBusy || next != null,
                            progress = next,
                            verification = it.verification?.takeIf { next == null || localBusy }
                        )
                    }
                }
            }
        }
    }

    fun retry() {
        if (mutable.value.loading || mutable.value.busy) return
        if (mutable.value.writeFailed) refresh() else reload()
    }

    private fun reload() {
        observer?.cancel()
        mutable.update {
            it.copy(loading = true, readFailed = false, writeFailed = globalWriteFailed)
        }
        observer = scope.launch {
            try {
                snapshots.collect { snapshot ->
                    mutable.update {
                        it.withSnapshot(snapshot).copy(loading = false)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(loading = false, readFailed = true) }
            }
        }
    }

    private fun HealthUiState.withSnapshot(saved: HealthSnapshot?) = copy(
        snapshot = saved,
        summary = summarize(saved),
        verification = verification?.takeIf { it.matches(saved) }
    )

    fun verify(id: HealthCheckId) {
        val run = verifySaved ?: return
        val current = mutable.value
        val before = current.snapshot ?: return
        val actions = current.assessment ?: return
        val issue = actions.visible.firstOrNull { it.issue.checkId == id } ?: return
        if (current.readFailed || !beginRefresh(restartObserver = false)) return
        scope.launch {
            try {
                val saved = run(before) ?: return@launch
                val prior = actions.readings.firstOrNull { it.id == id }
                val verification = HealthVerification(
                    id = id,
                    previous = prior?.takeIf { issue.reconfirmed },
                    observedAt = issue.issue.observedAtMillis,
                    saved = saved
                )
                mutable.update { state ->
                    if (state.snapshot == before || verification.matches(state.snapshot)) {
                        state.withSnapshot(saved).copy(verification = verification)
                    } else {
                        state
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(writeFailed = true) }
            } finally {
                finishRefresh()
            }
        }
    }

    fun refresh() {
        if (!beginRefresh()) return
        scope.launch { performRefresh() }
    }

    /** Lets a session-only test follow the existing committed refresh, without another write. */
    suspend fun refreshAndAwait(): Boolean {
        if (!beginRefresh()) return false
        // Keep the observer-before-writer ordering of refresh(), including read-failure recovery.
        return performRefresh(yieldBeforeRead = true)
    }

    private fun beginRefresh(restartObserver: Boolean = true): Boolean {
        if (mutable.value.loading || mutable.value.busy) return false
        localBusy = true
        mutable.update {
            it.copy(busy = true, readFailed = false, writeFailed = false, verification = null)
        }
        if (restartObserver) reload()
        return true
    }

    private suspend fun performRefresh(yieldBeforeRead: Boolean = false): Boolean {
        try {
            if (yieldBeforeRead) kotlinx.coroutines.yield()
            val snapshot = refreshWithProgress?.invoke { progress ->
                mutable.update { it.copy(progress = progress) }
            } ?: refreshHealth()
            // Save success cannot establish that the independent observer is still alive.
            mutable.update { it.withSnapshot(snapshot) }
            return true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mutable.update { it.copy(writeFailed = true) }
            return false
        } finally {
            finishRefresh()
        }
    }

    private fun finishRefresh() {
        localBusy = false
        mutable.update { it.copy(busy = globalProgress != null, progress = globalProgress) }
    }
}
