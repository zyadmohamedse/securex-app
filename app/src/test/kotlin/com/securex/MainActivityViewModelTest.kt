package com.securex

import com.securex.core.model.preferences.UserPreferences
import com.securex.core.testing.FakeUserPreferencesRepository
import com.securex.core.testing.MainDispatcherRule
import com.securex.share.SharedAnalysisInput
import com.securex.share.SharedAnalysisKind
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainActivityViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test fun `read failure exits loading and retry uses real stored preferences`() = runTest {
        val repository = FakeUserPreferencesRepository(UserPreferences(onboardingCompleted = true))
        repository.readFailure = IOException("test")
        val viewModel = MainActivityViewModel(repository)
        runCurrent()
        assertEquals(MainUiState.Failed, viewModel.uiState.value)
        repository.readFailure = null
        viewModel.retryPreferences()
        runCurrent()
        assertEquals(
            MainUiState.Ready(UserPreferences(onboardingCompleted = true)),
            viewModel.uiState.value
        )
    }

    @Test fun `pending share survives read failure and is consumed explicitly`() = runTest {
        val repository = FakeUserPreferencesRepository().apply { readFailure = IOException("test") }
        val viewModel = MainActivityViewModel(repository)
        val input = SharedAnalysisInput(1, SharedAnalysisKind.SMS, "test message")
        viewModel.enqueueShare(input)
        runCurrent()
        assertEquals(input, viewModel.sharedInput.value)
        viewModel.consumeShare()
        assertNull(viewModel.sharedInput.value)
    }

    @Test fun `cancellation is not a storage failure`() = runTest {
        val repository = FakeUserPreferencesRepository().apply {
            readFailure =
                CancellationException()
        }
        val viewModel = MainActivityViewModel(repository)
        runCurrent()
        assertEquals(MainUiState.Loading, viewModel.uiState.value)
    }
}
