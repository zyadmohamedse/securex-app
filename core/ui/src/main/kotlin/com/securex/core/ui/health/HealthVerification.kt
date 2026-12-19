package com.securex.core.ui.health

import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot

/** Owned by the detail ViewModel only. Room may return the same rows in a different order. */
data class HealthVerification(
    val id: HealthCheckId,
    val previous: HealthCheck?,
    val observedAt: Long,
    val saved: HealthSnapshot
) {
    fun matches(other: HealthSnapshot?): Boolean =
        other != null && saved.checkedAtMillis == other.checkedAtMillis &&
            saved.policyVersion == other.policyVersion &&
            saved.checks.sortedBy { it.id } == other.checks.sortedBy { it.id } &&
            saved.issues.sortedBy { it.id } == other.issues.sortedBy { it.id }
}
