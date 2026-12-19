package com.securex.feature.wifianalyzer

import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

internal data class NetworkLinkDetails(
    val name: String? = null,
    val band: String? = null,
    val encryption: Int? = null,
    val localAddresses: List<String> = emptyList(),
    val wifiReceiveMbps: Int? = null,
    val wifiTransmitMbps: Int? = null
)

/** Ignore the initial notification, duplicate availability and loss of an older link. */
internal class DefaultLinkSession<T : Any>(private val invalidate: () -> Unit) {
    var current: T? = null
        private set

    fun available(next: T) {
        if (current != null && next != current) invalidate()
        current = next
    }

    fun lost(previous: T) {
        if (previous != current) return
        current = null
        invalidate()
    }
}

/** Displays public default-link facts in memory while the overview is composed. */
@Composable
internal fun rememberNetworkLinkDetails(
    includeAddresses: Boolean = false,
    onConnectionChanged: () -> Unit = {}
): State<NetworkLinkDetails> {
    val context = LocalContext.current
    val invalidate by rememberUpdatedState(onConnectionChanged)
    return produceState(NetworkLinkDetails(), context, includeAddresses) {
        val manager =
            context.getSystemService(ConnectivityManager::class.java) ?: return@produceState
        val callback = object : ConnectivityManager.NetworkCallback() {
            private val session = DefaultLinkSession<Network> {
                // The system callback runs off main. Disposal cancels pending notifications.
                launch { invalidate() }
            }

            override fun onAvailable(network: Network) {
                if (network == session.current) return
                session.available(network)
                value = NetworkLinkDetails()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                capabilities: NetworkCapabilities
            ) {
                if (network == session.current) {
                    value =
                        capabilities.linkDetails().copy(localAddresses = value.localAddresses)
                }
            }

            override fun onLinkPropertiesChanged(network: Network, properties: LinkProperties) {
                if (network != session.current || !includeAddresses) return
                val addresses = properties.linkAddresses.asSequence()
                    .map { it.address }
                    .filterNot {
                        it.isAnyLocalAddress || it.isLoopbackAddress ||
                            it.isLinkLocalAddress
                    }
                    .mapNotNull { it.hostAddress?.substringBefore('%') }
                    .distinct().take(6).toList()
                value = value.copy(localAddresses = addresses)
            }

            override fun onLost(network: Network) {
                if (network == session.current) {
                    session.lost(network)
                    value = NetworkLinkDetails()
                }
            }
        }
        try {
            manager.registerDefaultNetworkCallback(callback)
        } catch (_: SecurityException) {
            return@produceState
        }
        awaitDispose { manager.unregisterNetworkCallback(callback) }
    }
}

private fun NetworkCapabilities.linkDetails(): NetworkLinkDetails {
    if (Build.VERSION.SDK_INT < 29 ||
        !hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
        hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    ) {
        return NetworkLinkDetails()
    }
    val wifi = transportInfo as? WifiInfo ?: return NetworkLinkDetails()
    val name = wifi.ssid?.removeSurrounding("\"")
        ?.takeUnless { it.isBlank() || it == WifiManager.UNKNOWN_SSID }
        ?.filterNot { it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt() }
        ?.takeIf { it.isNotBlank() }
    return NetworkLinkDetails(
        name = name,
        wifiReceiveMbps = wifi.rxLinkSpeedMbps.takeIf { it > 0 },
        wifiTransmitMbps = wifi.txLinkSpeedMbps.takeIf { it > 0 },
        band = when (wifi.frequency) {
            in 2400..2500 -> "2.4 GHz"
            in 4900..5924 -> "5 GHz"
            in 5925..7125 -> "6 GHz"
            else -> null
        },
        encryption = if (Build.VERSION.SDK_INT >= 31) {
            when (wifi.currentSecurityType) {
                WifiInfo.SECURITY_TYPE_OPEN -> R.string.network_link_open

                WifiInfo.SECURITY_TYPE_OWE -> R.string.network_link_owe

                WifiInfo.SECURITY_TYPE_WEP -> R.string.network_link_wep

                WifiInfo.SECURITY_TYPE_PSK -> R.string.network_link_personal

                WifiInfo.SECURITY_TYPE_EAP -> R.string.network_link_enterprise

                WifiInfo.SECURITY_TYPE_SAE, WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE,
                WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE_192_BIT -> R.string.network_link_wpa3

                else -> null
            }
        } else {
            null
        }
    )
}
