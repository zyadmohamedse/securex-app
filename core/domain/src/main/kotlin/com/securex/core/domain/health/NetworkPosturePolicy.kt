package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.WifiSecurityType
import javax.inject.Inject

data class NetworkPostureFacts(
    val connected: Boolean,
    val wifiAvailability: CapabilityAvailability,
    val wifiSecurity: WifiSecurityType,
    val captivePortal: Boolean?,
    val validated: Boolean?,
    val vpn: Boolean?,
    val privateDnsAvailability: CapabilityAvailability,
    val privateDns: Boolean?,
    val proxyConfigured: Boolean? = null
)

/** OS observations only: neither connectivity nor encryption proves network trust. */
class NetworkPosturePolicy @Inject constructor() {
    fun evaluate(facts: NetworkPostureFacts): List<HealthCheck> = listOf(
        wifi(facts),
        flag(
            HealthCheckId.CAPTIVE_PORTAL,
            facts.captivePortal,
            facts.connected,
            enabledIsGood = false
        ),
        flag(
            HealthCheckId.VALIDATED_CONNECTIVITY,
            facts.validated,
            facts.connected,
            enabledIsGood = true
        ),
        flag(HealthCheckId.VPN_STATE, facts.vpn, facts.connected, informationOnly = true),
        flag(
            HealthCheckId.PRIVATE_DNS,
            facts.privateDns,
            facts.connected,
            informationOnly = true,
            availability = facts.privateDnsAvailability
        ),
        flag(
            HealthCheckId.NETWORK_PROXY,
            facts.proxyConfigured,
            facts.connected,
            informationOnly = true
        )
    )

    private fun wifi(facts: NetworkPostureFacts): HealthCheck {
        val available = facts.wifiAvailability == CapabilityAvailability.AVAILABLE ||
            facts.wifiAvailability == CapabilityAvailability.LIMITED
        val observation = when {
            !facts.connected -> HealthObservation.NO_CONNECTION

            !available -> HealthObservation.UNKNOWN

            else -> when (facts.wifiSecurity) {
                WifiSecurityType.OPEN -> HealthObservation.WIFI_OPEN
                WifiSecurityType.WEP -> HealthObservation.WIFI_WEP
                WifiSecurityType.PERSONAL -> HealthObservation.WIFI_PERSONAL
                WifiSecurityType.ENTERPRISE -> HealthObservation.WIFI_ENTERPRISE
                WifiSecurityType.WPA3 -> HealthObservation.WIFI_WPA3
                WifiSecurityType.ENHANCED_OPEN -> HealthObservation.WIFI_ENHANCED_OPEN
                WifiSecurityType.UNKNOWN -> HealthObservation.UNKNOWN
            }
        }
        return policyHealthCheck(
            id = HealthCheckId.WIFI_SECURITY,
            availability = facts.wifiAvailability,
            outcome = when {
                !facts.connected || !available -> CheckOutcome.NOT_ASSESSED

                facts.wifiSecurity == WifiSecurityType.OPEN ||
                    facts.wifiSecurity == WifiSecurityType.WEP -> CheckOutcome.WARNING

                facts.wifiSecurity == WifiSecurityType.WPA3 ||
                    facts.wifiSecurity == WifiSecurityType.ENHANCED_OPEN -> CheckOutcome.PASS

                // PSK/EAP alone do not establish cipher/version/identity.
                else -> CheckOutcome.NOT_ASSESSED
            },
            observation = observation
        )
    }

    private fun flag(
        id: HealthCheckId,
        value: Boolean?,
        connected: Boolean,
        enabledIsGood: Boolean = true,
        informationOnly: Boolean = false,
        availability: CapabilityAvailability? = null
    ): HealthCheck = policyHealthCheck(
        id = id,
        availability =
            availability
                ?: if (value == null ||
                    !connected
                ) {
                    CapabilityAvailability.UNAVAILABLE
                } else {
                    CapabilityAvailability.AVAILABLE
                },
        outcome = when {
            !connected || value == null || informationOnly -> CheckOutcome.NOT_ASSESSED
            value == enabledIsGood -> CheckOutcome.PASS
            else -> CheckOutcome.WARNING
        },
        observation = when {
            !connected -> HealthObservation.NO_CONNECTION
            value == null -> HealthObservation.UNKNOWN
            value -> HealthObservation.ENABLED
            else -> HealthObservation.DISABLED
        }
    )
}
