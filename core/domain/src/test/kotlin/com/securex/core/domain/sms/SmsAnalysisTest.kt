package com.securex.core.domain.sms

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.SmsLinkStatus
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SmsAnalysisTest {
    private val unavailable =
        ThreatSignal(
            Verdict.UNCERTAIN,
            Confidence.LOW,
            emptyList(),
            EngineInfo(EngineKind.UNAVAILABLE, "test")
        )
    private fun useCase(
        sms: SmsThreatDetector = object : SmsThreatDetector {
            override suspend fun analyze(message: String) = unavailable
        },
        url: UrlThreatDetector = object : UrlThreatDetector {
            override suspend fun analyze(url: String) = unavailable
        }
    ) = AnalyzeSmsUseCase(
        sms,
        AnalyzeUrlUseCase(url, RiskVerdictPolicy()),
        RiskVerdictPolicy(),
        SmsTextNormalizer(),
        SmsEvidenceRules(SmsTextNormalizer()),
        SmsUrlExtractor()
    )

    @Test fun `empty long and control text are rejected before detection`() = runTest {
        val detector = object : SmsThreatDetector {
            override suspend fun analyze(message: String): ThreatSignal = error("Must not run")
        }
        assertEquals(
            SmsAnalysisOutcome.InvalidInput(InvalidSmsReason.EMPTY),
            useCase(detector)(" \n")
        )
        assertEquals(
            SmsAnalysisOutcome.InvalidInput(InvalidSmsReason.TOO_LONG),
            useCase(detector)("x".repeat(6001))
        )
        assertEquals(
            SmsAnalysisOutcome.InvalidInput(InvalidSmsReason.INVALID_TEXT),
            useCase(detector)("hello\u0000")
        )
    }

    @Test fun `no model and no indicators means uncertain not cleared`() = runTest {
        val result = (useCase()("Lunch at noon?") as SmsAnalysisOutcome.Success).result
        assertEquals(Verdict.UNCERTAIN, result.verdict.verdict)
        assertEquals(Confidence.LOW, result.verdict.confidence)
        assertEquals(EngineKind.LOCAL_RULES, result.verdict.engine.kind)
    }

    @Test fun bilingualTakeoverAndTransferRequestsPrioritizeTheAction() = runTest {
        val scan = useCase()
        for ((message, expected) in listOf(
            "Urgent. Install AnyDesk and send your OTP" to EvidenceType.SMS_REMOTE_ACCESS,
            "نزّل برنامج اني ديسك على الموبايل" to EvidenceType.SMS_REMOTE_ACCESS,
            "Please allow remote control" to EvidenceType.SMS_REMOTE_ACCESS,
            "Transfer your savings to a safe account" to EvidenceType.SMS_MONEY_REDIRECTION,
            "حوّل فلوسك لحساب آمن" to EvidenceType.SMS_MONEY_REDIRECTION,
            "ابعتلي الكود اللي وصلك" to EvidenceType.SMS_OTP_REQUEST,
            "Read back your one-time code" to EvidenceType.SMS_OTP_REQUEST,
            "Share the O\u200BTP" to EvidenceType.SMS_OTP_REQUEST,
            "ابعت رقم الكارت" to EvidenceType.SMS_CREDENTIAL_REQUEST
        )) {
            val result = (scan(message) as SmsAnalysisOutcome.Success).result
            assertEquals(message, result.message)
            assertEquals(expected, result.verdict.evidence.first().type)
            assertEquals(Verdict.SUSPICIOUS, result.verdict.verdict)
            assertEquals(Confidence.LOW, result.verdict.confidence)
            assertEquals("sms-2", result.verdict.policyVersion)
        }
    }

    @Test fun warningsAndPlainMentionsDoNotEstablishARequest() {
        val rules = SmsEvidenceRules(SmsTextNormalizer())
        listOf(
            "Never share your verification code.",
            "Do not install AnyDesk",
            "لا تشارك رمز التحقق",
            "Your login code is ready",
            "TeamViewer update available",
            "Send the report. Your OTP will arrive later.",
            "Move the meeting to a safe location"
        ).forEach { assertTrue(rules.evaluate(it).isEmpty()) }
        assertEquals(
            EvidenceType.SMS_OTP_REQUEST,
            rules.evaluate("Never share your OTP. Reply with your login code.").single().type
        )
    }

    @Test fun `bilingual phrases emit explainable review indicators`() = runTest {
        val english = SmsEvidenceRules(
            SmsTextNormalizer()
        ).evaluate(
            "Urgent: we are your bank. Send the verification code. Enter your password. Pay immediately."
        ).map {
            it.type
        }
        assertTrue(
            english.containsAll(
                listOf(
                    EvidenceType.SMS_URGENCY,
                    EvidenceType.SMS_OTP_REQUEST,
                    EvidenceType.SMS_CREDENTIAL_REQUEST,
                    EvidenceType.SMS_PAYMENT_PRESSURE,
                    EvidenceType.SMS_IMPERSONATION
                )
            )
        )
        val arabic = (
            useCase()(
                "عاجل نحن البنك أَرْسِل رمز التحقق وأدخل كلمة المرور وادفع فورا"
            ) as SmsAnalysisOutcome.Success
            ).result
        assertEquals(Verdict.SUSPICIOUS, arabic.verdict.verdict)
        assertTrue(arabic.verdict.evidence.any { it.type == EvidenceType.SMS_OTP_REQUEST })
        assertEquals(Confidence.LOW, arabic.verdict.confidence)
    }

    @Test fun `urgency alone abstains and substring words do not match`() = runTest {
        assertEquals(
            Verdict.UNCERTAIN,
            (useCase()("Urgent meeting") as SmsAnalysisOutcome.Success).result.verdict.verdict
        )
        assertTrue(
            SmsEvidenceRules(SmsTextNormalizer()).evaluate("urgently repaying pinwheel").isEmpty()
        )
        assertTrue(
            SmsEvidenceRules(SmsTextNormalizer()).evaluate("sender verification code").isEmpty()
        )
        assertTrue(SmsEvidenceRules(SmsTextNormalizer()).evaluate("send mypassword").isEmpty())
    }

    @Test fun `normalization preserves display and URL bytes`() = runTest {
        val raw = "أَرْسِل رمز التحقق https://example.com/a?token=%2F"
        val result = (useCase()(raw) as SmsAnalysisOutcome.Success).result
        assertEquals(raw, result.message)
        assertEquals("https://example.com/a?token=%2F", result.links.single().result?.analyzedUrl)
        assertEquals("é", SmsTextNormalizer().normalize(" e\u0301 "))
    }

    @Test fun extractionBoundsDeduplicatesAndPreservesOmittedCoverage() = runTest {
        val text =
            (1..7).joinToString(" ") { "https://site$it.example/path" } +
                " https://site1.example/path"
        val result = (useCase()(text) as SmsAnalysisOutcome.Success).result
        assertEquals(5, result.links.size)
        assertEquals(2, result.omittedLinkCount)
        assertEquals(
            listOf("example.com", "https://other.example/a"),
            SmsUrlExtractor().extract("Visit example.com, or (https://other.example/a).").candidates
        )
        assertTrue(SmsUrlExtractor().extract("user@example.com").candidates.isEmpty())
        assertTrue(SmsUrlExtractor().extract("user@foo.example.com").candidates.isEmpty())
    }

    @Test fun `URL policy reused and suspicious link becomes message evidence`() = runTest {
        val result = (
            useCase()(
                "Visit https://paypal.account-review.example"
            ) as SmsAnalysisOutcome.Success
            ).result
        assertEquals(Verdict.SUSPICIOUS, result.links.single().result?.verdict?.verdict)
        assertEquals(Verdict.SUSPICIOUS, result.verdict.verdict)
        assertTrue(result.verdict.evidence.any { it.type == EvidenceType.SMS_SUSPICIOUS_LINK })
    }

    @Test fun failedLinksAndDetectorKeepLocalReasonsWithoutPassing() = runTest {
        val failSms = object : SmsThreatDetector {
            override suspend fun analyze(message: String): ThreatSignal = error("test")
        }
        val failUrl = object : UrlThreatDetector {
            override suspend fun analyze(url: String): ThreatSignal = error("test")
        }
        val result = (
            useCase(
                failSms,
                failUrl
            )(
                "Urgent https://example.com https://example.com:99999"
            ) as SmsAnalysisOutcome.Success
            ).result
        assertTrue(result.detectorFailed)
        assertEquals(
            listOf(SmsLinkStatus.FAILED, SmsLinkStatus.INVALID),
            result.links.map {
                it.status
            }
        )
        assertEquals(Verdict.UNCERTAIN, result.verdict.verdict)
    }

    @Test fun `cancellation propagates instead of returning failed evidence`() = runTest {
        val cancel = object : SmsThreatDetector {
            override suspend fun analyze(message: String): ThreatSignal =
                throw CancellationException()
        }
        try {
            useCase(cancel)("message")
            fail("Cancellation was swallowed")
        } catch (
            _: CancellationException
        ) { }
    }

    @Test fun `real clean model is gated by complete link coverage and local evidence`() {
        val policy = RiskVerdictPolicy()
        val clean = unavailable.copy(
            verdict = Verdict.NO_SIGNIFICANT_RISK,
            confidence = Confidence.HIGH,
            engine = EngineInfo(EngineKind.ON_DEVICE_MODEL, "test")
        )
        assertEquals(
            Verdict.NO_SIGNIFICANT_RISK,
            policy.toSmsVerdict(clean, emptyList(), false).verdict
        )
        assertEquals(Verdict.UNCERTAIN, policy.toSmsVerdict(clean, emptyList(), true).verdict)
        assertEquals(
            Verdict.UNCERTAIN,
            policy.toSmsVerdict(
                clean,
                listOf(Evidence(EvidenceType.SMS_URGENCY, EvidenceSource.HEURISTIC)),
                false
            ).verdict
        )
        assertEquals(
            Verdict.PHISHING,
            policy.toSmsVerdict(clean.copy(verdict = Verdict.PHISHING), emptyList(), true).verdict
        )
        assertEquals(
            Verdict.UNCERTAIN,
            policy.toSmsVerdict(
                clean.copy(engine = EngineInfo(EngineKind.DEVELOPMENT_STUB, "test")),
                emptyList(),
                false
            ).verdict
        )
    }
}
