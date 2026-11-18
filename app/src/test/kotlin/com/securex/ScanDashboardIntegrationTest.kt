package com.securex

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.DeviceProtectionFacts
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeAppInspector
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.MainDispatcherRule
import com.securex.feature.home.HomeViewModel
import com.securex.feature.permissioninspector.PermissionInspectorViewModel
import com.securex.feature.wifianalyzer.NetworkPostureViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The actual feature view models share one runner/repository; no production feature edges. */
@OptIn(ExperimentalCoroutinesApi::class)
class ScanDashboardIntegrationTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun unknownRefreshRetainsTheFindingAndOnlyAFreshPassClearsHome() = runTest {
        val id = HealthCheckId.SECURE_LOCK
        val policy = DeviceProtectionPolicy()
        val provider = FakeHealthProvider(
            setOf(id),
            policy.evaluate(DeviceProtectionFacts(false, 34, 100, false, false))
                .filter { it.id == id }
        )
        val repository = FakeHealthRepository()
        val runner = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        val home = HomeViewModel(repository, CalculateSecurityHealth(), runner)
        runCurrent()
        home.refresh()
        advanceUntilIdle()
        assertEquals(1, home.uiState.value.snapshot?.issues?.size)
        provider.checks = emptyList()
        home.refresh()
        advanceUntilIdle()
        assertEquals(0, home.uiState.value.summary?.assessed)
        assertEquals(1, home.uiState.value.snapshot?.issues?.size)
        provider.checks = policy.evaluate(DeviceProtectionFacts(true, 34, 100, false, false))
            .filter { it.id == id }
        home.refresh()
        advanceUntilIdle()
        assertEquals(1, home.uiState.value.summary?.passed)
        assertEquals(0, home.uiState.value.snapshot?.issues?.size)
    }

    @Test fun explicitOverviewUpdateSharesProgressAndCommittedResultsAcrossTabs() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis = 100
        }
        val refresh = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        val calculate = CalculateSecurityHealth()
        val home = HomeViewModel(repository, calculate, refresh)
        val network =
            NetworkPostureViewModel(
                repository,
                calculate,
                refresh,
                com.securex.core.domain.health.RunSecureConnectionCheck(
                    com.securex.core.testing.FakeSecureConnectionProbe()
                ),
                com.securex.core.domain.health.RunRouterSecurityCheck(
                    com.securex.core.testing.FakeRouterSecurityProbe()
                )
            )
        val inspector = PermissionInspectorViewModel(
            FakeAppInspector(),
            repository,
            calculate,
            refresh
        )
        runCurrent()
        inspector.refresh()
        advanceUntilIdle()
        assertEquals(0, repository.writes)
        assertNull(home.uiState.value.snapshot)

        inspector.updateOverview()
        runCurrent()
        assertTrue(home.uiState.value.busy)
        assertTrue(network.state.value.busy)
        assertNotNull(home.uiState.value.progress)
        home.refresh()
        network.refresh()
        inspector.updateOverview()
        advanceUntilIdle()
        assertEquals(1, repository.writes)
        assertFalse(home.uiState.value.busy)
        assertFalse(network.state.value.busy)
        assertEquals(repository.saved.value, home.uiState.value.snapshot)
        assertEquals(home.uiState.value.snapshot, network.state.value.snapshot)

        val previous = home.uiState.value.snapshot
        repository.writeFailure = IllegalStateException()
        inspector.updateOverview()
        advanceUntilIdle()
        assertTrue(inspector.assessment.value.writeFailed)
        assertTrue(home.uiState.value.writeFailed)
        assertTrue(network.state.value.writeFailed)
        assertEquals(previous, home.uiState.value.snapshot)
        assertFalse(home.uiState.value.busy)
        repository.writeFailure = null
        inspector.retryOverview()
        advanceUntilIdle()
        assertFalse(inspector.assessment.value.failed)
        assertFalse(home.uiState.value.failed)
        assertFalse(network.state.value.failed)
        assertEquals(2, repository.writes)
    }
}
