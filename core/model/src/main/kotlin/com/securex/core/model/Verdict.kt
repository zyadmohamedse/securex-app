package com.securex.core.model

/**
 * The user-facing conclusion of an on-demand analysis (URL, QR, SMS).
 *
 * There is deliberately no `SAFE` value: SecureX never promises absolute safety
 * (Phase 0.5, C-11 / U-08). The best possible answer is "no significant risk detected".
 */
enum class Verdict {
    NO_SIGNIFICANT_RISK,
    SUSPICIOUS,
    PHISHING,

    /** Evidence was insufficient or contradictory, so SecureX abstains (S-14, C-10). */
    UNCERTAIN,
}
