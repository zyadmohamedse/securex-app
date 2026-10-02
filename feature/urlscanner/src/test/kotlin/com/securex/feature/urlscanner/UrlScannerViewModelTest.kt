package com.securex.feature.urlscanner

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UrlScannerViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    /** ViewModels launch on the "main" dispatcher, so tests replace it with a controllable one. */
    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private class TestDetector(private val fail: Boolean = false) : UrlThreatDetector {
        override suspend fun analyze(url: String): ThreatSignal {
            delay(100)
            if (fail) error("boom")
            return ThreatSignal(Verdict.SUSPICIOUS, Confidence.MEDIUM, emptyList(), EngineInfo(EngineKind.ON_DEVICE_MODEL, "t"))
        }
    }

    private fun viewModel(detector: UrlThreatDetector = TestDetector()) =
        UrlScannerViewModel(AnalyzeUrlUseCase(detector, RiskVerdictPolicy()))

    @Test
    fun `starts idle`() {
        assertEquals(UrlScannerUiState.Idle, viewModel().uiState.value)
    }

    @Test
    fun `analyze goes Loading then Success`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.analyze("https://example.com")
        dispatcher.scheduler.runCurrent()
        assertEquals(UrlScannerUiState.Loading, vm.uiState.value)

        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is UrlScannerUiState.Success)
        assertEquals(Verdict.SUSPICIOUS, (state as UrlScannerUiState.Success).result.verdict.verdict)
    }

    @Test
    fun `invalid input shows a typed error`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.analyze("   ")
        advanceUntilIdle()
        assertEquals(UrlScannerUiState.Error(UrlScannerError.EMPTY_INPUT), vm.uiState.value)
    }

    @Test
    fun `detector failure shows analysis failed`() = runTest(dispatcher) {
        val vm = viewModel(TestDetector(fail = true))
        vm.analyze("https://example.com")
        advanceUntilIdle()
        assertEquals(UrlScannerUiState.Error(UrlScannerError.ANALYSIS_FAILED), vm.uiState.value)
    }

    @Test
    fun `editing input clears an error`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.analyze("")
        advanceUntilIdle()
        vm.onInputChanged()
        assertEquals(UrlScannerUiState.Idle, vm.uiState.value)
    }
}
