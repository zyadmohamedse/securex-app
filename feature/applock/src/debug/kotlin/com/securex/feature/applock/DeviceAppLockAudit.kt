package com.securex.feature.applock

import androidx.compose.runtime.Composable
import com.securex.core.domain.applock.AppLockConfiguration

/** Preview the production card with App Lock awaiting setup. */
@Composable
fun RenderDeviceAppLockAudit() {
    DeviceAppLockCardContent(
        configuration = AppLockConfiguration(loading = false),
        connected = false,
        blocked = false,
        accessGranted = false,
        onOpen = {}
    )
}
