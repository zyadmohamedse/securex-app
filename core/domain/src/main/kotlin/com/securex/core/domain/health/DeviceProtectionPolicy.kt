package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import javax.inject.Inject

data class DeviceProtectionFacts(
    val secureLock: Boolean?,
    val androidApi: Int,
    val patchAgeDays: Long?,
    val developerOptions: Boolean?,
    val usbDebugging: Boolean?,
    val storageEncrypted: Boolean? = null
)

/** Developer/USB debugging is a review prompt, not evidence of compromise. */
class DeviceProtectionPolicy @Inject constructor() {
    fun evaluate(facts: DeviceProtectionFacts): List<HealthCheck> = listOf(
        toggle(HealthCheckId.SECURE_LOCK, facts.secureLock, enabledIsGood = true),
        information(HealthCheckId.ANDROID_VERSION, facts.androidApi.toLong()),
        information(HealthCheckId.PATCH_AGE, facts.patchAgeDays),
        toggle(HealthCheckId.DEVELOPER_OPTIONS, facts.developerOptions, enabledIsGood = false),
        toggle(HealthCheckId.USB_DEBUGGING, facts.usbDebugging, enabledIsGood = false),
        toggle(HealthCheckId.STORAGE_ENCRYPTION, facts.storageEncrypted, enabledIsGood = true)
    )

    private fun information(id: HealthCheckId, number: Long?) = policyHealthCheck(
        id = id,
        availability = if (number !=
            null
        ) {
            CapabilityAvailability.LIMITED
        } else {
            CapabilityAvailability.UNAVAILABLE
        },
        outcome = CheckOutcome.NOT_ASSESSED,
        observation = if (number !=
            null
        ) {
            HealthObservation.INFORMATION
        } else {
            HealthObservation.UNKNOWN
        },
        number = number
    )

    private fun toggle(id: HealthCheckId, enabled: Boolean?, enabledIsGood: Boolean) =
        policyHealthCheck(
            id = id,
            availability = if (enabled !=
                null
            ) {
                CapabilityAvailability.AVAILABLE
            } else {
                CapabilityAvailability.UNAVAILABLE
            },
            outcome = when {
                enabled == null -> CheckOutcome.NOT_ASSESSED
                enabled == enabledIsGood -> CheckOutcome.PASS
                enabledIsGood -> CheckOutcome.FAIL
                else -> CheckOutcome.WARNING
            },
            observation = when (enabled) {
                true -> HealthObservation.ENABLED
                false -> HealthObservation.DISABLED
                null -> HealthObservation.UNKNOWN
            }
        )
}
