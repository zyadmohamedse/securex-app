package com.securex.core.data.health

import android.net.Network
import com.securex.core.domain.health.RouterServiceResult
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

// One task maximum, no multicast, no fetching the response LOCATION or configuring a device.
private val upnpInFlight = AtomicBoolean(false)
private val upnpWorker = Executors.newSingleThreadExecutor { task ->
    Thread(task, "securex-gateway-discovery").apply { isDaemon = true }
}

internal suspend fun probeGatewayUpnp(network: Network, gateway: InetAddress): RouterServiceResult {
    if (!isPrivateGateway(gateway) || !upnpInFlight.compareAndSet(false, true)) {
        return RouterServiceResult.UNCONFIRMED
    }
    return withTimeoutOrNull(2500) {
        suspendCancellableCoroutine { continuation ->
            val current = AtomicReference<DatagramSocket?>()
            continuation.invokeOnCancellation { current.get()?.close() }
            upnpWorker.execute {
                val result = try {
                    DatagramSocket().use { socket ->
                        current.set(socket)
                        if (!continuation.isActive) {
                            RouterServiceResult.UNCONFIRMED
                        } else {
                            network.bindSocket(socket)
                            socket.soTimeout = 1500
                            val request = (
                                "M-SEARCH * HTTP/1.1\r\nHOST: ${gateway.hostAddress}:1900\r\n" +
                                    "MAN: \"ssdp:discover\"\r\nMX: 1\r\nST: upnp:rootdevice\r\n\r\n"
                                ).toByteArray(Charsets.US_ASCII)
                            socket.send(DatagramPacket(request, request.size, gateway, 1900))
                            val response = DatagramPacket(ByteArray(1025), 1025)
                            socket.receive(response)
                            if (response.address == gateway && response.port == 1900) {
                                classifyUpnpResponse(response.data.copyOf(response.length))
                            } else {
                                RouterServiceResult.UNCONFIRMED
                            }
                        }
                    }
                } catch (_: Exception) {
                    RouterServiceResult.UNCONFIRMED
                } finally {
                    current.get()?.close()
                    upnpInFlight.set(false)
                }
                if (continuation.isActive) continuation.resume(result)
            }
        }
    } ?: RouterServiceResult.UNCONFIRMED
}

internal fun classifyUpnpResponse(bytes: ByteArray): RouterServiceResult {
    if (bytes.size > 1024) return RouterServiceResult.UNCONFIRMED
    val lines = bytes.toString(Charsets.US_ASCII).lineSequence().toList()
    return if (lines.firstOrNull()?.trimEnd() == "HTTP/1.1 200 OK" &&
        lines.any { it.trim().equals("ST: upnp:rootdevice", ignoreCase = true) } &&
        lines.any {
            it.startsWith("USN:", ignoreCase = true) &&
                it.contains("uuid:", ignoreCase = true)
        }
    ) {
        RouterServiceResult.SERVICE_RESPONDED
    } else {
        RouterServiceResult.UNCONFIRMED
    }
}
