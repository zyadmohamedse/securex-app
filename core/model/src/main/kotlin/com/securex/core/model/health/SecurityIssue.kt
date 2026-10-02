package com.securex.core.model.health

import com.securex.core.model.Evidence
import com.securex.core.model.Severity

/**
 * A persistent posture finding, such as "no secure lock screen" (Phase 0.5, C-03).
 *
 * Deterministic findings carry evidence, not a fake probabilistic confidence (C-08).
 * More fields (title codes, timestamps, actions) arrive with the health engine in Phase 5.
 */
data class SecurityIssue(
    val id: String,
    val domain: SecurityDomain,
    val severity: Severity,
    val evidence: List<Evidence>,
    val status: IssueStatus,
)

enum class IssueStatus {
    OPEN,
    RESOLVED,
    DISMISSED,
}
