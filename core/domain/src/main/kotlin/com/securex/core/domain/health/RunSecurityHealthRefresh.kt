package com.securex.core.domain.health

import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class RunSecurityHealthRefresh @Inject constructor(
    private val providers: Set<@JvmSuppressWildcards HealthCheckProvider>,
    private val repository: HealthRepository,
    private val clock: HealthClock
) {
    private val mutex = Mutex()
    private val taskLock = Any()
    private var inFlight: CompletableDeferred<HealthSnapshot?>? = null
    private val mutableProgress = MutableStateFlow<HealthRefreshProgress?>(null)
    val progress = mutableProgress.asStateFlow()
    private val mutableFailed = MutableStateFlow(false)

    /** Failure of the latest explicit attempt, not a health verdict or stored finding. */
    val failed = mutableFailed.asStateFlow()

    init {
        require(providers.all { it.checkIds.isNotEmpty() })
        val ids = providers.flatMap { it.checkIds }
        require(ids.distinct().size == ids.size) { "Health check ownership must be unique" }
    }

    suspend fun clearSavedResults() = mutex.withLock { repository.clear() }

    suspend operator fun invoke(onProgress: (HealthRefreshProgress) -> Unit = {}): HealthSnapshot {
        // A rejected verification did no work. A joining ordinary refresh still needs a run.
        while (true) {
            run(null, onProgress)?.let { return it }
            kotlinx.coroutines.yield()
        }
    }

    /** Verification must own the run and still match the committed baseline under the save lock. */
    suspend fun verify(expected: HealthSnapshot): HealthSnapshot? = run(expected) {}

    private suspend fun run(
        expected: HealthSnapshot?,
        onProgress: (HealthRefreshProgress) -> Unit
    ): HealthSnapshot? {
        val (task, owner) = synchronized(taskLock) {
            val existing = inFlight
            if (existing != null) {
                existing to false
            } else {
                val started = CompletableDeferred<HealthSnapshot?>()
                inFlight = started
                mutableFailed.value = false
                mutableProgress.value = HealthRefreshProgress(
                    emptySet(),
                    emptyList(),
                    providers.sumOf { it.checkIds.size }
                )
                started to true
            }
        }
        if (!owner) return if (expected == null) task.await() else null
        try {
            val result = assess(expected) { next ->
                mutableProgress.value = next
                onProgress(next)
            }
            task.complete(result)
            return result
        } catch (cancelled: CancellationException) {
            task.cancel(cancelled)
            throw cancelled
        } catch (failure: Exception) {
            mutableFailed.value = true
            task.completeExceptionally(failure)
            throw failure
        } finally {
            synchronized(taskLock) {
                if (inFlight === task) {
                    mutableProgress.value = null
                    inFlight = null
                }
            }
        }
    }

    private suspend fun assess(
        expected: HealthSnapshot?,
        onProgress: (HealthRefreshProgress) -> Unit
    ): HealthSnapshot? = mutex.withLock {
        val completed = mutableListOf<HealthCheck>()
        val total = providers.sumOf { it.checkIds.size }
        val previous = repository.snapshot.first()
        if (expected != null && previous != expected) return@withLock null
        val now = clock.nowMillis()
        val checks = providers.sortedBy {
            it.checkIds.minOf { id -> id.ordinal }
        }.flatMap { provider ->
            onProgress(HealthRefreshProgress(provider.checkIds, completed.toList(), total))
            val observed = try {
                withTimeoutOrNull(5_000) { provider.assess() }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            val byId = observed.orEmpty().filter {
                it.id in provider.checkIds
            }.groupBy { it.id }
            provider.checkIds.map { id ->
                // Conflicting observations cannot confirm a pass or clear a finding.
                val check = byId[id]?.singleOrNull()
                    ?.normalizedForAssessment()?.asCurrentEvidence()
                when {
                    check == null -> HealthCheck(
                        id = id,
                        availability = CapabilityAvailability.UNAVAILABLE,
                        outcome = CheckOutcome.NOT_ASSESSED,
                        observation = HealthObservation.READ_ERROR
                    )

                    else -> check
                }
            }.also { batch ->
                completed.addAll(batch)
                onProgress(HealthRefreshProgress(emptySet(), completed.toList(), total))
            }
        }
        val byId = checks.associateBy { it.id }
        val current = checks.filter {
            it.outcome == CheckOutcome.FAIL ||
                it.outcome == CheckOutcome.WARNING
        }
            .map { check ->
                SecurityIssue(
                    id = check.id.name,
                    domain = check.id.domain,
                    severity = if (check.outcome ==
                        CheckOutcome.FAIL
                    ) {
                        Severity.HIGH
                    } else {
                        Severity.LOW
                    },
                    evidence = emptyList(), // See the linked typed HealthCheck.
                    status = IssueStatus.OPEN,
                    checkId = check.id,
                    observedAtMillis = now,
                    action = when (check.id) {
                        HealthCheckId.SECURE_LOCK, HealthCheckId.STORAGE_ENCRYPTION ->
                            HealthAction.SECURITY_SETTINGS

                        HealthCheckId.DEVELOPER_OPTIONS, HealthCheckId.USB_DEBUGGING -> {
                            HealthAction.DEVELOPER_SETTINGS
                        }

                        HealthCheckId.WIFI_SECURITY, HealthCheckId.CAPTIVE_PORTAL,
                        HealthCheckId.VALIDATED_CONNECTIVITY -> HealthAction.NETWORK_SETTINGS

                        else -> HealthAction.SYSTEM_SETTINGS
                    }
                )
            }
        // A failed/skipped read cannot resolve an earlier finding. A fresh PASS can.
        val retained = previous?.issues.orEmpty().filter { old ->
            old.status == IssueStatus.OPEN && current.none { it.id == old.id } &&
                byId[old.checkId]?.outcome != CheckOutcome.PASS
        }
        val result = HealthSnapshot(
            checkedAtMillis = now,
            policyVersion = POLICY_VERSION,
            checks = checks.distinctBy { it.id },
            issues = current + retained
        )
        onProgress(HealthRefreshProgress(emptySet(), completed.toList(), total, saving = true))
        repository.replace(result)
        result
    }

    companion object {
        const val POLICY_VERSION = "health-coverage-6"
    }
}
