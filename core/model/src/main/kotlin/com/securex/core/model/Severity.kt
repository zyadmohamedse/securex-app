package com.securex.core.model

/** Potential impact if the user ignores the result. Independent of [Confidence] (C-07). */
enum class Severity {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL,
}
