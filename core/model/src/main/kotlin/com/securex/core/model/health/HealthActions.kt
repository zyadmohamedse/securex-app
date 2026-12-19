package com.securex.core.model.health

data class HealthActionItem(val issue: SecurityIssue, val reconfirmed: Boolean)

/** Ephemeral, ordered sections. Classification belongs to ProjectHealthActions. */
data class HealthActions(
    val source: HealthSnapshot,
    val findings: List<HealthActionItem>,
    val previous: List<HealthActionItem>,
    val connectionHelp: List<HealthActionItem>,
    val reviews: List<HealthActionItem>,
    val legacy: List<HealthActionItem>,
    val readings: List<HealthCheck>,
    val assessed: List<HealthCheckId>,
    val informational: List<HealthCheckId>,
    val unanswered: List<HealthCheckId>,
    val decisionGaps: List<HealthCheckId>
) {
    val visible = findings + previous + connectionHelp + reviews
    val issues = visible.map { it.issue }
    val lead get() = findings.firstOrNull()
    val unassessed get() = informational + unanswered

    fun next(excluding: HealthCheckId) = findings.firstOrNull { it.issue.checkId != excluding }

    fun forDomains(domains: Set<SecurityDomain>) = HealthActions(
        source = source,
        findings = findings.filter { it.issue.domain in domains },
        previous = previous.filter { it.issue.domain in domains },
        connectionHelp = connectionHelp.filter { it.issue.domain in domains },
        reviews = reviews.filter { it.issue.domain in domains },
        legacy = legacy.filter { it.issue.domain in domains },
        readings = readings.filter { it.id.domain in domains },
        assessed = assessed.filter { it.domain in domains },
        informational = informational.filter { it.domain in domains },
        unanswered = unanswered.filter { it.domain in domains },
        decisionGaps = decisionGaps.filter { it.domain in domains }
    )
}
