package com.securex.feature.securityscore

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SecurityHealthViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun aSuccessfulSaveCannotHideAFailedSnapshotObserver() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis =
                1000
        }
        val viewModel = SecurityHealthViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        repository.snapshotReadFailures.addAll(listOf(IllegalStateException(), null))
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, repository.writes)
        org.junit.Assert.assertTrue(viewModel.state.value.failed)
        repository.clear()
        advanceUntilIdle()
        viewModel.reload()
        advanceUntilIdle()
        org.junit.Assert.assertFalse(viewModel.state.value.failed)
        org.junit.Assert.assertNull(viewModel.state.value.snapshot)
    }

    @Test fun readFailureCanBeRetried() = runTest {
        val repository = FakeHealthRepository().apply { readFailure = IllegalStateException() }
        val viewModel = SecurityHealthViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        assertTrue(viewModel.state.value.failed)
        repository.readFailure = null
        viewModel.reload()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.failed)
        assertNull(viewModel.state.value.summary)
    }

    @Test fun repeatedTapsAndWriteFailureDoNotClaimSuccessfulAssessment() = runTest {
        val repository = FakeHealthRepository().apply { writeFailure = IllegalStateException() }
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis =
                1000
        }
        val viewModel = SecurityHealthViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        viewModel.refresh()
        viewModel.refresh()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.failed)
        assertFalse(viewModel.state.value.busy)
        assertNull(viewModel.state.value.summary)
        repository.writeFailure = null
        viewModel.refresh()
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, repository.writes)
        assertNotNull(viewModel.state.value.summary)
    }
}
