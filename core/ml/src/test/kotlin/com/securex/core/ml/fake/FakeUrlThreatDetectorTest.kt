package com.securex.core.ml.fake

import com.securex.core.model.EngineKind
import com.securex.core.model.Verdict
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeUrlThreatDetectorTest {

    private val detector = FakeUrlThreatDetector()

    @Test
    fun `ordinary input is UNCERTAIN and labeled as a development stub`() = runTest {
        val signal = detector.analyze("https://example.com")
        assertEquals(Verdict.UNCERTAIN, signal.verdict)
        assertEquals(EngineKind.DEVELOPMENT_STUB, signal.engine.kind)
    }

    @Test
    fun `trigger words reach every verdict`() = runTest {
        assertEquals(Verdict.PHISHING, detector.analyze("https://test-phishing.example").verdict)
        assertEquals(
            Verdict.SUSPICIOUS,
            detector.analyze("https://test-suspicious.example").verdict
        )
        assertEquals(
            Verdict.NO_SIGNIFICANT_RISK,
            detector.analyze("https://test-clean.example").verdict
        )
    }

    @Test
    fun `error trigger simulates a detector failure`() = runTest {
        val failure = runCatching {
            detector.analyze("https://test-error.example")
        }.exceptionOrNull()
        assertTrue(failure is IllegalStateException)
    }
}
