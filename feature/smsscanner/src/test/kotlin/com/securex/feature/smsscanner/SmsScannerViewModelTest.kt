package com.securex.feature.smsscanner

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.sms.AnalyzeSmsUseCase
import com.securex.core.domain.sms.InvalidSmsReason
import com.securex.core.domain.sms.SmsEvidenceRules
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.domain.sms.SmsUrlExtractor
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.testing.FakeSmsThreatDetector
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
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SmsScannerViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val detector = FakeSmsThreatDetector(delayMillis = 100)
    private fun viewModel() = SmsScannerViewModel(
        AnalyzeSmsUseCase(
            detector,
            AnalyzeUrlUseCase(FakeUrlThreatDetector(), RiskVerdictPolicy()),
            RiskVerdictPolicy(),
            SmsTextNormalizer(),
            SmsEvidenceRules(SmsTextNormalizer()),
            SmsUrlExtractor()
        )
    )

    @Test fun `prefill never analyzes without confirmation`() = runTest {
        val vm = viewModel()
        vm.acceptExternal("hello")
        assertEquals("hello", vm.input.value)
        assertTrue(detector.inputs.isEmpty())
        vm.analyze()
        runCurrent()
        assertEquals(SmsScannerUiState.Loading(), vm.uiState.value)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is SmsScannerUiState.Success)
    }

    @Test fun `editing cancels stale work and clear removes sensitive state`() = runTest {
        val vm = viewModel()
        vm.onInputChanged("secret")
        vm.analyze()
        runCurrent()
        vm.onInputChanged("new")
        advanceUntilIdle()
        assertEquals(SmsScannerUiState.Idle, vm.uiState.value)
        vm.analyze()
        advanceUntilIdle()
        vm.clear()
        assertEquals("", vm.input.value)
        assertEquals(SmsScannerUiState.Idle, vm.uiState.value)
    }

    @Test fun lateNonCooperativeDetectorCannotRestoreAClearedMessage() = runTest {
        val delayed = object : SmsThreatDetector {
            override suspend fun analyze(message: String) = withContext(NonCancellable) {
                delay(100)
                detector.signal
            }
        }
        val vm = SmsScannerViewModel(
            AnalyzeSmsUseCase(
                delayed,
                AnalyzeUrlUseCase(FakeUrlThreatDetector(), RiskVerdictPolicy()),
                RiskVerdictPolicy(),
                SmsTextNormalizer(),
                SmsEvidenceRules(SmsTextNormalizer()),
                SmsUrlExtractor()
            )
        )
        vm.onInputChanged("synthetic message")
        vm.analyze()
        runCurrent()
        vm.clear()
        advanceUntilIdle()
        assertEquals("", vm.input.value)
        assertEquals(SmsScannerUiState.Idle, vm.uiState.value)
    }

    @Test fun `oversize and rejected share are explicit`() = runTest {
        val vm = viewModel()
        vm.onInputChanged("x".repeat(8000))
        assertEquals(6001, vm.input.value.length)
        vm.analyze()
        advanceUntilIdle()
        assertEquals(SmsScannerUiState.Error(InvalidSmsReason.TOO_LONG), vm.uiState.value)
        vm.acceptExternal(null)
        assertEquals(SmsScannerUiState.Error(invalidShare = true), vm.uiState.value)
        assertEquals("", vm.input.value)
        assertTrue(detector.inputs.isEmpty())
    }

    @Test fun `detector failure remains a visible partial result`() = runTest {
        detector.fail = true
        val vm = viewModel()
        vm.onInputChanged("Send your password")
        vm.analyze()
        advanceUntilIdle()
        assertTrue((vm.uiState.value as SmsScannerUiState.Success).result.detectorFailed)
    }
}
