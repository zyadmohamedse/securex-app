package com.securex.core.domain.url

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyzeUrlUseCaseTest {

    /** A test double we fully control: it returns [verdict], or throws when [fail] is true. */
    private class TestDetector(
        private val verdict: Verdict = Verdict.SUSPICIOUS,
        private val fail: Boolean = false
    ) : UrlThreatDetector {
        var called = false

        override suspend fun analyze(url: String): ThreatSignal {
            called = true
            if (fail) error("detector crashed")
            return ThreatSignal(
                verdict,
                Confidence.HIGH,
                emptyList(),
                EngineInfo(EngineKind.ON_DEVICE_MODEL, "test")
            )
        }
    }

    private fun useCase(detector: UrlThreatDetector) =
        AnalyzeUrlUseCase(detector, RiskVerdictPolicy())

    @Test
    fun `valid url returns the policy verdict`() = runTest {
        val outcome = useCase(TestDetector(Verdict.PHISHING))("  https://example.com/login  ")

        assertTrue(outcome is UrlAnalysisOutcome.Success)
        val result = (outcome as UrlAnalysisOutcome.Success).result
        assertEquals("https://example.com/login", result.analyzedUrl)
        assertEquals(Verdict.PHISHING, result.verdict.verdict)
    }

    @Test
    fun `url without scheme is accepted`() = runTest {
        assertTrue(useCase(TestDetector())("example.com/verify") is UrlAnalysisOutcome.Success)
    }

    @Test
    fun `invalid inputs never reach the detector`() = runTest {
        val cases = mapOf(
            "" to InvalidUrlReason.EMPTY,
            "   " to InvalidUrlReason.EMPTY,
            "not a url" to InvalidUrlReason.NOT_A_URL,
            "localhost" to InvalidUrlReason.NOT_A_URL,
            "javascript:alert(1)" to InvalidUrlReason.UNSUPPORTED_SCHEME,
            "ftp://example.com" to InvalidUrlReason.UNSUPPORTED_SCHEME,
            "https://example.com/" + "a".repeat(AnalyzeUrlUseCase.MAX_URL_LENGTH) to
                InvalidUrlReason.TOO_LONG
        )
        for ((input, expected) in cases) {
            val detector = TestDetector()
            assertEquals(
                "input: $input",
                UrlAnalysisOutcome.InvalidInput(expected),
                useCase(detector)(input)
            )
            assertFalse(detector.called)
        }
    }

    @Test
    fun `detector failure becomes an explicit failure, not a fake result`() = runTest {
        assertEquals(
            UrlAnalysisOutcome.AnalysisFailed,
            useCase(TestDetector(fail = true))("https://example.com")
        )
    }
}
