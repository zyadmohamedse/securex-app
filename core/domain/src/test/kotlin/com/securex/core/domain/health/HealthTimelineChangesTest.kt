package com.securex.core.domain.health

import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthTimelineChangesTest {
    private fun snapshot(
        outcome: CheckOutcome,
        time: Long = 100,
        retained: Boolean = false
    ): HealthSnapshot {
        val id = HealthCheckId.SECURE_LOCK
        val issue = SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.HIGH,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = time
        )
        return HealthSnapshot(
            time,
            "health-coverage-3",
            listOf(
                HealthCheck(
                    id = id,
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
            ),
            if (outcome == CheckOutcome.FAIL || retained) listOf(issue) else emptyList()
        )
    }

    @Test fun baselineAndIdenticalRefreshCreateNoChanges() {
        val baseline = snapshot(CheckOutcome.FAIL)
        assertTrue(healthTimelineChanges(null, baseline).isEmpty())
        assertTrue(healthTimelineChanges(baseline, snapshot(CheckOutcome.FAIL, 200)).isEmpty())
    }

    @Test fun newFindingAndConfirmedClearHaveCodedAssessmentTime() {
        val pass = snapshot(CheckOutcome.PASS)
        val fail = snapshot(CheckOutcome.FAIL, 200)
        val opened = healthTimelineChanges(pass, fail).single()
        assertEquals(HealthChange.FINDING_OPENED, opened.change)
        assertEquals(200L, opened.assessedAtMillis)
        assertEquals("health-coverage-3", opened.policyVersion)
        assertEquals(
            HealthChange.FINDING_CLEARED,
            healthTimelineChanges(fail, pass).single().change
        )
    }

    @Test fun unknownCannotClearEvenIfAnInvalidCallerDroppedTheFinding() {
        val fail = snapshot(CheckOutcome.FAIL)
        assertTrue(healthTimelineChanges(fail, snapshot(CheckOutcome.NOT_ASSESSED, 200)).isEmpty())
        val unknown = snapshot(CheckOutcome.NOT_ASSESSED, 200, retained = true)
        assertTrue(healthTimelineChanges(fail, unknown).isEmpty())
        assertEquals(
            HealthChange.FINDING_CLEARED,
            healthTimelineChanges(unknown, snapshot(CheckOutcome.PASS, 300)).single().change
        )
        assertTrue(healthTimelineChanges(unknown, snapshot(CheckOutcome.FAIL, 300)).isEmpty())
    }
}
