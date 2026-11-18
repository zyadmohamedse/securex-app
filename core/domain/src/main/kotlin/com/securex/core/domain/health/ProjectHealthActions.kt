package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import javax.inject.Inject

data class HealthActionItem(val issue: SecurityIssue, val reconfirmed: Boolean)

data class HealthActions(val findings: List<HealthActionItem>, val unassessed: List<HealthCheckId>)

/** Read-only projection; no status store, invented risk weights or content verdict inputs. */
class ProjectHealthActions @Inject constructor() {
    operator fun invoke(snapshot: HealthSnapshot): HealthActions {
        val checks = snapshot.checks.map { it.normalizedForAssessment() }.associateBy { it.id }
        val findings = snapshot.issues.filter {
            it.status == IssueStatus.OPEN && it.checkId != null
        }
            .groupBy { it.id }
            .map { (_, duplicates) ->
                duplicates.maxWith(
                    compareBy<SecurityIssue> { it.observedAtMillis }
                        .thenBy { it.severity.ordinal }
                )
            }
            .sortedWith(
                compareByDescending<SecurityIssue> { it.severity.ordinal }
                    .thenByDescending { it.observedAtMillis }.thenBy { it.id }
            )
            .map { issue ->
                HealthActionItem(issue = issue, reconfirmed = snapshot.isReconfirmed(issue))
            }
        val unassessed = HealthCheckId.entries.filter { id ->
            val check = checks[id]
            check == null || (
                check.availability != CapabilityAvailability.AVAILABLE &&
                    check.availability != CapabilityAvailability.LIMITED
                ) || !check.outcome.isAssessed
        }
        return HealthActions(findings = findings, unassessed = unassessed)
    }
}

/** Presentation of recorded evidence only; does not resolve or mutate findings. */
fun HealthSnapshot.isReconfirmed(issue: SecurityIssue): Boolean {
    val check = checks.firstOrNull { it.id == issue.checkId }?.normalizedForAssessment()
    val available = check?.availability == CapabilityAvailability.AVAILABLE ||
        check?.availability == CapabilityAvailability.LIMITED
    return issue.status == IssueStatus.OPEN && available &&
        (check?.outcome == CheckOutcome.FAIL || check?.outcome == CheckOutcome.WARNING) &&
        issue.observedAtMillis == checkedAtMillis
}
