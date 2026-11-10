package com.securex.feature.settings

import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HealthDataViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun reloadingInvalidatesAnEarlierDeletionConfirmation() = runTest {
        val repository = FakeHealthRepository().apply {
            saved.value = HealthSnapshot(1, "test", emptyList(), emptyList())
        }
        val viewModel = HealthDataViewModel(
            repository,
            RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
        )
        advanceUntilIdle()
        viewModel.requestClear()
        repository.readFailure = IllegalStateException()
        viewModel.retry()
        viewModel.confirmClear()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.confirm)
        assertEquals(0, repository.clears)
        assertTrue(viewModel.state.value.failed)
    }

    @Test fun failurePreservesDataAndRetryRequiresAnotherConfirmation() = runTest {
        val repository = FakeHealthRepository().apply {
            saved.value = HealthSnapshot(1, "test", emptyList(), emptyList())
            writeFailure = IllegalStateException()
        }
        val viewModel =
            HealthDataViewModel(
                repository,
                RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
            )
        advanceUntilIdle()
        viewModel.confirmClear()
        advanceUntilIdle()
        assertEquals(0, repository.clears)
        viewModel.requestClear()
        viewModel.confirmClear()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.failed)
        assertNotNull(repository.saved.value)
        repository.writeFailure = null
        viewModel.retry()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.confirm)
        viewModel.requestClear()
        viewModel.confirmClear()
        viewModel.confirmClear()
        advanceUntilIdle()
        assertEquals(1, repository.clears)
        assertFalse(viewModel.state.value.hasData)
    }

    @Test fun failedReadCannotAuthorizeDeletion() = runTest {
        val repository = FakeHealthRepository().apply { readFailure = IllegalStateException() }
        val viewModel =
            HealthDataViewModel(
                repository,
                RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
            )
        advanceUntilIdle()
        viewModel.requestClear()
        viewModel.confirmClear()
        advanceUntilIdle()
        assertEquals(0, repository.clears)
        assertTrue(viewModel.state.value.failed)
    }
}
