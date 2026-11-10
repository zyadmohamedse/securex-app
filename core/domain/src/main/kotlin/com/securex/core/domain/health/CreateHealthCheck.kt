package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation

/** New policy output must be consistent. Raw storage remains tolerant and normalizes on read. */
internal fun policyHealthCheck(
    id: HealthCheckId,
    availability: CapabilityAvailability,
    outcome: CheckOutcome,
    observation: HealthObservation,
    number: Long? = null
): HealthCheck {
    val check = HealthCheck(
        id = id,
        availability = availability,
        outcome = outcome,
        observation = observation,
        number = number
    )
    require(check == check.normalizedForAssessment()) {
        "Policy evidence must match its assessment"
    }
    return check
}
