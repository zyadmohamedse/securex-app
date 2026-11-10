package com.securex.feature.onboarding

import com.securex.core.testing.FakeUserPreferencesRepository
import com.securex.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `completing onboarding saves the flag before navigating`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val preferences = FakeUserPreferencesRepository()
            var navigated = false

            OnboardingViewModel(preferences).completeOnboarding { navigated = true }
            advanceUntilIdle()

            assertTrue(preferences.preferences.first().onboardingCompleted)
            assertTrue(navigated)
        }

    @Test fun `failed save never navigates and retry succeeds`() = runTest {
        val preferences = FakeUserPreferencesRepository().apply {
            writeFailure = IOException("test")
        }
        val viewModel = OnboardingViewModel(preferences)
        var navigations = 0
        viewModel.completeOnboarding { navigations++ }
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.failed)
        assertFalse(preferences.preferences.first().onboardingCompleted)
        assertEquals(0, navigations)
        preferences.writeFailure = null
        viewModel.completeOnboarding { navigations++ }
        advanceUntilIdle()
        assertEquals(1, navigations)
    }

    @Test fun `repeated taps save and navigate once`() = runTest {
        val preferences = FakeUserPreferencesRepository().apply { writeDelayMillis = 100 }
        val viewModel = OnboardingViewModel(preferences)
        var navigations = 0
        repeat(3) { viewModel.completeOnboarding { navigations++ } }
        advanceUntilIdle()
        viewModel.completeOnboarding { navigations++ }
        advanceUntilIdle()
        assertEquals(1, preferences.onboardingWrites)
        assertEquals(1, navigations)
    }

    @Test fun `canceled save is not an error or navigation and releases tap guard`() = runTest {
        val preferences = FakeUserPreferencesRepository().apply {
            writeFailure =
                CancellationException("test")
        }
        val viewModel = OnboardingViewModel(preferences)
        var navigations = 0
        viewModel.completeOnboarding { navigations++ }
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.busy)
        assertFalse(viewModel.uiState.value.failed)
        assertEquals(0, navigations)
        preferences.writeFailure = null
        viewModel.completeOnboarding { navigations++ }
        advanceUntilIdle()
        assertEquals(1, navigations)
    }
}
