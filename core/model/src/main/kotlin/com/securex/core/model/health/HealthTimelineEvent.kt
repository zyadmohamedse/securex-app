package com.securex.core.model.health

/** Changes between saved assessments, never the exact time a system setting changed. */
enum class HealthChange { FINDING_OPENED, FINDING_CLEARED, CHECK_CHANGED }

data class HealthTimelineEvent(
    val checkId: HealthCheckId,
    val change: HealthChange,
    val assessedAtMillis: Long,
    val policyVersion: String
)
