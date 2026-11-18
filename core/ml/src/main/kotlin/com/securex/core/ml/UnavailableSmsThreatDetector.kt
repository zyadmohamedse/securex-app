package com.securex.core.ml

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import javax.inject.Inject

/** No inference simulation. The domain supplies explicitly limited phrase evidence. */
class UnavailableSmsThreatDetector @Inject constructor() : SmsThreatDetector {
    override suspend fun analyze(message: String) = ThreatSignal(
        Verdict.UNCERTAIN,
        Confidence.LOW,
        emptyList(),
        EngineInfo(EngineKind.UNAVAILABLE, "not-integrated")
    )
}
