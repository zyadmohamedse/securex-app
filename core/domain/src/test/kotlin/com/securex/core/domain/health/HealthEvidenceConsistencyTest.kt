package com.securex.core.domain.health

import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthEvidenceConsistencyTest {
    private val id = HealthCheckId.SECURE_LOCK
    private val finding = SecurityIssue(
        id = id.name,
        domain = id.domain,
        severity = Severity.HIGH,
        evidence = emptyList(),
        status = IssueStatus.OPEN,
        checkId = id,
        observedAtMillis = 1
    )
    private fun contradictory(observation: HealthObservation, outcome: CheckOutcome) = HealthCheck(
        id = id,
        availability = CapabilityAvailability.AVAILABLE,
        outcome = outcome,
        observation = observation
    )
    private val unknownObservations = listOf(
        HealthObservation.UNKNOWN,
        HealthObservation.READ_ERROR,
        HealthObservation.NO_CONNECTION,
        HealthObservation.INFORMATION
    )

    @Test fun anAvailableFlagCannotTurnMissingEvidenceIntoCoverageOrAReconfirmedFinding() {
        for (observation in unknownObservations) {
            val snapshot = HealthSnapshot(
                1,
                "test",
                listOf(contradictory(observation, CheckOutcome.FAIL)),
                listOf(finding)
            )
            assertEquals(observation.name, 0, CalculateSecurityHealth()(snapshot)!!.assessed)
            val actions = ProjectHealthActions()(snapshot)
            assertTrue(id in actions.unassessed)
            assertFalse(actions.findings.single().reconfirmed)
        }
    }

    @Test fun missingEvidenceCannotClearAFindingOrProduceTimelineClearance() = runTest {
        for (observation in unknownObservations) {
            val repo = FakeHealthRepository()
            val prior =
                HealthSnapshot(
                    1,
                    "test",
                    listOf(contradictory(HealthObservation.DISABLED, CheckOutcome.FAIL)),
                    listOf(finding)
                )
            repo.saved.value = prior
            val provider =
                FakeHealthProvider(setOf(id), listOf(contradictory(observation, CheckOutcome.PASS)))
            val current = RunSecurityHealthRefresh(setOf(provider), repo, FakeHealthClock(2))()
            assertEquals(
                observation.name,
                CheckOutcome.NOT_ASSESSED,
                current.checks.single().outcome
            )
            assertEquals(listOf(finding), current.issues)
            assertTrue(healthTimelineChanges(prior, current).isEmpty())
        }
    }

    @Test fun timelineCannotDeclareClearanceFromAnUnnormalizedCallerSnapshot() {
        val prior = HealthSnapshot(1, "test", emptyList(), listOf(finding))
        for (observation in unknownObservations) {
            val invalid = HealthSnapshot(
                2,
                "test",
                listOf(contradictory(observation, CheckOutcome.PASS)),
                emptyList()
            )
            assertTrue(observation.name, healthTimelineChanges(prior, invalid).isEmpty())
        }
    }

    @Test fun validDeviceAndNetworkPolicyOutputsKeepTheirMeaning() {
        for (enabled in listOf(null, false, true)) {
            val checks = DeviceProtectionPolicy().evaluate(
                DeviceProtectionFacts(enabled, 36, 1000, enabled, enabled)
            )
            assertEquals(checks, checks.map { it.normalizedForAssessment() })
        }
        for (type in WifiSecurityType.entries) {
            val availability = when (type) {
                WifiSecurityType.UNKNOWN -> CapabilityAvailability.UNAVAILABLE

                WifiSecurityType.PERSONAL, WifiSecurityType.ENTERPRISE -> {
                    CapabilityAvailability.LIMITED
                }

                else -> CapabilityAvailability.AVAILABLE
            }
            val checks = NetworkPosturePolicy().evaluate(
                NetworkPostureFacts(
                    connected = true,
                    wifiAvailability = availability,
                    wifiSecurity = type,
                    captivePortal = false,
                    validated = true,
                    vpn = false,
                    privateDnsAvailability = CapabilityAvailability.LIMITED,
                    privateDns = false
                )
            )
            assertEquals(type.name, checks, checks.map { it.normalizedForAssessment() })
        }
    }

    @Test fun evidenceNormalizationIsIdempotentAcrossAllCodedStates() {
        for (availability in CapabilityAvailability.entries) {
            for (observation in HealthObservation.entries) {
                for (outcome in CheckOutcome.entries) {
                    val normalized = HealthCheck(id, availability, outcome, observation)
                        .normalizedForAssessment()
                    assertEquals(normalized, normalized.normalizedForAssessment())
                }
            }
        }
    }
}
