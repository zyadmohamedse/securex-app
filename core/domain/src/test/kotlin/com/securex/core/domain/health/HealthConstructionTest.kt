package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HealthConstructionTest {
    @Test fun assessedPolicyOutputRequiresReadableEvidence() {
        for (observation in listOf(
            HealthObservation.UNKNOWN,
            HealthObservation.READ_ERROR,
            HealthObservation.NO_CONNECTION,
            HealthObservation.INFORMATION
        )) {
            assertThrows(IllegalArgumentException::class.java) {
                policyHealthCheck(
                    HealthCheckId.SECURE_LOCK,
                    CapabilityAvailability.AVAILABLE,
                    CheckOutcome.PASS,
                    observation
                )
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            policyHealthCheck(
                HealthCheckId.SECURE_LOCK,
                CapabilityAvailability.UNAVAILABLE,
                CheckOutcome.FAIL,
                HealthObservation.DISABLED
            )
        }
    }

    @Test fun explicitUnassessedAndInformationalFactsKeepTheirMeaning() {
        val unknown =
            policyHealthCheck(
                HealthCheckId.SECURE_LOCK,
                CapabilityAvailability.UNAVAILABLE,
                CheckOutcome.NOT_ASSESSED,
                HealthObservation.UNKNOWN
            )
        val information = policyHealthCheck(
            HealthCheckId.PATCH_AGE,
            CapabilityAvailability.LIMITED,
            CheckOutcome.NOT_ASSESSED,
            HealthObservation.INFORMATION,
            number = 100
        )
        assertEquals(CheckOutcome.NOT_ASSESSED, unknown.outcome)
        assertEquals(100L, information.number)
    }
}
