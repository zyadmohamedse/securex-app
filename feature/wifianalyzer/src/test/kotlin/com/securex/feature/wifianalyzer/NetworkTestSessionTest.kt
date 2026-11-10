package com.securex.feature.wifianalyzer

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RouterSecurityProbe
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.RunRouterSecurityCheck
import com.securex.core.domain.health.RunSecureConnectionCheck
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.domain.health.SecureConnectionProbe
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.FakeRouterSecurityProbe
import com.securex.core.testing.FakeSecureConnectionProbe
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NetworkTestSessionTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun leavingScanDiscardsLateRouterCallbacksAndSkipsHttps() = runTest {
        val router = object : RouterSecurityProbe {
            override fun authorizeCurrentNetwork() = Unit
            override fun revokeAuthorization() = Unit

            override suspend fun assess(
                onChecking: (RouterService) -> Unit,
                onResult: (RouterServiceCheck) -> Unit
            ): List<RouterServiceCheck> = withContext(NonCancellable) {
                delay(100)
                val result =
                    RouterServiceCheck(RouterService.SSH, RouterServiceResult.CONNECTION_REFUSED)
                onChecking(result.service)
                onResult(result)
                listOf(result)
            }
        }
        val connection = FakeSecureConnectionProbe()
        val viewModel = create(FakeHealthRepository(), connection, router)
        advanceUntilIdle()
        viewModel.setRouterEnabled(true)
        viewModel.refresh(online = true)
        runCurrent()
        assertEquals(NetworkWork.ROUTER, viewModel.session.value.work)
        viewModel.stopActiveTests()
        advanceUntilIdle()
        val session = viewModel.session.value
        assertTrue(session.cancelled)
        assertTrue(session.routerResults.isEmpty())
        assertEquals(null, session.routerActive)
        assertEquals(0, connection.calls)
    }

    @Test fun cancelledCleanupCannotMarkANewerTestIdle() = runTest {
        val connection = object : SecureConnectionProbe {
            var calls = 0
            override suspend fun assess(): SecureConnectionResult {
                val attempt = ++calls
                try {
                    delay(1000)
                    return SecureConnectionResult.VERIFIED
                } finally {
                    if (attempt == 1) withContext(NonCancellable) { delay(500) }
                }
            }
        }
        val viewModel = create(FakeHealthRepository(), connection, FakeRouterSecurityProbe())
        advanceUntilIdle()
        viewModel.refresh(online = true)
        runCurrent()
        viewModel.cancel()
        viewModel.refresh(online = true)
        runCurrent()
        advanceTimeBy(500)
        runCurrent()
        assertEquals(NetworkWork.HTTPS, viewModel.session.value.work)
        advanceUntilIdle()
        assertEquals(SecureConnectionResult.VERIFIED, viewModel.session.value.result)
    }

    @Test fun localOnlyRefreshNeverContactsEitherAdapter() = runTest {
        val connection = FakeSecureConnectionProbe()
        val router = FakeRouterSecurityProbe()
        val repository = FakeHealthRepository()
        val viewModel = create(repository, connection, router)
        advanceUntilIdle()
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, repository.writes)
        assertEquals(0, connection.calls)
        assertEquals(0, router.calls)
        assertEquals(SecureConnectionResult.NOT_REQUESTED, viewModel.session.value.result)
    }

    @Test fun realStagesAreSequentialAndRepeatedTapsDoNotStartNewProbes() = runTest {
        val connection = FakeSecureConnectionProbe().apply { delayMillis = 100 }
        val router = FakeRouterSecurityProbe().apply { delayMillis = 100 }
        val repository = FakeHealthRepository()
        val viewModel = create(repository, connection, router)
        advanceUntilIdle()
        viewModel.setRouterEnabled(true)
        viewModel.refresh(online = true)
        viewModel.refresh(online = true)
        runCurrent()
        assertEquals(NetworkWork.ROUTER, viewModel.session.value.work)
        assertEquals(0, connection.calls)
        advanceUntilIdle()
        assertEquals(1, router.calls)
        assertEquals(1, connection.calls)
        assertEquals(1, repository.writes)
        assertEquals(SecureConnectionResult.VERIFIED, viewModel.session.value.result)
        assertEquals(
            com.securex.core.domain.health.RouterService.entries.size,
            viewModel.session.value.routerResults.size
        )
        assertFalse(viewModel.session.value.busy)
    }

    @Test fun cancellationClearsPartialSessionAndNeverPublishesVerifiedResult() = runTest {
        val connection = FakeSecureConnectionProbe().apply { delayMillis = 1000 }
        val viewModel = create(FakeHealthRepository(), connection, FakeRouterSecurityProbe())
        advanceUntilIdle()
        viewModel.refresh(online = true)
        runCurrent()
        assertEquals(NetworkWork.HTTPS, viewModel.session.value.work)
        viewModel.cancel()
        advanceUntilIdle()
        assertTrue(viewModel.session.value.cancelled)
        assertEquals(SecureConnectionResult.NOT_REQUESTED, viewModel.session.value.result)
        assertFalse(viewModel.session.value.busy)
    }

    @Test fun failedHealthSaveCannotContinueToExternalTests() = runTest {
        val repository = FakeHealthRepository().apply { writeFailure = IllegalStateException() }
        val connection = FakeSecureConnectionProbe()
        val router = FakeRouterSecurityProbe()
        val viewModel = create(repository, connection, router)
        advanceUntilIdle()
        viewModel.setRouterEnabled(true)
        viewModel.refresh(online = true)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.failed)
        assertEquals(0, connection.calls)
        assertEquals(0, router.calls)
        assertFalse(viewModel.session.value.busy)
    }

    @Test fun adapterFailureIsIncompleteRatherThanNotRequestedOrPassed() = runTest {
        val router = FakeRouterSecurityProbe().apply { failure = IllegalStateException() }
        val connection = FakeSecureConnectionProbe()
        val model = create(FakeHealthRepository(), connection, router)
        advanceUntilIdle()
        model.setRouterEnabled(true)
        model.refresh(online = true)
        advanceUntilIdle()
        assertEquals(SecureConnectionResult.UNAVAILABLE, model.session.value.result)
        assertTrue(
            model.session.value.routerResults.all {
                it.result == com.securex.core.domain.health.RouterServiceResult.UNCONFIRMED
            }
        )
        assertFalse(model.session.value.busy)
        assertEquals(0, connection.calls)
    }

    @Test fun disablingConsentAndNewViewModelDefaultOff() = runTest {
        val viewModel =
            create(FakeHealthRepository(), FakeSecureConnectionProbe(), FakeRouterSecurityProbe())
        advanceUntilIdle()
        viewModel.setOnlineEnabled(true)
        viewModel.setRouterEnabled(true)
        viewModel.setOnlineEnabled(false)
        viewModel.setRouterEnabled(false)
        assertFalse(viewModel.session.value.consented)
        assertFalse(viewModel.session.value.routerAuthorized)
        val recreated =
            create(FakeHealthRepository(), FakeSecureConnectionProbe(), FakeRouterSecurityProbe())
        assertFalse(recreated.session.value.consented)
        assertFalse(recreated.session.value.routerAuthorized)
    }

    private fun create(
        repository: FakeHealthRepository,
        connection: SecureConnectionProbe,
        router: RouterSecurityProbe
    ): NetworkPostureViewModel = NetworkPostureViewModel(
        repository,
        CalculateSecurityHealth(),
        RunSecurityHealthRefresh(
            setOf(FakeHealthProvider(setOf(HealthCheckId.WIFI_SECURITY))),
            repository,
            FakeHealthClock()
        ),
        RunSecureConnectionCheck(connection),
        RunRouterSecurityCheck(router)
    )
}
