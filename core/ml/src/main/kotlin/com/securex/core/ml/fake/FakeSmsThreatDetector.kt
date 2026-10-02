package com.securex.core.ml.fake

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.model.ThreatSignal
import javax.inject.Inject

/** Development stand-in for the SMS model. Wired now, used by the SMS screen in Phase 4. */
class FakeSmsThreatDetector @Inject constructor() : SmsThreatDetector {
    override suspend fun analyze(message: String): ThreatSignal =
        FakeDetection.signalFor(message, engineVersion = "fake-sms-0.1")
}
