package com.securex.feature.urlscanner

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.UrlAnalysisProgress
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.testing.FakeUrlHistoryRepository
import com.securex.core.testing.FakeUrlThreatDetector
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
@OptIn(ExperimentalCoroutinesApi::class)
class UrlScannerViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val history = FakeUrlHistoryRepository()
    private val detector = FakeUrlThreatDetector(delayMillis = 100)
    private fun viewModel() =
        UrlScannerViewModel(AnalyzeUrlUseCase(detector, RiskVerdictPolicy()), history)

    @Test fun `starts idle and moves through loading to real rules result`() = runTest {
        val vm = viewModel()
        assertEquals(UrlScannerUiState.Idle, vm.uiState.value)
        vm.analyze("https://example.com")
        runCurrent()
        assertEquals(
            UrlScannerUiState.Loading(
                UrlAnalysisProgress(UrlAnalysisStage.LOCAL_ANALYSIS, "example.com")
            ),
            vm.uiState.value
        )
        advanceUntilIdle()
        assertTrue(vm.uiState.value is UrlScannerUiState.Success)
        assertTrue(history.recorded.isEmpty())
    }

    @Test fun `invalid input is typed and never recorded`() = runTest {
        val vm = viewModel()
        vm.analyze("")
        advanceUntilIdle()
        assertEquals(UrlScannerUiState.Error(UrlScannerError.EMPTY_INPUT), vm.uiState.value)
        vm.onInputChanged("example.com")
        assertEquals(UrlScannerUiState.Idle, vm.uiState.value)
        assertTrue(detector.inputs.isEmpty())
    }

    @Test fun `detector failure is explicit`() = runTest {
        detector.fail = true
        val vm = viewModel()
        vm.analyze("example.com")
        advanceUntilIdle()
        assertEquals(UrlScannerUiState.Error(UrlScannerError.ANALYSIS_FAILED), vm.uiState.value)
    }

    @Test fun `history failure preserves analysis and reports save failure`() = runTest {
        history.fail = true
        val vm = viewModel()
        vm.analyze("example.com")
        advanceUntilIdle()
        assertTrue((vm.uiState.value as UrlScannerUiState.Success).historyFailed)
    }

    @Test fun `editing cancels stale analysis`() = runTest {
        val vm = viewModel()
        vm.analyze("example.com")
        runCurrent()
        vm.onInputChanged("new.example.com")
        advanceUntilIdle()
        assertEquals(UrlScannerUiState.Idle, vm.uiState.value)
        assertTrue(history.recorded.isEmpty())
    }

    @Test fun lateNonCooperativeDetectorCannotPublishOrRecordAfterEditing() = runTest {
        history.enabled.value = true
        val delayed = object : UrlThreatDetector {
            override suspend fun analyze(url: String) = withContext(NonCancellable) {
                delay(100)
                detector.signal
            }
        }
        val vm = UrlScannerViewModel(AnalyzeUrlUseCase(delayed, RiskVerdictPolicy()), history)
        vm.analyze("example.com")
        runCurrent()
        vm.onInputChanged("new.example.com")
        advanceUntilIdle()
        assertEquals(UrlScannerUiState.Idle, vm.uiState.value)
        assertEquals("new.example.com", vm.input.value)
        assertTrue(history.recorded.isEmpty())
    }

    @Test fun `share and QR require confirmation and non URL QR is explicit`() = runTest {
        val vm = viewModel()
        vm.acceptExternal("https://example.com")
        assertEquals("https://example.com", vm.input.value)
        assertTrue(detector.inputs.isEmpty())
        vm.acceptExternal("https://trusted.example@example.com/account", fromQr = true)
        val decoded = vm.uiState.value as UrlScannerUiState.Decoded
        assertEquals("example.com", decoded.host)
        assertEquals("example.com", vm.inputHost.value)
        assertTrue(detector.inputs.isEmpty())
        vm.analyze(vm.input.value)
        runCurrent()
        vm.returnToDraft()
        advanceUntilIdle()
        assertEquals(decoded, vm.uiState.value)
        vm.startQr()
        vm.acceptExternal("WIFI:T:WPA;S:test;;", fromQr = true)
        assertFalse(vm.scanning.value)
        assertEquals(UrlScannerUiState.Error(UrlScannerError.NON_URL_QR), vm.uiState.value)
        vm.acceptExternal(null)
        assertEquals(UrlScannerUiState.Error(UrlScannerError.INVALID_SHARE), vm.uiState.value)
    }
}
