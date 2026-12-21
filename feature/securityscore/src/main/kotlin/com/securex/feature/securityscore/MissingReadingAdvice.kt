package com.securex.feature.securityscore

import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation

/** A missing reading can guide a manual check. It cannot clear a stored finding. */
internal fun missingReadingAdvice(id: HealthCheckId, observation: HealthObservation?): Int {
    if (observation == HealthObservation.NO_CONNECTION) return R.string.missing_connection
    return when (id) {
        HealthCheckId.STORAGE_ENCRYPTION -> com.securex.core.ui.R.string.health_encryption_step

        HealthCheckId.SECURE_LOCK -> R.string.missing_lock

        HealthCheckId.ANDROID_VERSION, HealthCheckId.PATCH_AGE -> R.string.missing_software

        HealthCheckId.DEVELOPER_OPTIONS, HealthCheckId.USB_DEBUGGING -> R.string.missing_developer

        HealthCheckId.WIFI_SECURITY -> R.string.missing_wifi

        HealthCheckId.CAPTIVE_PORTAL, HealthCheckId.VALIDATED_CONNECTIVITY ->
            R.string.missing_connection

        HealthCheckId.VPN_STATE -> R.string.missing_vpn

        HealthCheckId.PRIVATE_DNS -> R.string.missing_dns

        HealthCheckId.NETWORK_PROXY -> R.string.missing_proxy

        HealthCheckId.APP_PERMISSION_GRANTS -> R.string.missing_permissions

        HealthCheckId.APP_SPECIAL_CAPABILITIES -> R.string.missing_special

        HealthCheckId.APP_INSTALL_SOURCE -> R.string.missing_source
    }
}
