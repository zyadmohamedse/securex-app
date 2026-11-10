package com.securex.core.ml.fake

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.model.ThreatSignal
import javax.inject.Inject

/** Historical test fixture only. Production binds UnavailableSmsThreatDetector. */
class FakeSmsThreatDetector @Inject constructor() : SmsThreatDetector {
    override suspend fun analyze(message: String): ThreatSignal =
        FakeDetection.signalFor(message, engineVersion = "fake-sms-0.1")
}
