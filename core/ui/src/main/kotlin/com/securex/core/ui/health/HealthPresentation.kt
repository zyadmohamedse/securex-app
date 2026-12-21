package com.securex.core.ui.health

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.Tone
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthSummary
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R

data class HealthUiState(
    val snapshot: HealthSnapshot? = null,
    val summary: HealthSummary? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val readFailed: Boolean = false,
    val writeFailed: Boolean = false,
    val progress: com.securex.core.model.health.HealthRefreshProgress? = null,
    val verification: HealthVerification? = null
) {
    val assessment get() = summary?.actions?.takeIf { it.source == snapshot }
    val failed: Boolean get() = readFailed || writeFailed
}

val HealthCheckId.titleRes: Int get() = when (this) {
    HealthCheckId.SECURE_LOCK -> R.string.health_lock
    HealthCheckId.STORAGE_ENCRYPTION -> R.string.health_storage_encryption
    HealthCheckId.ANDROID_VERSION -> R.string.health_android
    HealthCheckId.PATCH_AGE -> R.string.health_patch
    HealthCheckId.DEVELOPER_OPTIONS -> R.string.health_developer
    HealthCheckId.USB_DEBUGGING -> R.string.health_adb
    HealthCheckId.WIFI_SECURITY -> R.string.health_wifi
    HealthCheckId.CAPTIVE_PORTAL -> R.string.health_portal
    HealthCheckId.VALIDATED_CONNECTIVITY -> R.string.health_validated
    HealthCheckId.VPN_STATE -> R.string.health_vpn
    HealthCheckId.PRIVATE_DNS -> R.string.health_dns
    HealthCheckId.NETWORK_PROXY -> R.string.health_proxy
    HealthCheckId.APP_PERMISSION_GRANTS -> R.string.health_app_grants
    HealthCheckId.APP_SPECIAL_CAPABILITIES -> R.string.health_app_special
    HealthCheckId.APP_INSTALL_SOURCE -> R.string.health_app_sources
}

val HealthCheckId.bodyRes: Int get() = when (this) {
    HealthCheckId.SECURE_LOCK -> R.string.health_lock_body
    HealthCheckId.STORAGE_ENCRYPTION -> R.string.health_encryption_body
    HealthCheckId.ANDROID_VERSION -> R.string.health_android_body
    HealthCheckId.PATCH_AGE -> R.string.health_patch_body
    HealthCheckId.DEVELOPER_OPTIONS -> R.string.health_developer_body
    HealthCheckId.USB_DEBUGGING -> R.string.health_adb_body
    HealthCheckId.WIFI_SECURITY -> R.string.health_wifi_body
    HealthCheckId.CAPTIVE_PORTAL -> R.string.health_portal_body
    HealthCheckId.VALIDATED_CONNECTIVITY -> R.string.health_validated_body
    HealthCheckId.VPN_STATE -> R.string.health_vpn_body
    HealthCheckId.PRIVATE_DNS -> R.string.health_dns_body
    HealthCheckId.NETWORK_PROXY -> R.string.health_proxy_body
    HealthCheckId.APP_PERMISSION_GRANTS -> R.string.health_app_grants_body
    HealthCheckId.APP_SPECIAL_CAPABILITIES -> R.string.health_app_special_body
    HealthCheckId.APP_INSTALL_SOURCE -> R.string.health_app_sources_body
}

val SecurityDomain.titleRes: Int get() = when (this) {
    SecurityDomain.DEVICE_PROTECTION -> R.string.health_device
    SecurityDomain.PRIVACY -> R.string.health_privacy
    SecurityDomain.NETWORK -> R.string.health_network
    SecurityDomain.APPLICATION_TRUST -> R.string.health_apps
}

val CheckOutcome.tone: Tone get() = when (this) {
    CheckOutcome.PASS -> Tone.POSITIVE
    CheckOutcome.WARNING -> Tone.CAUTION
    CheckOutcome.FAIL -> Tone.REVIEW
    CheckOutcome.NOT_APPLICABLE, CheckOutcome.NOT_ASSESSED -> Tone.NEUTRAL
}

@Composable
fun checkStatus(check: HealthCheck): String {
    if (check.availability ==
        CapabilityAvailability.PERMISSION_REQUIRED
    ) {
        return stringResource(R.string.health_permission)
    }
    if (check.availability ==
        CapabilityAvailability.UNSUPPORTED
    ) {
        return stringResource(R.string.health_unsupported)
    }
    if (check.observation ==
        HealthObservation.READ_ERROR
    ) {
        return stringResource(R.string.health_error)
    }
    if (check.observation ==
        HealthObservation.NO_CONNECTION
    ) {
        return stringResource(R.string.health_no_connection)
    }
    if (check.id == HealthCheckId.NETWORK_PROXY) {
        return stringResource(
            when (check.observation) {
                HealthObservation.ENABLED -> R.string.health_proxy_present
                HealthObservation.DISABLED -> R.string.health_proxy_absent
                else -> R.string.health_not_assessed
            }
        )
    }
    if (check.id == HealthCheckId.CAPTIVE_PORTAL ||
        check.id == HealthCheckId.VALIDATED_CONNECTIVITY
    ) {
        val signIn = check.id == HealthCheckId.CAPTIVE_PORTAL
        return stringResource(
            when (check.observation) {
                HealthObservation.ENABLED ->
                    if (signIn) R.string.sign_in_needed else R.string.internet_verified

                HealthObservation.DISABLED ->
                    if (signIn) R.string.sign_in_clear else R.string.internet_unconfirmed

                else -> R.string.health_not_assessed
            }
        )
    }
    val number = check.number
    if (check.observation == HealthObservation.OBSERVED_COUNT && number != null) {
        return stringResource(
            R.string.health_app_count,
            number,
            stringResource(R.string.health_context)
        )
    }
    if (check.observation == HealthObservation.INFORMATION && number != null) {
        return stringResource(
            if (check.id ==
                HealthCheckId.PATCH_AGE
            ) {
                R.string.health_patch_days
            } else {
                R.string.health_api
            },
            number
        )
    }
    val observed = when (check.observation) {
        HealthObservation.ENABLED -> R.string.health_enabled
        HealthObservation.DISABLED -> R.string.health_disabled
        HealthObservation.WIFI_OPEN -> R.string.health_wifi_open
        HealthObservation.WIFI_WEP -> R.string.health_wifi_wep
        HealthObservation.WIFI_PERSONAL -> R.string.health_wifi_personal
        HealthObservation.WIFI_ENTERPRISE -> R.string.health_wifi_enterprise
        HealthObservation.WIFI_WPA3 -> R.string.health_wifi_wpa3
        HealthObservation.WIFI_ENHANCED_OPEN -> R.string.health_wifi_owe
        else -> R.string.health_not_assessed
    }
    val outcome = when (check.outcome) {
        CheckOutcome.PASS -> R.string.health_pass
        CheckOutcome.FAIL, CheckOutcome.WARNING -> R.string.health_review
        else -> R.string.health_not_assessed
    }
    if (observed == R.string.health_not_assessed) return stringResource(observed)
    if (check.id.domain == SecurityDomain.NETWORK ||
        check.outcome == CheckOutcome.NOT_ASSESSED || check.outcome == CheckOutcome.NOT_APPLICABLE
    ) {
        return stringResource(observed)
    }
    return stringResource(
        R.string.health_observation_status,
        stringResource(observed),
        stringResource(outcome)
    )
}
