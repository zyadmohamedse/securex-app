package com.securex.core.testing

import com.securex.core.domain.health.AppInspectionPolicy
import com.securex.core.domain.health.DeviceProtectionFacts
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.domain.health.NetworkPostureFacts
import com.securex.core.domain.health.NetworkPosturePolicy
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.WifiSecurityType

/** Shared synthetic inputs for the real policies, refresh, timeline and UI projections. */
class GraduationHealthFixture {
    val repository = FakeHealthRepository()
    val camera = InspectedApp(
        packageName = "test.example",
        grantedClusters = setOf(PermissionCluster.CAMERA),
        declaredSpecialAccess = emptySet(),
        installSource = InstallSourceStatus.UNKNOWN
    )
    private var time = 0L

    suspend fun mixed() = scan(wifi = WifiSecurityType.OPEN, usb = true, apps = listOf(camera))

    suspend fun scan(
        lock: Boolean? = true,
        usb: Boolean = false,
        developer: Boolean = false,
        wifi: WifiSecurityType = WifiSecurityType.WPA3,
        portal: Boolean = false,
        validated: Boolean = true,
        apps: List<InspectedApp> = emptyList(),
        encrypted: Boolean? = true
    ): HealthSnapshot {
        val device = DeviceProtectionFacts(
            secureLock = lock,
            androidApi = 34,
            patchAgeDays = 5,
            developerOptions = developer,
            usbDebugging = usb,
            storageEncrypted = encrypted
        )
        val network = NetworkPostureFacts(
            connected = true,
            wifiAvailability = CapabilityAvailability.AVAILABLE,
            wifiSecurity = wifi,
            captivePortal = portal,
            validated = validated,
            vpn = false,
            privateDnsAvailability = CapabilityAvailability.AVAILABLE,
            privateDns = true,
            proxyConfigured = false
        )
        val provider = FakeHealthProvider(
            checkIds = HealthCheckId.entries.toSet(),
            checks = DeviceProtectionPolicy().evaluate(device) +
                NetworkPosturePolicy().evaluate(network) +
                AppInspectionPolicy().evaluate(AppInspection(apps = apps, incomplete = false))
        )
        time++
        return RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock(time))()
    }
}
