package com.securex.core.domain.policy

import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.RecommendedAction
import com.securex.core.model.Severity
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskVerdictPolicyTest {

    private val policy = RiskVerdictPolicy()

    private fun signal(verdict: Verdict, kind: EngineKind = EngineKind.ON_DEVICE_MODEL) =
        ThreatSignal(verdict, Confidence.MEDIUM, emptyList(), EngineInfo(kind, "test"))

    @Test
    fun `phishing is high severity and tells the user not to open`() {
        val result = policy.toVerdict(signal(Verdict.PHISHING))
        assertEquals(Severity.HIGH, result.severity)
        assertTrue(RecommendedAction.DO_NOT_OPEN in result.recommendedActions)
    }

    @Test
    fun `every verdict gets at least one recommended action`() {
        Verdict.entries.forEach { verdict ->
            assertTrue(
                verdict.name,
                policy.toVerdict(signal(verdict)).recommendedActions.isNotEmpty()
            )
        }
    }

    @Test
    fun `policy version and development label are carried through`() {
        val result = policy.toVerdict(signal(Verdict.UNCERTAIN, EngineKind.DEVELOPMENT_STUB))
        assertEquals(RiskVerdictPolicy.POLICY_VERSION, result.policyVersion)
        assertTrue(result.isDevelopmentResult)
    }
}
