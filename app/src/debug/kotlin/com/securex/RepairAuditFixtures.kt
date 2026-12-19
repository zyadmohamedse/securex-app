package com.securex

import androidx.compose.runtime.Composable
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.ui.health.HealthUiState

/** Synthetic populated state, never a detector or a claim about the owner's phone. */
internal fun repairHealthFixture(): HealthUiState {
    val checks = HealthCheckId.entries.map { id ->
        val informational = id in setOf(
            HealthCheckId.ANDROID_VERSION,
            HealthCheckId.PATCH_AGE,
            HealthCheckId.VPN_STATE,
            HealthCheckId.PRIVATE_DNS,
            HealthCheckId.APP_INSTALL_SOURCE,
            HealthCheckId.APP_PERMISSION_GRANTS,
            HealthCheckId.APP_SPECIAL_CAPABILITIES
        )
        HealthCheck(
            id = id,
            availability = CapabilityAvailability.AVAILABLE,
            outcome = if (informational) CheckOutcome.NOT_ASSESSED else CheckOutcome.PASS,
            observation = when (id) {
                HealthCheckId.ANDROID_VERSION, HealthCheckId.PATCH_AGE -> {
                    HealthObservation.INFORMATION
                }

                HealthCheckId.SECURE_LOCK, HealthCheckId.VALIDATED_CONNECTIVITY,
                HealthCheckId.VPN_STATE -> HealthObservation.ENABLED

                HealthCheckId.APP_PERMISSION_GRANTS, HealthCheckId.APP_SPECIAL_CAPABILITIES,
                HealthCheckId.APP_INSTALL_SOURCE -> HealthObservation.UNKNOWN

                HealthCheckId.WIFI_SECURITY -> HealthObservation.WIFI_WPA3

                else -> HealthObservation.DISABLED
            },
            number = when (id) {
                HealthCheckId.ANDROID_VERSION -> 34L
                HealthCheckId.PATCH_AGE -> 100L
                else -> null
            }
        )
    }
    val snapshot = HealthSnapshot(1_700_000_000_000L, "health-coverage-3", checks, emptyList())
    return HealthUiState(
        snapshot = snapshot,
        summary = com.securex.core.domain.health.CalculateSecurityHealth()(snapshot),
        loading = false
    )
}

@Composable
internal fun RepairDeviceFixture() {
    com.securex.feature.analyze.DeviceScreen({}, {}, refreshContent = {
        com.securex.core.designsystem.component.SecureXScanButton(
            androidx.compose.ui.res.stringResource(
                com.securex.core.ui.R.string.health_refresh
            ),
            {
            }
        )
    })
}

/** Full Device tab backed by synthetic assessment and App Lock states. */
@Composable
internal fun DeviceTabAuditFixture(name: String) {
    com.securex.feature.analyze.DeviceScreen(
        onPermissions = {},
        refreshContent = { com.securex.feature.securityscore.RenderSecurityscoreAudit(name) },
        lockContent = { com.securex.feature.applock.RenderDeviceAppLockAudit() },
        permissionIcons = { com.securex.feature.permissioninspector.PermissionExamples() },
        onSpecial = {},
        onAdditional = {},
        onFindings = {},
        onGuide = {}
    )
}
