package com.securex.feature.settings

import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.testing.FakeUrlHistoryRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test fun `history defaults off and clear requires confirmation`() = runTest {
        val repository = FakeUrlHistoryRepository()
        val vm = HistoryViewModel(repository)
        runCurrent()
        assertFalse(vm.uiState.value.enabled)
        vm.confirmClear()
        assertEquals(0, repository.clearCalls)
        vm.requestClear()
        vm.cancelClear()
        vm.confirmClear()
        assertEquals(0, repository.clearCalls)
        vm.requestClear()
        vm.confirmClear()
        runCurrent()
        assertEquals(1, repository.clearCalls)
    }

    @Test fun `preference mutation failure is visible and recoverable`() = runTest {
        val repository = FakeUrlHistoryRepository()
        val vm = HistoryViewModel(repository)
        runCurrent()
        repository.fail = true
        vm.setEnabled(true)
        runCurrent()
        assertTrue(vm.uiState.value.failed)
        assertFalse(vm.uiState.value.enabled)
        repository.fail = false
        vm.retry()
        runCurrent()
        vm.setEnabled(true)
        runCurrent()
        assertTrue(vm.uiState.value.enabled)
        assertFalse(vm.uiState.value.failed)
    }

    @Test fun failedOptOutKeepsPriorChoiceAndBlocksFurtherMutationsUntilReload() = runTest {
        val repository = FakeUrlHistoryRepository().apply { enabled.value = true }
        val vm = HistoryViewModel(repository)
        runCurrent()
        repository.fail = true
        vm.setEnabled(false)
        runCurrent()
        assertTrue(vm.uiState.value.failedWrite)
        assertTrue(vm.uiState.value.enabled)
        repository.fail = false
        vm.requestClear()
        vm.confirmClear()
        vm.setEnabled(false)
        runCurrent()
        assertTrue(repository.enabled.value)
        assertEquals(0, repository.clearCalls)
        vm.retry()
        runCurrent()
        vm.setEnabled(false)
        runCurrent()
        assertFalse(repository.enabled.value)
    }

    @Test fun retryInvalidatesPendingDeletionAndClearingDoesNotChangeConsent() = runTest {
        val repository = FakeUrlHistoryRepository().apply { enabled.value = true }
        val vm = HistoryViewModel(repository)
        runCurrent()
        vm.requestClear()
        vm.retry()
        runCurrent()
        vm.confirmClear()
        runCurrent()
        assertEquals(0, repository.clearCalls)
        vm.requestClear()
        vm.confirmClear()
        vm.confirmClear()
        runCurrent()
        assertEquals(1, repository.clearCalls)
        assertTrue(vm.uiState.value.cleared)
        assertTrue(repository.enabled.value)
    }

    @Test fun consentReadFailureDropsAnEarlierOptInAndPendingDeletion() = runTest {
        val storage = FakeUrlHistoryRepository().apply { enabled.value = true }
        val repository = object : UrlHistoryRepository by storage {
            override val enabled: Flow<Boolean> = flow {
                storage.enabled.collect {
                    if (!it) error("Test read failure")
                    emit(it)
                }
            }
        }
        val vm = HistoryViewModel(repository)
        runCurrent()
        assertTrue(vm.uiState.value.enabled)
        vm.requestClear()
        storage.enabled.value = false
        runCurrent()
        assertFalse(vm.uiState.value.enabled)
        assertFalse(vm.uiState.value.confirmClear)
        assertFalse(vm.uiState.value.consentKnown)
        assertTrue(vm.uiState.value.failed)
        vm.confirmClear()
        vm.setEnabled(true)
        runCurrent()
        assertEquals(0, storage.clearCalls)
        assertFalse(storage.enabled.value)
    }
}
