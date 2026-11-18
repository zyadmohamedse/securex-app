package com.securex.feature.settings

import com.securex.core.testing.FakeUrlHistoryRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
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
}
