package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.model.health.IssueStatus

/** First refresh is a baseline. Unknown reads never establish a clearance or a change. */
fun healthTimelineChanges(
    previous: HealthSnapshot?,
    current: HealthSnapshot
): List<HealthTimelineEvent> {
    if (previous == null) return emptyList()
    val oldChecks = previous.checks.map { it.normalizedForAssessment() }.associateBy { it.id }
    val oldOpen = previous.issues.filter {
        it.status == IssueStatus.OPEN
    }.mapNotNull { it.checkId }.toSet()
    val newOpen = current.issues.filter {
        it.status == IssueStatus.OPEN
    }.mapNotNull { it.checkId }.toSet()
    return current.checks.map { it.normalizedForAssessment() }
        .filter { it.hasAssessment() }.mapNotNull { check ->
            val old = oldChecks[check.id]
            val change = when {
                check.id in newOpen && check.id !in oldOpen -> HealthChange.FINDING_OPENED

                check.id in oldOpen && check.id !in newOpen &&
                    check.outcome == CheckOutcome.PASS -> {
                    HealthChange.FINDING_CLEARED
                }

                old != null && old.hasAssessment() &&
                    (
                        old.outcome != check.outcome || old.observation != check.observation ||
                            old.number != check.number
                        ) -> HealthChange.CHECK_CHANGED

                else -> null
            }
            change?.let {
                HealthTimelineEvent(
                    checkId = check.id,
                    change = it,
                    assessedAtMillis = current.checkedAtMillis,
                    policyVersion = current.policyVersion
                )
            }
        }
}

private fun HealthCheck.hasAssessment(): Boolean = (
    availability == CapabilityAvailability.AVAILABLE ||
        availability == CapabilityAvailability.LIMITED
    ) &&
    outcome.isAssessed
