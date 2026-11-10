package com.securex.core.testing

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import kotlinx.coroutines.delay

/** Test fixture only, never bound by production DI. */
class FakeSmsThreatDetector(
    var signal: ThreatSignal =
        ThreatSignal(
            Verdict.UNCERTAIN,
            Confidence.LOW,
            emptyList(),
            EngineInfo(EngineKind.UNAVAILABLE, "test")
        ),
    var fail: Boolean = false,
    var delayMillis: Long = 0
) : SmsThreatDetector {
    val inputs = mutableListOf<String>()
    override suspend fun analyze(message: String): ThreatSignal {
        inputs += message
        delay(delayMillis)
        if (fail) error("Test detector failure")
        return signal
    }
}
