package com.securex.core.domain.detector

import com.securex.core.model.ThreatSignal

/**
 * PORT: the domain's contract for "something that can judge a message's text".
 *
 * Acquisition (paste, share) is separate from analysis (Phase 0.5, S-19): this interface
 * only receives text. Implementations must never log, persist or upload the message.
 * Implementations must be main-safe, moving heavy work to a background dispatcher,
 * and must cooperate with coroutine cancellation.
 */
interface SmsThreatDetector {
    suspend fun analyze(message: String): ThreatSignal
}
