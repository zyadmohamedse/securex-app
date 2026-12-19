package com.securex.feature.securityscore

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthStateController
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerificationControllerTest {
    private val fixture = GraduationHealthFixture()
    private val lock = HealthCheckId.SECURE_LOCK

    private fun TestScope.controller(run: suspend (HealthSnapshot) -> HealthSnapshot?) =
        HealthStateController(
            scope = backgroundScope,
            snapshots = fixture.repository.snapshot,
            refreshHealth = { error("Unexpected unbound refresh") },
            summarize = CalculateSecurityHealth()::invoke,
            verifySaved = run
        ).also { runCurrent() }

    @Test fun doubleTapBindsOneSaveAndDeletionDiscardsProof() = runTest {
        val before = fixture.scan(lock = false)
        val controller = controller {
            assertEquals(before, it)
            fixture.scan(wifi = WifiSecurityType.PERSONAL)
        }
        controller.verify(lock)
        controller.verify(lock)
        runCurrent()
        val saved = controller.state.value
        assertEquals(2, fixture.repository.writes)
        assertEquals(lock, saved.verification?.id)
        assertEquals(saved.snapshot, saved.verification?.saved)
        assertEquals(listOf(HealthCheckId.WIFI_SECURITY), saved.assessment?.decisionGaps)
        assertTrue(saved.assessment!!.findings.isEmpty())
        val recreated = controller { null }
        assertNull(recreated.state.value.verification)
        fixture.repository.clear()
        runCurrent()
        assertNull(controller.state.value.verification)
        assertNull(controller.state.value.assessment)
    }

    @Test fun unrelatedChangeAndUnknownNeverResolveTarget() = runTest {
        fixture.scan(lock = false, wifi = WifiSecurityType.OPEN)
        var next: Boolean? = false
        val controller = controller { fixture.scan(lock = next) }
        controller.verify(lock)
        runCurrent()
        val unchanged = controller.state.value
        assertEquals(lock, unchanged.assessment?.lead?.issue?.checkId)
        assertNull(unchanged.assessment?.next(lock))
        assertEquals(lock, unchanged.verification?.id)
        next = null
        controller.verify(lock)
        runCurrent()
        val unknown = controller.state.value
        assertEquals(lock, unknown.assessment?.previous?.single()?.issue?.checkId)
        assertTrue(lock in unknown.assessment!!.unanswered)
        assertEquals(lock, unknown.verification?.id)
        fixture.scan()
        runCurrent()
        assertNull(controller.state.value.verification)
    }

    @Test fun failedSaveKeepsBaselineAndExplicitRetryCanVerify() = runTest {
        val before = fixture.scan(lock = false)
        val controller = controller { fixture.scan() }
        fixture.repository.writeFailure = IllegalStateException()
        controller.verify(lock)
        runCurrent()
        assertTrue(controller.state.value.writeFailed)
        assertEquals(before, controller.state.value.snapshot)
        assertNull(controller.state.value.verification)
        fixture.repository.writeFailure = null
        controller.verify(lock)
        runCurrent()
        assertNotNull(controller.state.value.verification)
        assertFalse(controller.state.value.failed)
    }

    @Test fun lostRaceCancellationAndMissingTargetLeaveNoProof() = runTest {
        fixture.scan(lock = false)
        var attempts = 0
        val controller = controller {
            if (++attempts == 1) null else throw CancellationException()
        }
        controller.verify(HealthCheckId.WIFI_SECURITY)
        assertEquals(0, attempts)
        repeat(2) {
            controller.verify(lock)
            runCurrent()
            assertFalse(controller.state.value.busy)
            assertFalse(controller.state.value.failed)
            assertNull(controller.state.value.verification)
        }
        assertEquals(2, attempts)
    }
}
