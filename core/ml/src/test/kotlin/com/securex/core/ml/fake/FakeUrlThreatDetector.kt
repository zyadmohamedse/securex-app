package com.securex.core.ml.fake

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.model.ThreatSignal
import javax.inject.Inject

/**
 * Historical test fixture only. Production binds UnavailableUrlThreatDetector;
 * later real-model integration changes DetectorModule, not this fixture.
 */
class FakeUrlThreatDetector @Inject constructor() : UrlThreatDetector {
    override suspend fun analyze(url: String): ThreatSignal =
        FakeDetection.signalFor(url, engineVersion = "fake-url-0.1")
}
