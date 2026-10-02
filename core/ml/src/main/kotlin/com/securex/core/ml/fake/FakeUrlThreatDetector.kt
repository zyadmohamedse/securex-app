package com.securex.core.ml.fake

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.model.ThreatSignal
import javax.inject.Inject

/**
 * Development stand-in for the URL model. Replaced by the real on-device model later
 * by changing ONE line in [com.securex.core.ml.di.DetectorModule]. See [FakeDetection].
 */
class FakeUrlThreatDetector @Inject constructor() : UrlThreatDetector {
    override suspend fun analyze(url: String): ThreatSignal =
        FakeDetection.signalFor(url, engineVersion = "fake-url-0.1")
}
