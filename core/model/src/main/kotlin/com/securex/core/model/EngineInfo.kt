package com.securex.core.model

/**
 * Which detection engine produced a result, recorded for honesty and reproducibility (C-15).
 *
 * [version] is an opaque label such as "fake-url-0.1". It is never a model file name.
 */
data class EngineInfo(val kind: EngineKind, val version: String)

enum class EngineKind {
    /** Temporary development implementation. Results must be labeled as not real. */
    DEVELOPMENT_STUB,

    /** A real on-device model behind the detector interface. */
    ON_DEVICE_MODEL,
    LOCAL_RULES,
    UNAVAILABLE
}
