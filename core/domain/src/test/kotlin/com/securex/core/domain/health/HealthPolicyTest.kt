package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class HealthPolicyTest {
    private val lock = HealthCheckId.SECURE_LOCK
    private fun check(outcome: CheckOutcome) = HealthCheck(
        id = lock,
        availability = CapabilityAvailability.AVAILABLE,
        outcome = outcome,
        observation = if (outcome ==
            CheckOutcome.PASS
        ) {
            HealthObservation.ENABLED
        } else {
            HealthObservation.DISABLED
        }
    )

    @Test fun noSnapshotHasNoSummary() {
        assertNull(CalculateSecurityHealth()(null))
    }

    @Test fun oldSnapshotUsesCurrentCoverageWithoutChangingRecordedTimeOrPolicy() {
        val old =
            HealthSnapshot(1234, "health-coverage-1", listOf(check(CheckOutcome.PASS)), emptyList())
        val coverage = CalculateSecurityHealth()(old)!!
        assertEquals(RunSecurityHealthRefresh.POLICY_VERSION, coverage.policyVersion)
        assertEquals(HealthCheckId.entries.size - 1, coverage.unassessed)
        assertEquals("health-coverage-1", old.policyVersion)
        assertEquals(1234L, old.checkedAtMillis)
    }

    @Test fun partialProviderFailureDoesNotEraseOtherDomain() = runTest {
        val repository = FakeHealthRepository()
        val device = FakeHealthProvider(setOf(lock)).apply { failure = IllegalStateException() }
        val network =
            FakeHealthProvider(
                setOf(HealthCheckId.WIFI_SECURITY),
                listOf(
                    HealthCheck(
                        HealthCheckId.WIFI_SECURITY,
                        CapabilityAvailability.AVAILABLE,
                        CheckOutcome.PASS,
                        observation = HealthObservation.WIFI_WPA3
                    )
                )
            )
        val result =
            RunSecurityHealthRefresh(setOf(device, network), repository, FakeHealthClock())()
        assertEquals(CheckOutcome.NOT_ASSESSED, result.checks.first { it.id == lock }.outcome)
        assertEquals(1, CalculateSecurityHealth()(result)!!.passed)
    }

    @Test fun unavailableCannotCountAsPassEvenWithInconsistentInput() {
        val snapshot = HealthSnapshot(
            1,
            "test",
            listOf(
                check(CheckOutcome.PASS)
                    .copy(availability = CapabilityAvailability.UNAVAILABLE)
            ),
            emptyList()
        )
        assertEquals(0, CalculateSecurityHealth()(snapshot)!!.passed)
    }

    @Test fun deviceFactsDoNotInventPatchThresholdOrDebuggingCompromise() {
        val checks = DeviceProtectionPolicy().evaluate(
            DeviceProtectionFacts(false, 36, 999, true, null)
        ).associateBy {
            it.id
        }
        assertEquals(CheckOutcome.FAIL, checks[lock]!!.outcome)
        assertEquals(CheckOutcome.NOT_ASSESSED, checks[HealthCheckId.PATCH_AGE]!!.outcome)
        assertEquals(CheckOutcome.WARNING, checks[HealthCheckId.DEVELOPER_OPTIONS]!!.outcome)
        assertEquals(CheckOutcome.NOT_ASSESSED, checks[HealthCheckId.USB_DEBUGGING]!!.outcome)
    }

    @Test fun missingAndInformationNeverPass() {
        val summary = CalculateSecurityHealth()(
            HealthSnapshot(1, "test", listOf(check(CheckOutcome.PASS)), emptyList())
        )!!
        assertEquals(1, summary.assessed)
        assertEquals(1, summary.passed)
        assertEquals(HealthCheckId.entries.size - 1, summary.unassessed)
    }

    @Test fun unknownCannotResolveButPassCan() = runTest {
        val repo = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(lock), listOf(check(CheckOutcome.FAIL)))
        val refresh = RunSecurityHealthRefresh(setOf(provider), repo, FakeHealthClock())
        assertEquals(1, refresh().issues.size)
        provider.failure = IllegalStateException()
        assertEquals(CheckOutcome.NOT_ASSESSED, refresh().checks.single().outcome)
        assertEquals(1, repo.saved.value!!.issues.size)
        provider.failure = null
        provider.checks = listOf(check(CheckOutcome.PASS))
        assertTrue(refresh().issues.isEmpty())
    }

    @Test fun timedOutProviderProducesUnassessed() = runTest {
        val repo = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(lock)).apply { delayMillis = 6000 }
        assertEquals(
            CheckOutcome.NOT_ASSESSED,
            RunSecurityHealthRefresh(
                setOf(provider),
                repo,
                FakeHealthClock()
            )().checks.single().outcome
        )
    }

    @Test fun cancellationNeverPersists() = runTest {
        val repo = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(lock)).apply { failure = CancellationException() }
        try {
            RunSecurityHealthRefresh(setOf(provider), repo, FakeHealthClock())()
            fail()
        } catch (
            _: CancellationException
        ) {
            assertEquals(0, repo.writes)
        }
        assertTrue(repo.events.value.isEmpty())
    }

    @Test fun storageFailurePropagates() = runTest {
        val repo = FakeHealthRepository().apply { writeFailure = IllegalStateException() }
        try {
            RunSecurityHealthRefresh(
                setOf(FakeHealthProvider(setOf(lock))),
                repo,
                FakeHealthClock()
            )()
            fail()
        } catch (
            _: IllegalStateException
        ) {
            assertNull(repo.saved.value)
        }
    }

    @Test fun clearWaitsForRefreshAndRemovesItsResult() = runTest {
        val repo = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(lock)).apply { delayMillis = 1000 }
        val refresh = RunSecurityHealthRefresh(setOf(provider), repo, FakeHealthClock())
        val job = launch { refresh() }
        val clear = async { refresh.clearSavedResults() }
        job.join()
        clear.await()
        assertNull(repo.saved.value)
        assertTrue(repo.events.value.isEmpty())
    }

    @Test fun clearAlsoRemovesAnEventCommittedByTheRefreshItWaitedFor() = runTest {
        val repo = FakeHealthRepository()
        repo.replace(
            HealthSnapshot(1, "health-coverage-3", listOf(check(CheckOutcome.PASS)), emptyList())
        )
        val provider = FakeHealthProvider(setOf(lock), listOf(check(CheckOutcome.FAIL))).apply {
            delayMillis =
                1000
        }
        val refresh = RunSecurityHealthRefresh(setOf(provider), repo, FakeHealthClock(2))
        val job = launch { refresh() }
        val clear = async { refresh.clearSavedResults() }
        job.join()
        clear.await()
        assertEquals(2, repo.writes)
        assertEquals(1, repo.clears)
        assertNull(repo.saved.value)
        assertTrue(repo.events.value.isEmpty())
    }

    @Test fun duplicateOwnershipRejected() {
        try {
            RunSecurityHealthRefresh(
                setOf(FakeHealthProvider(setOf(lock)), FakeHealthProvider(setOf(lock))),
                FakeHealthRepository(),
                FakeHealthClock()
            )
            fail()
        } catch (_: IllegalArgumentException) { /* Expected configuration error. */ }
    }
}
