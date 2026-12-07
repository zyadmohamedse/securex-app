package com.securex.core.domain.url

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.EvidenceType
import com.securex.core.model.ThreatSignal
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
import java.io.IOException
import java.time.Instant
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StrictUrlReputationTest {
    private val url = "https://example.com/path?q=fixture#local-fragment"

    @Test fun matchWarnsEvenWhenTheLocalModelDidNotWarn() = runTest {
        val lookup = Lookup(UrlReputationStatus.MATCH)
        val result = scan(lookup)
        assertEquals(listOf(url.substringBefore('#')), lookup.urls)
        assertEquals(Verdict.PHISHING, result.verdict.verdict)
        assertTrue(result.verdict.evidence.any { it.type == EvidenceType.URL_REPUTATION_MATCH })
    }

    @Test fun noMatchPreservesBothLocalOutcomes() = runTest {
        assertEquals(
            Verdict.PHISHING,
            scan(Lookup(UrlReputationStatus.NO_MATCH), Verdict.PHISHING).verdict.verdict
        )
        assertEquals(
            Verdict.NO_SIGNIFICANT_RISK,
            scan(Lookup(UrlReputationStatus.NO_MATCH)).verdict.verdict
        )
    }

    @Test fun outageKeepsLocalWarningAndReportsWeakEvidenceAsUncertain() = runTest {
        assertEquals(
            Verdict.PHISHING,
            scan(Lookup(UrlReputationStatus.UNAVAILABLE), Verdict.PHISHING).verdict.verdict
        )
        assertEquals(
            Verdict.UNCERTAIN,
            scan(Lookup(UrlReputationStatus.UNAVAILABLE)).verdict.verdict
        )
    }

    @Test fun adapterFailurePreservesLocalWarningAndLeavesQuotaUnknown() = runTest {
        val lookup = Lookup(failure = IOException())
        val useCase = analyzer(lookup, Verdict.PHISHING)
        val result = (useCase(url, online = true) as UrlAnalysisOutcome.Success).result

        assertEquals(Verdict.PHISHING, result.verdict.verdict)
        assertEquals(UrlReputationStatus.UNAVAILABLE, result.reputation?.status)
        assertNull(useCase.onlineQuota())
    }

    @Test fun adapterCancellationPropagatesFromBothOnlineOperations() = runTest {
        val cancelled = CancellationException()
        val useCase = analyzer(Lookup(failure = cancelled), Verdict.PHISHING)

        assertSame(cancelled, runCatching { useCase.onlineQuota() }.exceptionOrNull())
        assertSame(cancelled, runCatching { useCase(url, online = true) }.exceptionOrNull())
    }

    @Test fun exhaustedQuotaDoesNotSubmitUrlAndExpiredQuotaUsesBackendAgain() = runTest {
        val lookup = Lookup(UrlReputationStatus.NO_MATCH)
        val now = Instant.now().epochSecond
        val limited = scan(lookup, quota = UrlLookupQuota(50, 0, now + 60))
        assertEquals(Verdict.UNCERTAIN, limited.verdict.verdict)
        assertEquals(UrlReputationStatus.LIMIT_REACHED, limited.reputation?.status)
        assertTrue(lookup.urls.isEmpty())
        scan(lookup, quota = UrlLookupQuota(50, 0, now - 60))
        assertEquals(1, lookup.urls.size)
    }

    private suspend fun scan(
        lookup: Lookup,
        local: Verdict = Verdict.NO_SIGNIFICANT_RISK,
        quota: UrlLookupQuota? = null
    ): UrlAnalysisResult {
        val useCase = analyzer(lookup, local)
        return (
            useCase(
                url,
                online = true,
                cachedQuota = quota
            ) as UrlAnalysisOutcome.Success
            ).result
    }

    private fun analyzer(lookup: UrlReputationLookup, local: Verdict) = AnalyzeUrlUseCase(
        object : UrlThreatDetector {
            override suspend fun analyze(url: String) = ThreatSignal(
                local,
                Confidence.LOW,
                emptyList(),
                EngineInfo(EngineKind.ON_DEVICE_MODEL, "test")
            )
        },
        RiskVerdictPolicy(),
        reputation = lookup
    )

    private class Lookup(
        private val status: UrlReputationStatus = UrlReputationStatus.UNAVAILABLE,
        private val failure: Exception? = null
    ) : UrlReputationLookup {
        val urls = mutableListOf<String>()
        override val configured = true
        override suspend fun quota(): UrlLookupQuota? {
            failure?.let { throw it }
            return null
        }

        override suspend fun lookup(url: String): UrlReputation {
            urls += url
            failure?.let { throw it }
            return UrlReputation(status)
        }
    }
}
