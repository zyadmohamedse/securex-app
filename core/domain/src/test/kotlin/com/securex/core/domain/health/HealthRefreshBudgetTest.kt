package com.securex.core.domain.health

import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HealthRefreshBudgetTest {
    @Test fun cooperativeTimeoutIsUnassessedAndDoesNotStopOtherProviders() = runTest {
        val slow = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply { delayMillis = 6000 }
        val good = FakeHealthProvider(
            setOf(HealthCheckId.USB_DEBUGGING),
            DeviceProtectionPolicy().evaluate(DeviceProtectionFacts(true, 36, 100, false, false))
                .filter { it.id == HealthCheckId.USB_DEBUGGING }
        )
        val repository = FakeHealthRepository()
        val result = RunSecurityHealthRefresh(setOf(slow, good), repository, FakeHealthClock())()
        assertEquals(5000L, testScheduler.currentTime)
        assertEquals(
            CheckOutcome.NOT_ASSESSED,
            result.checks.first {
                it.id ==
                    HealthCheckId.SECURE_LOCK
            }.outcome
        )
        assertEquals(
            CheckOutcome.PASS,
            result.checks.first {
                it.id == HealthCheckId.USB_DEBUGGING
            }.outcome
        )
    }

    @Test fun parentCancellationCannotCommitAndReleasesDeletionMutex() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis =
                4000
        }
        val refresh = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        val job = launch { refresh() }
        runCurrent()
        advanceTimeBy(100)
        job.cancelAndJoin()
        assertEquals(0, repository.writes)
        refresh.clearSavedResults()
        assertEquals(1, repository.clears)
    }

    @Test fun progressReportsOnlyCompletedProviderReadsAndSavingDoesNotMeanSaved() = runTest {
        val first = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply { delayMillis = 10 }
        val second = FakeHealthProvider(setOf(HealthCheckId.USB_DEBUGGING)).apply {
            delayMillis = 20
        }
        val repository = FakeHealthRepository()
        val events = mutableListOf<com.securex.core.model.health.HealthRefreshProgress>()
        val refresh = RunSecurityHealthRefresh(setOf(second, first), repository, FakeHealthClock())
        refresh { progress ->
            events += progress
            assertEquals(0, repository.writes)
        }
        assertEquals(setOf(HealthCheckId.SECURE_LOCK), events.first().activeChecks)
        assertEquals(
            emptyList<com.securex.core.model.health.HealthCheck>(),
            events.first().completed
        )
        assertEquals(
            1,
            events.first {
                HealthCheckId.USB_DEBUGGING in it.activeChecks
            }.completed.size
        )
        assertEquals(true, events.last().saving)
        assertEquals(2, events.last().completed.size)
        assertEquals(1, repository.writes)
    }
}
