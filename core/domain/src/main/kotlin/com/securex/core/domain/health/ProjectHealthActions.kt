package com.securex.core.domain.health

import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthActionItem
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import javax.inject.Inject

private val contextObservations = setOf(
    HealthObservation.OBSERVED_COUNT,
    HealthObservation.INFORMATION,
    HealthObservation.ENABLED,
    HealthObservation.DISABLED
)
private val priority = listOf(
    HealthCheckId.SECURE_LOCK,
    HealthCheckId.STORAGE_ENCRYPTION,
    HealthCheckId.WIFI_SECURITY
)
private val assistance = listOf(HealthCheckId.CAPTIVE_PORTAL, HealthCheckId.VALIDATED_CONNECTIVITY)
private val optional = listOf(HealthCheckId.USB_DEBUGGING, HealthCheckId.DEVELOPER_OPTIONS)
private val decisions = priority + optional

/** A read-only interpretation of one committed snapshot. Never infer resolution on read. */
class ProjectHealthActions @Inject constructor() {
    operator fun invoke(snapshot: HealthSnapshot): HealthActions {
        val evidence = snapshot.uniqueReadings().mapValues { it.value.asCurrentEvidence() }
        val issues = snapshot.issues.filter {
            it.status == IssueStatus.OPEN && it.checkId?.domain == it.domain
        }.groupBy { requireNotNull(it.checkId) }.mapValues { (id, duplicates) ->
            val issue = duplicates.maxWith(
                compareBy<SecurityIssue> { it.observedAtMillis }
                    .thenBy { it.severity.ordinal }
                    .thenByDescending { it.id }
            )
            HealthActionItem(
                issue = issue,
                reconfirmed = snapshot.confirms(issue, evidence[id])
            )
        }
        // A warning without its matching coded issue cannot support either a route or an all-clear.
        val consistent = evidence.filter { (id, check) ->
            (check.outcome != CheckOutcome.WARNING && check.outcome != CheckOutcome.FAIL) ||
                issues[id]?.reconfirmed == true
        }
        val ids = HealthCheckId.entries
        val concerns = priority.mapNotNull(issues::get)
        // Keep raw connection outcomes for help and history, outside security decisions.
        val assessed = decisions.filter { consistent[it]?.outcome?.isAssessed == true }
        val informational = ids.filter { id ->
            id !in decisions && evidence[id]?.observation in contextObservations
        }
        val unanswered = ids - assessed.toSet() - informational.toSet()
        return HealthActions(
            source = snapshot,
            findings = concerns.filter { it.reconfirmed },
            previous = concerns.filterNot { it.reconfirmed },
            connectionHelp = assistance.mapNotNull(issues::get),
            reviews = optional.mapNotNull(issues::get),
            legacy = ids.filter { it.isAggregate }.mapNotNull(issues::get),
            readings = ids.mapNotNull(consistent::get),
            assessed = assessed,
            informational = informational,
            unanswered = unanswered,
            decisionGaps = decisions.filter { it in unanswered }
        )
    }
}

private fun HealthSnapshot.confirms(issue: SecurityIssue, check: HealthCheck?): Boolean =
    issue.status == IssueStatus.OPEN && issue.checkId?.domain == issue.domain &&
        (check?.outcome == CheckOutcome.FAIL || check?.outcome == CheckOutcome.WARNING) &&
        issue.observedAtMillis == checkedAtMillis

fun HealthSnapshot.isReconfirmed(issue: SecurityIssue): Boolean =
    confirms(issue, uniqueReadings()[issue.checkId]?.asCurrentEvidence())
