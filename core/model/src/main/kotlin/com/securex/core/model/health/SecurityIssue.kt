package com.securex.core.model.health

import com.securex.core.model.Evidence
import com.securex.core.model.Severity

/**
 * A persistent posture finding, such as "no secure lock screen" (Phase 0.5, C-03).
 *
 * Deterministic findings carry evidence, not a fake probabilistic confidence (C-08).
 * Health findings link to a typed check code and observed time; no probabilistic confidence is invented.
 */
data class SecurityIssue(
    val id: String,
    val domain: SecurityDomain,
    val severity: Severity,
    val evidence: List<Evidence>,
    val status: IssueStatus,
    val checkId: HealthCheckId? = null,
    val observedAtMillis: Long = 0,
    val action: HealthAction = HealthAction.SYSTEM_SETTINGS
)

enum class IssueStatus {
    OPEN,
    RESOLVED,
    DISMISSED
}
