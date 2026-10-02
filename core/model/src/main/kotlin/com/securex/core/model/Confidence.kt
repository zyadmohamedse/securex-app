package com.securex.core.model

/**
 * How strongly the evidence supports an inferred verdict.
 *
 * Qualitative on purpose: a raw model probability is not a calibrated confidence (S-05, C-09),
 * and probabilities must never reach the UI.
 */
enum class Confidence {
    LOW,
    MEDIUM,
    HIGH,
}
