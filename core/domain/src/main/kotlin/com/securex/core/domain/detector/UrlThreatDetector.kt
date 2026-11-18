package com.securex.core.domain.detector

import com.securex.core.model.ThreatSignal

/**
 * PORT: the domain's contract for "something that can judge a URL".
 *
 * The domain only knows this interface. core:ml provides the implementation:
 * an unavailable detector today, an on-device ML model later. Nothing that depends on this interface
 * changes when the implementation is swapped.
 *
 * Implementations must be main-safe (do heavy work on a background dispatcher)
 * and must never send the URL off the device.
 */
interface UrlThreatDetector {
    suspend fun analyze(url: String): ThreatSignal
}
