package com.securex.feature.home

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun aSuccessfulSaveCannotHideAFailedSnapshotObserver() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis =
                1000
        }
        val viewModel = HomeViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        repository.snapshotReadFailures.addAll(listOf(IllegalStateException(), null))
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, repository.writes)
        org.junit.Assert.assertTrue(viewModel.uiState.value.failed)
        repository.clear()
        advanceUntilIdle()
        viewModel.retry()
        advanceUntilIdle()
        org.junit.Assert.assertFalse(viewModel.uiState.value.failed)
        org.junit.Assert.assertNull(viewModel.uiState.value.snapshot)
    }

    @Test fun delayedSavedSnapshotCannotHideARefreshWriteFailure() = runTest {
        val repository = FakeHealthRepository()
        val viewModel = HomeViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        repository.snapshotReadDelays.addAll(listOf(1000L, 0L))
        repository.writeFailure = IllegalStateException()
        viewModel.refresh()
        advanceUntilIdle()
        org.junit.Assert.assertTrue(viewModel.uiState.value.failed)
        assertFalse(viewModel.uiState.value.busy)
        assertFalse(viewModel.uiState.value.loading)
        repository.writeFailure = null
        viewModel.refresh()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.failed)
        assertEquals(1, repository.writes)
    }

    @Test fun retryRecoversAndDeletedSnapshotRemovesCoverage() = runTest {
        val repository = FakeHealthRepository().apply { readFailure = IllegalStateException() }
        val viewModel = HomeViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        org.junit.Assert.assertTrue(viewModel.uiState.value.failed)
        repository.readFailure = null
        repository.saved.value = HealthSnapshot(1234, "health-coverage-1", emptyList(), emptyList())
        viewModel.retry()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.failed)
        assertEquals(1234L, viewModel.uiState.value.snapshot!!.checkedAtMillis)
        repository.clear()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.summary)
    }

    @Test fun homeRefreshGuardsTapsAndReportsFailedSaveThenAllowsRetry() = runTest {
        val repository = FakeHealthRepository().apply { writeFailure = IllegalStateException() }
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis =
                1000
        }
        val viewModel = HomeViewModel(
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        viewModel.refresh()
        viewModel.refresh()
        advanceUntilIdle()
        org.junit.Assert.assertTrue(viewModel.uiState.value.failed)
        assertNull(viewModel.uiState.value.snapshot)
        assertFalse(viewModel.uiState.value.busy)
        repository.writeFailure = null
        viewModel.refresh()
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, repository.writes)
        assertFalse(viewModel.uiState.value.failed)
    }
}
