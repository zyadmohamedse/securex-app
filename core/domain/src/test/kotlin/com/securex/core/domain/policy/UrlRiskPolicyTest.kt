package com.securex.core.domain.policy

import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import org.junit.Assert.assertEquals
import org.junit.Test

class UrlRiskPolicyTest {
    private val policy = RiskVerdictPolicy()
    private fun signal(verdict: Verdict, kind: EngineKind = EngineKind.UNAVAILABLE) =
        ThreatSignal(verdict, Confidence.HIGH, emptyList(), EngineInfo(kind, "test"))
    private fun evidence(type: EvidenceType) = listOf(Evidence(type, EvidenceSource.HEURISTIC))

    @Test fun `missing model and stub cannot produce a safety or phishing claim`() {
        listOf(EngineKind.UNAVAILABLE, EngineKind.DEVELOPMENT_STUB).forEach { kind ->
            Verdict.entries.forEach { verdict ->
                val result = policy.toUrlVerdict(signal(verdict, kind), emptyList())
                assertEquals(Verdict.UNCERTAIN, result.verdict)
                assertEquals(Confidence.LOW, result.confidence)
                assertEquals(EngineKind.LOCAL_RULES, result.engine.kind)
            }
        }
    }

    @Test fun `weak indicators abstain and selected indicators request review`() {
        assertEquals(
            Verdict.UNCERTAIN,
            policy.toUrlVerdict(
                signal(Verdict.UNCERTAIN),
                evidence(EvidenceType.INTERNATIONALIZED_HOST)
            ).verdict
        )
        assertEquals(
            Verdict.SUSPICIOUS,
            policy.toUrlVerdict(
                signal(Verdict.UNCERTAIN),
                evidence(EvidenceType.USER_INFO_TRICK)
            ).verdict
        )
    }

    @Test fun `model clearance cannot override a review indicator`() {
        val result = policy.toUrlVerdict(
            signal(Verdict.NO_SIGNIFICANT_RISK, EngineKind.ON_DEVICE_MODEL),
            evidence(EvidenceType.USER_INFO_TRICK)
        )
        assertEquals(Verdict.SUSPICIOUS, result.verdict)
        assertEquals(Confidence.LOW, result.confidence)
    }
}
