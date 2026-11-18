package com.securex.core.ui.health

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
    sharedFailure: Flow<Boolean>? = null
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
                        it.copy(busy = localBusy || next != null, progress = next)
                    }
                }
            }
        }
    }

    fun retry() {
        if (mutable.value.busy) return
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
                        it.copy(snapshot = snapshot, summary = summarize(snapshot), loading = false)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(loading = false, readFailed = true) }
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

    private fun beginRefresh(): Boolean {
        if (mutable.value.loading || mutable.value.busy) return false
        localBusy = true
        mutable.update { it.copy(busy = true, readFailed = false, writeFailed = false) }
        reload()
        return true
    }

    private suspend fun performRefresh(yieldBeforeRead: Boolean = false): Boolean {
        try {
            if (yieldBeforeRead) kotlinx.coroutines.yield()
            val snapshot = refreshWithProgress?.invoke { progress ->
                mutable.update { it.copy(progress = progress) }
            } ?: refreshHealth()
            // Save success cannot establish that the independent observer is still alive.
            mutable.update { it.copy(snapshot = snapshot, summary = summarize(snapshot)) }
            return true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mutable.update { it.copy(writeFailed = true) }
            return false
        } finally {
            localBusy = false
            mutable.update {
                it.copy(busy = globalProgress != null, progress = globalProgress)
            }
        }
    }
}
