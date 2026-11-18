package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthRefreshIntegrityTest {
    @Test
    fun conflictingDuplicateCannotClearAnExistingFinding() = runTest {
        val id = HealthCheckId.SECURE_LOCK
        val failed = HealthCheck(
            id = id,
            availability = CapabilityAvailability.AVAILABLE,
            outcome = CheckOutcome.FAIL,
            observation = HealthObservation.DISABLED
        )
        val provider = FakeHealthProvider(setOf(id), listOf(failed))
        val repository = FakeHealthRepository()
        val refresh = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        refresh()
        val passed = failed.copy(
            outcome = CheckOutcome.PASS,
            observation = HealthObservation.ENABLED
        )
        for (duplicates in listOf(listOf(failed, passed), listOf(passed, failed))) {
            provider.checks = duplicates
            val result = refresh()
            assertEquals(CheckOutcome.NOT_ASSESSED, result.checks.single().outcome)
            assertEquals(HealthObservation.READ_ERROR, result.checks.single().observation)
            assertEquals(1, result.issues.size)
        }
    }

    @Test
    fun unavailableProviderCannotPublishAnEnabledObservationOrNumericFact() = runTest {
        val id = HealthCheckId.USB_DEBUGGING
        val provider = FakeHealthProvider(
            setOf(id),
            listOf(
                HealthCheck(
                    id = id,
                    availability = CapabilityAvailability.UNAVAILABLE,
                    outcome = CheckOutcome.PASS,
                    observation = HealthObservation.ENABLED,
                    number = 42
                )
            )
        )
        val result =
            RunSecurityHealthRefresh(setOf(provider), FakeHealthRepository(), FakeHealthClock())()
        assertEquals(CheckOutcome.NOT_ASSESSED, result.checks.single().outcome)
        assertEquals(HealthObservation.UNKNOWN, result.checks.single().observation)
        assertEquals(null, result.checks.single().number)
    }

    @Test
    fun changedAssessedAggregateProducesCodedEventWithoutStoringCountsInEvent() {
        val check = HealthCheck(
            id = HealthCheckId.APP_PERMISSION_GRANTS,
            availability = CapabilityAvailability.LIMITED,
            outcome = CheckOutcome.WARNING,
            observation = HealthObservation.OBSERVED_COUNT,
            number = 2
        )
        val previous = HealthSnapshot(1, "test", listOf(check), emptyList())
        val current = previous.copy(checkedAtMillis = 2, checks = listOf(check.copy(number = 3)))
        assertEquals(
            HealthChange.CHECK_CHANGED,
            healthTimelineChanges(previous, current).single().change
        )
        assertEquals(
            emptyList<Any>(),
            healthTimelineChanges(current, current.copy(checkedAtMillis = 3))
        )
    }
}
