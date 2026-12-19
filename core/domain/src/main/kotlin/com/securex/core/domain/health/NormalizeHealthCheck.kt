package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthObservation

/** Enforce evidence consistency without changing thresholds or valid policy output. */
fun HealthCheck.normalizedForAssessment(): HealthCheck {
    val readable = availability == CapabilityAvailability.AVAILABLE ||
        availability == CapabilityAvailability.LIMITED
    val missingEvidence = observation == HealthObservation.UNKNOWN ||
        observation == HealthObservation.READ_ERROR ||
        observation == HealthObservation.NO_CONNECTION
    return when {
        !readable -> copy(
            outcome = CheckOutcome.NOT_ASSESSED,
            observation = when (observation) {
                HealthObservation.READ_ERROR, HealthObservation.NO_CONNECTION -> observation
                else -> HealthObservation.UNKNOWN
            },
            number = null
        )

        missingEvidence -> copy(outcome = CheckOutcome.NOT_ASSESSED, number = null)

        !hasSupportedEvidence() -> copy(
            outcome = CheckOutcome.NOT_ASSESSED,
            observation = HealthObservation.UNKNOWN,
            number = null
        )

        else -> this
    }
}
