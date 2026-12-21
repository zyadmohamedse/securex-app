package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation

/** Guidance for one snapshot. These signals cannot prove interception or app-level DNS use. */
enum class NetworkPrivacyAdvice {
    REVIEW_PROXY,
    EXPOSED_WIFI_DNS,
    PRIVATE_DNS_INACTIVE,
    VPN_DNS_LIMIT,
    PRIVATE_DNS_ACTIVE
}

fun networkPrivacyReview(readings: List<HealthCheck>): List<NetworkPrivacyAdvice> {
    fun read(id: HealthCheckId) = readings.singleOrNull { it.id == id }
        ?.normalizedForAssessment()?.takeIf {
            it.availability == CapabilityAvailability.AVAILABLE ||
                it.availability == CapabilityAvailability.LIMITED
        }?.observation

    if (readings.any { it.observation == HealthObservation.NO_CONNECTION }) return emptyList()
    val wifi = read(HealthCheckId.WIFI_SECURITY)
    val vpn = read(HealthCheckId.VPN_STATE)
    val dns = read(HealthCheckId.PRIVATE_DNS)
    val weakWifi = wifi == HealthObservation.WIFI_OPEN || wifi == HealthObservation.WIFI_WEP
    return buildList {
        if (read(HealthCheckId.NETWORK_PROXY) == HealthObservation.ENABLED) {
            add(NetworkPrivacyAdvice.REVIEW_PROXY)
        }
        when {
            vpn == HealthObservation.ENABLED -> add(NetworkPrivacyAdvice.VPN_DNS_LIMIT)
            vpn != HealthObservation.DISABLED -> Unit
            dns == HealthObservation.ENABLED -> add(NetworkPrivacyAdvice.PRIVATE_DNS_ACTIVE)
            dns != HealthObservation.DISABLED -> Unit
            weakWifi -> add(NetworkPrivacyAdvice.EXPOSED_WIFI_DNS)
            else -> add(NetworkPrivacyAdvice.PRIVATE_DNS_INACTIVE)
        }
    }
}
