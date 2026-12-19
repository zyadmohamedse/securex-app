package com.securex.core.domain.health

import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthSectionsTest {
    private val fixture = GraduationHealthFixture()
    private val project = ProjectHealthActions()
    private val lock = HealthCheckId.SECURE_LOCK
    private val wifi = HealthCheckId.WIFI_SECURITY

    @Test fun contextIsNeitherAnOutcomeNorMissingEvidence() = runTest {
        val saved = fixture.scan(apps = listOf(fixture.camera))
        val all = project(saved)
        assertEquals(6, all.assessed.size)
        assertEquals(8, all.informational.size)
        assertTrue(all.unanswered.isEmpty())
        assertEquals(14, (all.assessed + all.informational).distinct().size)
        assertTrue(all.visible.isEmpty())
        val partial = project(fixture.scan(wifi = WifiSecurityType.ENTERPRISE))
        assertEquals(5, partial.assessed.size)
        assertEquals(8, partial.informational.size)
        assertEquals(listOf(wifi), partial.unanswered)
        assertEquals(partial.unanswered, partial.decisionGaps)
    }

    @Test fun scopePrecedesLeadAndNextEvenWithDuplicatesAndReorderedInputs() = runTest {
        val saved = fixture.scan(lock = false, wifi = WifiSecurityType.WEP, usb = true)
        val old = saved.issues.first { it.checkId == lock }.copy(observedAtMillis = 0)
        for (issues in listOf(saved.issues + old, listOf(old) + saved.issues.reversed())) {
            val all = project(saved.copy(checks = saved.checks.reversed(), issues = issues))
            assertEquals(lock, all.lead?.issue?.checkId)
            assertEquals(wifi, all.next(lock)?.issue?.checkId)
            assertEquals(2, all.findings.size)
            val device = all.scoped(HealthPresentationCategory.DEVICE)
            assertEquals(lock, device.lead?.issue?.checkId)
            assertNull(device.next(lock))
            val network = all.scoped(HealthPresentationCategory.NETWORK)
            assertEquals(wifi, network.lead?.issue?.checkId)
            assertNull(network.next(wifi))
            assertTrue(network.reviews.isEmpty())
            assertEquals(HealthCheckId.USB_DEBUGGING, device.reviews.single().issue.checkId)
        }
    }

    @Test fun distinctGroupsPreserveIndividualOutcomesAndTheirOrder() = runTest {
        val saved = fixture.scan(usb = true, developer = true, portal = true, validated = false)
        val actions = project(saved.copy(issues = saved.issues.reversed()))
        assertNull(actions.lead)
        assertEquals(
            listOf(HealthCheckId.CAPTIVE_PORTAL, HealthCheckId.VALIDATED_CONNECTIVITY),
            actions.connectionHelp.map { it.issue.checkId }
        )
        assertEquals(
            listOf(HealthCheckId.USB_DEBUGGING, HealthCheckId.DEVELOPER_OPTIONS),
            actions.reviews.map { it.issue.checkId }
        )
        assertEquals(4, CalculateSecurityHealth()(saved)?.review)
    }

    @Test fun contradictoryOrDuplicateEvidenceCannotPassReconfirmOrClear() = runTest {
        val saved = fixture.scan(lock = false)
        val disabled = saved.checks.single { it.id == lock }
        val conflict = disabled.copy(
            outcome = CheckOutcome.PASS,
            observation = HealthObservation.ENABLED
        )
        for (checks in listOf(
            listOf(disabled, conflict),
            listOf(conflict, disabled),
            listOf(disabled.copy(outcome = CheckOutcome.PASS)),
            listOf(disabled.copy(observation = HealthObservation.WIFI_OPEN))
        )) {
            val contradictory = saved.copy(checks = checks)
            val actions = project(contradictory)
            assertNull(actions.lead)
            assertFalse(actions.previous.single().reconfirmed)
            assertTrue(lock in actions.unanswered)
            assertEquals(0, CalculateSecurityHealth()(contradictory)?.passed)
            assertTrue(
                healthTimelineChanges(saved, contradictory.copy(issues = emptyList())).isEmpty()
            )
        }
    }

    @Test fun orphanedWarningIsUnansweredAndNeverAnAllClear() = runTest {
        val saved = fixture.scan(lock = false)
        val actions = project(saved.copy(issues = emptyList()))
        assertTrue(lock in actions.decisionGaps)
        assertFalse(lock in actions.assessed)
        assertNull(actions.lead)
    }

    @Test fun historicalAndCurrentActionsCanCoexistAcrossScopes() = runTest {
        val old = fixture.scan(lock = false)
        val latest = fixture.scan(lock = null, wifi = WifiSecurityType.OPEN)
        val actions = project(latest)
        assertEquals(wifi, actions.lead?.issue?.checkId)
        assertEquals(listOf(lock), actions.decisionGaps)
        assertEquals(old.checkedAtMillis, actions.previous.single().issue.observedAtMillis)
        assertNull(actions.scoped(HealthPresentationCategory.DEVICE).lead)
        assertTrue(actions.scoped(HealthPresentationCategory.NETWORK).decisionGaps.isEmpty())
    }
}
