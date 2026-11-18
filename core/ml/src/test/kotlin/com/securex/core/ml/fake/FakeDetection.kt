package com.securex.core.ml.fake

import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import kotlinx.coroutines.delay

/**
 * Shared behavior of the development detectors. This is NOT detection logic.
 *
 * By default the fakes answer UNCERTAIN: they did not really analyze anything, so claiming
 * "no risk" would be dishonest. Trigger words let developers and demos reach every UI state:
 *
 * | Input contains     | Fake result                         |
 * |--------------------|-------------------------------------|
 * | `test-error`       | throws (shows the error state)      |
 * | `test-phishing`    | PHISHING                            |
 * | `test-suspicious`  | SUSPICIOUS                          |
 * | `test-clean`       | NO_SIGNIFICANT_RISK                 |
 * | anything else      | UNCERTAIN                           |
 */
internal object FakeDetection {

    /** Simulated processing time, so the loading state is visible. */
    private const val SIMULATED_LATENCY_MS = 700L

    suspend fun signalFor(input: String, engineVersion: String): ThreatSignal {
        delay(SIMULATED_LATENCY_MS)
        val text = input.lowercase()
        if ("test-error" in text) error("Simulated detector failure (development stub)")

        val (verdict, confidence) = when {
            "test-phishing" in text -> Verdict.PHISHING to Confidence.HIGH
            "test-suspicious" in text -> Verdict.SUSPICIOUS to Confidence.MEDIUM
            "test-clean" in text -> Verdict.NO_SIGNIFICANT_RISK to Confidence.MEDIUM
            else -> Verdict.UNCERTAIN to Confidence.LOW
        }
        return ThreatSignal(
            verdict = verdict,
            confidence = confidence,
            evidence = listOf(
                Evidence(EvidenceType.DEVELOPMENT_PLACEHOLDER, EvidenceSource.DEVELOPMENT_STUB)
            ),
            engine = EngineInfo(EngineKind.DEVELOPMENT_STUB, engineVersion)
        )
    }
}
