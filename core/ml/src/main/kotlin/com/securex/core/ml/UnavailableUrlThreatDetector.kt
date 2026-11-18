package com.securex.core.ml

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import javax.inject.Inject

/** Explicit absence of a model. Does not simulate inference or inspect input. */
class UnavailableUrlThreatDetector @Inject constructor() : UrlThreatDetector {
    override suspend fun analyze(url: String) = ThreatSignal(
        Verdict.UNCERTAIN,
        Confidence.LOW,
        emptyList(),
        EngineInfo(EngineKind.UNAVAILABLE, "not-integrated")
    )
}
