package com.securex.core.domain.health

import com.securex.core.model.SpecialAccess
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GraduationHealthTest {
    private val fixture = GraduationHealthFixture()
    private val store = fixture.repository
    private val project = ProjectHealthActions()
    private val grant = HealthCheckId.APP_PERMISSION_GRANTS
    private val special = HealthCheckId.APP_SPECIAL_CAPABILITIES
    private val lock = HealthCheckId.SECURE_LOCK
    private val wifi = HealthCheckId.WIFI_SECURITY

    private fun coverage(snapshot: HealthSnapshot, assessed: Int, passed: Int) {
        val summary = requireNotNull(CalculateSecurityHealth()(snapshot))
        assertEquals(14, summary.total)
        assertEquals(assessed, summary.assessed)
        assertEquals(passed, summary.passed)
        assertEquals(assessed - passed, summary.review)
        assertEquals(14 - assessed, project(snapshot).unassessed.size)
    }

    @Test fun baselineAndPersonalFreshKeepUnknownStrengthOutOfPasses() = runTest {
        assertNull(CalculateSecurityHealth()(store.saved.value))
        val baseline = fixture.scan()
        coverage(baseline, 6, 6)
        assertTrue(project(baseline).findings.isEmpty())
        for (type in listOf(WifiSecurityType.PERSONAL, WifiSecurityType.ENTERPRISE)) {
            val limited = fixture.scan(wifi = type)
            coverage(limited, 5, 5)
            assertTrue(wifi in project(limited).unassessed)
            assertTrue(project(limited).findings.isEmpty())
        }
        assertTrue(store.events.value.isEmpty())
    }

    @Test fun cameraGrantAndRemovalNeverProveImprovement() = runTest {
        fixture.scan()
        val allowed = fixture.scan(apps = listOf(fixture.camera))
        val removed = fixture.scan(apps = listOf(fixture.camera.copy(grantedClusters = emptySet())))
        coverage(removed, 6, 6)
        assertTrue(store.events.value.none { it.change == HealthChange.FINDING_CLEARED })
        assertEquals(1L, allowed.checks.single { it.id == grant }.number)
        assertEquals(0L, removed.checks.single { it.id == grant }.number)
        assertTrue(project(allowed).findings.isEmpty())
        assertTrue(project(removed).findings.isEmpty())
        assertTrue(store.events.value.isEmpty())
        coverage(allowed, 6, 6)
    }

    @Test fun partialV2ReadCannotBackfillApplicationOrProxyEvidence() = runTest {
        val sample = fixture.scan()
        val absent = setOf(
            grant,
            special,
            HealthCheckId.APP_INSTALL_SOURCE,
            HealthCheckId.NETWORK_PROXY
        )
        val legacy = sample.copy(
            policyVersion = "health-coverage-2",
            checks = sample.checks.filterNot { it.id in absent }
        )
        val summary = requireNotNull(CalculateSecurityHealth()(legacy))
        assertEquals("health-coverage-2", legacy.policyVersion)
        assertEquals(RunSecurityHealthRefresh.POLICY_VERSION, summary.policyVersion)
        assertEquals(sample.checkedAtMillis, legacy.checkedAtMillis)
        assertTrue(project(legacy).unassessed.containsAll(absent))
        coverage(legacy, 6, 6)
    }

    @Test fun declaredOverlayIsOnlyAnAggregateObservation() = runTest {
        val app = fixture.camera.copy(
            grantedClusters = emptySet(),
            declaredSpecialAccess = setOf(SpecialAccess.OVERLAY)
        )
        checkSpecial(fixture.scan(apps = listOf(app)))
    }

    @Test fun reportedEnabledListenerIsOptionalReview() = runTest {
        val app = fixture.camera.copy(
            grantedClusters = emptySet(),
            reportedEnabledSpecialAccess = setOf(SpecialAccess.NOTIFICATION_LISTENER)
        )
        checkSpecial(fixture.scan(apps = listOf(app)))
    }

    private fun checkSpecial(snapshot: HealthSnapshot) {
        val check = snapshot.checks.single { it.id == special }
        assertEquals(1L, check.number)
        assertEquals(CheckOutcome.NOT_ASSESSED, check.outcome)
        assertTrue(project(snapshot).findings.isEmpty())
    }

    @Test fun lockOffThenOnAndOpenThenPersonalThenWpa3() = runTest {
        val off = fixture.scan(lock = false)
        assertEquals(lock, project(off).findings.single().issue.checkId)
        assertTrue(store.events.value.isEmpty())
        val enabled = fixture.scan()
        coverage(enabled, 6, 6)
        assertTrue(project(enabled).findings.isEmpty())
        assertEquals(HealthChange.FINDING_CLEARED, store.events.value.single().change)
        val open = fixture.scan(wifi = WifiSecurityType.OPEN)
        assertEquals(wifi, project(open).findings.single().issue.checkId)
        val previous = store.events.value
        val personal = fixture.scan(wifi = WifiSecurityType.PERSONAL)
        val retained = personal.issues.single()
        assertEquals(open.checkedAtMillis, retained.observedAtMillis)
        assertEquals(false, personal.isReconfirmed(retained))
        assertEquals(previous, store.events.value)
        val wpa3 = fixture.scan()
        assertTrue(project(wpa3).findings.isEmpty())
        val transition = store.events.value.first()
        assertEquals(wifi, transition.checkId)
        assertEquals(HealthChange.FINDING_CLEARED, transition.change)
        assertEquals(wpa3.checkedAtMillis, transition.assessedAtMillis)
    }

    @Test fun failedSaveAndUnknownCannotClearLockOrCreditAnUnrelatedChange() = runTest {
        val off = fixture.scan(lock = false, usb = true)
        store.writeFailure = IllegalStateException()
        val failure = runCatching { fixture.scan() }.exceptionOrNull()
        assertTrue(failure is IllegalStateException)
        assertEquals(off, store.saved.value)
        assertEquals(1, store.writes)
        assertTrue(store.events.value.isEmpty())
        store.writeFailure = null
        val unknown = fixture.scan(lock = null)
        assertEquals(off.checkedAtMillis, unknown.issues.single().observedAtMillis)
        assertEquals(HealthCheckId.USB_DEBUGGING, store.events.value.single().checkId)
        fixture.scan()
        assertEquals(lock, store.events.value.first().checkId)
        assertEquals(HealthChange.FINDING_CLEARED, store.events.value.first().change)
    }

    @Test fun mixedAndReorderedIssuesHaveTheSameLead() = runTest {
        val mixed = fixture.mixed()
        val expected = listOf(wifi)
        for (snapshot in listOf(mixed, mixed.copy(issues = mixed.issues.reversed()))) {
            assertEquals(expected, project(snapshot).findings.map { it.issue.checkId })
        }
    }

    @Test fun lockAndWifiAreTheOnlyPriorityActionsAcrossBothScopes() = runTest {
        val snapshot = fixture.scan(
            lock = false,
            wifi = WifiSecurityType.OPEN,
            usb = true,
            apps = listOf(fixture.camera)
        )
        val actions = project(snapshot).findings.map { it.issue.checkId }
        val expected = listOf(lock, wifi)
        assertEquals(expected, actions)
        val device = actions.filter { it in HealthPresentationCategory.DEVICE.checkIds() }
        assertEquals(1, device.size)
        assertEquals(lock, device.first())
        val network = actions.filter { it in HealthPresentationCategory.NETWORK.checkIds() }
        assertEquals(listOf(wifi), network)
    }

    @Test fun relatedSettingsAndConnectionHelpKeepTheirFourIndividualReadings() = runTest {
        val snapshot = fixture.scan(usb = true, developer = true, portal = true, validated = false)
        coverage(snapshot, 6, 2)
        assertEquals(0, project(snapshot).findings.size)
    }
}
