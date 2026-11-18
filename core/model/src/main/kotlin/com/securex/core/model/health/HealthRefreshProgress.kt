package com.securex.core.model.health

/** Transient actual provider progress; never persisted as an assessment. */
data class HealthRefreshProgress(
    val activeChecks: Set<HealthCheckId>,
    val completed: List<HealthCheck>,
    val total: Int,
    val saving: Boolean = false
)
