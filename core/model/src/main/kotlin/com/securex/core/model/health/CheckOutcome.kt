package com.securex.core.model.health

/**
 * What a check FOUND. Kept separate from [CapabilityAvailability] (C-12).
 * A check that could not run is [NOT_ASSESSED] and never counts as passing (C-13).
 */
enum class CheckOutcome {
    PASS,
    WARNING,
    FAIL,
    NOT_APPLICABLE,
    NOT_ASSESSED,
}
