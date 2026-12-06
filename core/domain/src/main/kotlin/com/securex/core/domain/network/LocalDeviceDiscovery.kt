package com.securex.core.domain.network

interface LocalDeviceDiscovery {
    fun currentScope(): DiscoveryScope?
    suspend fun discover(scope: DiscoveryScope): DeviceDiscoveryResult
}

interface DiscoveryScope

data class VisibleDevice(val address: String, val advertisedName: String?)

sealed interface DeviceDiscoveryResult {
    data class Complete(
        val devices: List<VisibleDevice>,
        val partial: Boolean,
        val localAddress: String? = null
    ) : DeviceDiscoveryResult
    data object NetworkChanged : DeviceDiscoveryResult
    data object Unavailable : DeviceDiscoveryResult
}
