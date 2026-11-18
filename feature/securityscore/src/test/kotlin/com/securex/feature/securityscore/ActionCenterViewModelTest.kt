package com.securex.feature.securityscore

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActionCenterViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun readErrorRetryEmptyAssessmentAndDeletionAreDistinctWithoutWriting() = runTest {
        val repository = FakeHealthRepository().apply { readFailure = IllegalStateException() }
        val viewModel =
            ActionCenterViewModel(repository, CalculateSecurityHealth(), ProjectHealthActions())
        advanceUntilIdle()
        assertTrue(viewModel.state.value.health.failed)
        assertNull(viewModel.state.value.actions)
        repository.readFailure = null
        viewModel.retry()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.health.failed)
        assertNull(viewModel.state.value.actions)
        repository.saved.value = HealthSnapshot(100, "test", emptyList(), emptyList())
        advanceUntilIdle()
        assertTrue(viewModel.state.value.actions!!.findings.isEmpty())
        assertTrue(viewModel.state.value.actions!!.unassessed.isNotEmpty())
        repository.clear()
        advanceUntilIdle()
        assertNull(viewModel.state.value.actions)
        assertEquals(0, repository.writes)
    }

    @Test fun cancelledReadDoesNotBecomeAnErrorAndTimelineRetryRecovers() = runTest {
        val repository = FakeHealthRepository().apply { readFailure = CancellationException() }
        val actions =
            ActionCenterViewModel(repository, CalculateSecurityHealth(), ProjectHealthActions())
        advanceUntilIdle()
        assertFalse(actions.state.value.health.failed)
        repository.readFailure = IllegalStateException()
        val timeline = HealthTimelineViewModel(repository)
        advanceUntilIdle()
        assertTrue(timeline.state.value.failed)
        repository.readFailure = null
        timeline.retry()
        advanceUntilIdle()
        assertFalse(timeline.state.value.failed)
        assertFalse(timeline.state.value.loading)
        assertTrue(timeline.state.value.events.isEmpty())
    }
}
