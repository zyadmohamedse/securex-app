package com.securex.core.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.RouteInfo
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import androidx.annotation.RequiresApi
import com.securex.core.domain.network.DeviceDiscoveryResult
import com.securex.core.domain.network.DiscoveryScope
import com.securex.core.domain.network.LocalDeviceDiscovery
import com.securex.core.domain.network.VisibleDevice
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.net.Inet4Address
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class AndroidLocalDeviceDiscovery @Inject constructor(
    @ApplicationContext private val context: Context
) : LocalDeviceDiscovery {
    private data class WifiScope(
        val network: Network,
        val onLinkRoutes: List<RouteInfo>,
        val localAddresses: List<String>
    ) : DiscoveryScope

    override fun currentScope(): DiscoveryScope? {
        if (Build.VERSION.SDK_INT < 34) return null
        return try {
            val manager = context.getSystemService(ConnectivityManager::class.java) ?: return null
            val network = manager.activeNetwork ?: return null
            val capabilities = manager.getNetworkCapabilities(network) ?: return null
            if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            ) {
                return null
            }
            val properties = manager.getLinkProperties(network) ?: return null
            val routes = properties.routes.filter {
                !it.hasGateway() &&
                    it.destination.prefixLength > 0
            }
            if (routes.isEmpty() || manager.activeNetwork != network) return null
            val addresses = properties.linkAddresses.asSequence().map { it.address }
                .filterNot { it.isAnyLocalAddress || it.isLoopbackAddress || it.isLinkLocalAddress }
                .sortedBy { it !is Inet4Address }
                .mapNotNull { it.hostAddress?.substringBefore('%') }.toList()
            WifiScope(network, routes, addresses)
        } catch (_: SecurityException) {
            null
        }
    }

    override suspend fun discover(scope: DiscoveryScope): DeviceDiscoveryResult {
        if (Build.VERSION.SDK_INT < 34) {
            return DeviceDiscoveryResult.Unavailable
        }
        return withContext(Dispatchers.Main.immediate) {
            val wifiScope = scope as? WifiScope
                ?: return@withContext DeviceDiscoveryResult.Unavailable
            if (currentScope() != scope) return@withContext DeviceDiscoveryResult.NetworkChanged
            val manager = context.getSystemService(NsdManager::class.java)
                ?: return@withContext DeviceDiscoveryResult.Unavailable
            browse(manager, wifiScope)
        }
    }

    @RequiresApi(34)
    private suspend fun browse(manager: NsdManager, scope: WifiScope): DeviceDiscoveryResult {
        val network = scope.network
        val devices = linkedMapOf<String, VisibleDevice>()
        val callbacks = mutableListOf<NsdManager.ServiceInfoCallback>()
        val listeners = mutableListOf<NsdManager.DiscoveryListener>()
        val seen = mutableSetOf<Pair<String, String>>()
        var registered = 0
        var failed = 0
        var partial = false
        var finished = false
        try {
            for (type in SERVICE_TYPES) {
                if (currentScope() != scope) return DeviceDiscoveryResult.NetworkChanged
                fun track(service: NsdServiceInfo) {
                    if (finished || service.network != network || currentScope() != scope) return
                    if (seen.size >= MAX_TRACKED_SERVICES) {
                        partial = true
                        return
                    }
                    if (!seen.add(type to service.serviceName)) return
                    val callback = object : NsdManager.ServiceInfoCallback {
                        override fun onServiceInfoCallbackRegistered() = Unit

                        override fun onServiceInfoCallbackRegistrationFailed(errorCode: Int) {
                            partial = true
                        }

                        override fun onServiceInfoCallbackUnregistered() = Unit
                        override fun onServiceLost() = Unit

                        override fun onServiceUpdated(info: NsdServiceInfo) {
                            if (finished || info.network != network) return
                            val name = info.serviceName.take(128).filterNot {
                                it.isISOControl() ||
                                    Character.getType(it) == Character.FORMAT.toInt()
                            }.trim().ifEmpty { null }
                            for (address in info.hostAddresses.take(MAX_ADDRESSES_PER_UPDATE)) {
                                if (address.isAnyLocalAddress || address.isLoopbackAddress ||
                                    address.isMulticastAddress
                                ) {
                                    continue
                                }
                                if (scope.onLinkRoutes.none { it.matches(address) }) continue
                                val literal = address.hostAddress ?: continue
                                if (literal.length > 96 || literal in devices) continue
                                if (devices.size >= MAX_RESULTS) {
                                    partial = true
                                    break
                                }
                                devices[literal] = VisibleDevice(literal, name)
                            }
                            if (info.hostAddresses.size > MAX_ADDRESSES_PER_UPDATE) partial = true
                        }
                    }
                    try {
                        manager.registerServiceInfoCallback(service, context.mainExecutor, callback)
                        callbacks += callback
                    } catch (_: IllegalArgumentException) {
                        partial = true
                    } catch (_: SecurityException) {
                        partial = true
                    }
                }
                val listener = object : NsdManager.DiscoveryListener {
                    override fun onDiscoveryStarted(serviceType: String) {
                        registered++
                    }
                    override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                        failed++
                    }
                    override fun onServiceFound(service: NsdServiceInfo) = track(service)
                    override fun onServiceLost(service: NsdServiceInfo) = Unit
                    override fun onDiscoveryStopped(serviceType: String) = Unit
                    override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
                }
                manager.discoverServices(
                    type,
                    NsdManager.PROTOCOL_DNS_SD,
                    network,
                    context.mainExecutor,
                    listener
                )
                listeners += listener
            }
            repeat(32) {
                delay(250)
                if (currentScope() != scope) return DeviceDiscoveryResult.NetworkChanged
                if (failed == SERVICE_TYPES.size) return DeviceDiscoveryResult.Unavailable
            }
            if (registered == 0 && devices.isEmpty()) return DeviceDiscoveryResult.Unavailable
            return DeviceDiscoveryResult.Complete(
                devices.values.filterNot { it.address.substringBefore('%') in scope.localAddresses }
                    .sortedBy(VisibleDevice::address),
                partial || registered < SERVICE_TYPES.size,
                localAddress = scope.localAddresses.firstOrNull()
            )
        } catch (_: SecurityException) {
            return DeviceDiscoveryResult.Unavailable
        } catch (_: IllegalArgumentException) {
            return DeviceDiscoveryResult.Unavailable
        } catch (_: UnsupportedOperationException) {
            return DeviceDiscoveryResult.Unavailable
        } finally {
            finished = true
            listeners.forEach { listener ->
                try {
                    manager.stopServiceDiscovery(listener)
                } catch (_: IllegalArgumentException) {
                    // A failed browse may have already been removed.
                } catch (_: SecurityException) {
                    // The OS may revoke access while leaving the screen.
                }
            }
            callbacks.forEach { callback ->
                try {
                    manager.unregisterServiceInfoCallback(callback)
                } catch (_: IllegalArgumentException) {
                    // Android may already have removed a failed registration.
                } catch (_: SecurityException) {
                    // Access was revoked while discovery was running.
                }
            }
        }
    }

    private companion object {
        val SERVICE_TYPES = listOf("_http._tcp", "_https._tcp", "_ipp._tcp", "_googlecast._tcp")
        const val MAX_TRACKED_SERVICES = 16
        const val MAX_RESULTS = 128
        const val MAX_ADDRESSES_PER_UPDATE = 16
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceDiscoveryModule {
    @Binds
    abstract fun bindLocalDiscovery(adapter: AndroidLocalDeviceDiscovery): LocalDeviceDiscovery
}
