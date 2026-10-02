package com.securex.feature.onboarding

import com.securex.core.testing.FakeUserPreferencesRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `completing onboarding saves the flag before navigating`() = runTest(mainDispatcherRule.testDispatcher) {
        val preferences = FakeUserPreferencesRepository()
        var navigated = false

        OnboardingViewModel(preferences).completeOnboarding { navigated = true }
        advanceUntilIdle()

        assertTrue(preferences.preferences.first().onboardingCompleted)
        assertTrue(navigated)
    }
}
