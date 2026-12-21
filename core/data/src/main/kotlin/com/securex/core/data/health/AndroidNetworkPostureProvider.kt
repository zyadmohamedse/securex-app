package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.os.Build
import androidx.annotation.RequiresApi
import com.securex.core.domain.health.HealthCheckProvider
import com.securex.core.domain.health.NetworkPostureFacts
import com.securex.core.domain.health.NetworkPosturePolicy
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.WifiSecurityType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** One passive snapshot of the app's default network; no scans, probes or identifying getters. */
class AndroidNetworkPostureProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val policy: NetworkPosturePolicy
) : HealthCheckProvider {
    override val checkIds = HealthCheckId.entries.filter {
        it.domain == SecurityDomain.NETWORK
    }.toSet()

    override suspend fun assess(): List<HealthCheck> = withContext(Dispatchers.IO) {
        try {
            readSnapshot()
        } catch (_: SecurityException) {
            unavailable(CapabilityAvailability.PERMISSION_REQUIRED)
        }
    }

    // Android can publish a new default network before its capabilities or link are ready.
    // Retry incomplete objects once. Keep independently readable flags if the retry is denied.
    private suspend fun <T> ConnectivityManager.readOnceMoreIfMissing(
        network: Network,
        read: (Network) -> T?,
        incomplete: (T) -> Boolean = { false }
    ): T? {
        fun readOptional() = try {
            read(network)
        } catch (_: UnsupportedOperationException) {
            null
        } catch (_: SecurityException) {
            null
        }
        val first = readOptional()
        if (first != null && !incomplete(first)) return first
        delay(120)
        if (activeNetwork != network) return null
        return readOptional() ?: first
    }

    private suspend fun readSnapshot(): List<HealthCheck> {
        val manager =
            context.getSystemService(ConnectivityManager::class.java) ?: return unavailable()
        // During a handover Android may briefly have no default route. Start the
        // snapshot only after this retry, never combine readings across routes.
        val network = manager.activeNetwork ?: run {
            delay(250)
            manager.activeNetwork
        }
        val caps = network?.let {
            // Wi-Fi details can arrive after the initial non-null capabilities object.
            manager.readOnceMoreIfMissing(it, manager::getNetworkCapabilities) { initial ->
                Build.VERSION.SDK_INT >= 31 && initial.isDirectWifi() &&
                    wifiSecurity(initial) == WifiSecurityType.UNKNOWN
            }
        }
        val link = network?.let {
            manager.readOnceMoreIfMissing(it, manager::getLinkProperties)
        }
        val vpn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val wifi = caps?.isDirectWifi() == true
        val security = if (wifi &&
            Build.VERSION.SDK_INT >= 31
        ) {
            wifiSecurity(caps)
        } else {
            WifiSecurityType.UNKNOWN
        }
        val wifiAvailability = when {
            Build.VERSION.SDK_INT < 31 -> CapabilityAvailability.UNSUPPORTED

            !wifi || security == WifiSecurityType.UNKNOWN -> CapabilityAvailability.UNAVAILABLE

            security == WifiSecurityType.PERSONAL || security == WifiSecurityType.ENTERPRISE -> {
                CapabilityAvailability.LIMITED
            }

            else -> CapabilityAvailability.AVAILABLE
        }
        val privateDns = if (Build.VERSION.SDK_INT >= 28) {
            try {
                link?.isPrivateDnsActive
            } catch (_: SecurityException) {
                null
            } catch (_: UnsupportedOperationException) {
                null
            }
        } else {
            null
        }
        val dnsAvailability = when {
            Build.VERSION.SDK_INT < 28 -> CapabilityAvailability.UNSUPPORTED
            privateDns == null -> CapabilityAvailability.UNAVAILABLE
            else -> CapabilityAvailability.LIMITED
        }
        // DNS and proxy must describe the same link. Never read proxy identifiers.
        val proxyConfigured = try {
            link?.let { it.httpProxy != null }
        } catch (_: SecurityException) {
            null
        } catch (_: UnsupportedOperationException) {
            null
        }
        // Network identity is compared transiently, never read as text, persisted or logged.
        if (manager.activeNetwork != network) return unavailable()
        return policy.evaluate(
            NetworkPostureFacts(
                connected = network != null,
                wifiAvailability = wifiAvailability,
                wifiSecurity = security,
                captivePortal = caps?.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL
                ),
                validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
                vpn = vpn,
                privateDnsAvailability = dnsAvailability,
                privateDns = privateDns,
                proxyConfigured = proxyConfigured
            )
        )
    }

    private fun NetworkCapabilities.isDirectWifi() =
        hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
            !hasTransport(NetworkCapabilities.TRANSPORT_VPN)

    @RequiresApi(31)
    private fun wifiSecurity(caps: NetworkCapabilities?): WifiSecurityType {
        // A restricted optional Wi-Fi field must not erase independent connectivity observations.
        return try {
            val info = caps?.transportInfo as? WifiInfo ?: return WifiSecurityType.UNKNOWN
            mapWifiSecurity(info.currentSecurityType)
        } catch (_: SecurityException) {
            WifiSecurityType.UNKNOWN
        } catch (_: UnsupportedOperationException) {
            WifiSecurityType.UNKNOWN
        }
    }

    private fun unavailable(
        availability: CapabilityAvailability = CapabilityAvailability.UNAVAILABLE
    ) = checkIds.map { id ->
        HealthCheck(
            id = id,
            availability = availability,
            outcome = CheckOutcome.NOT_ASSESSED,
            observation = HealthObservation.READ_ERROR
        )
    }
}

// Pure integer mapping: the newer constants are inlined; this helper invokes no platform API.
internal fun mapWifiSecurity(type: Int): WifiSecurityType = when (type) {
    WifiInfo.SECURITY_TYPE_OPEN -> WifiSecurityType.OPEN

    WifiInfo.SECURITY_TYPE_WEP -> WifiSecurityType.WEP

    WifiInfo.SECURITY_TYPE_PSK -> WifiSecurityType.PERSONAL

    WifiInfo.SECURITY_TYPE_EAP -> WifiSecurityType.ENTERPRISE

    WifiInfo.SECURITY_TYPE_SAE, WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE,
    WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE_192_BIT -> WifiSecurityType.WPA3

    WifiInfo.SECURITY_TYPE_OWE -> WifiSecurityType.ENHANCED_OPEN

    else -> WifiSecurityType.UNKNOWN // New/vendor/WAPI/Passpoint types are not guessed.
}
