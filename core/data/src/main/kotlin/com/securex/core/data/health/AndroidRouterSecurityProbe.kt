package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.system.ErrnoException
import android.system.OsConstants
import com.securex.core.domain.health.RouterSecurityProbe
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.net.ConnectException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class AndroidRouterSecurityProbe @Inject constructor(
    @ApplicationContext private val context: Context
) : RouterSecurityProbe {
    @Volatile private var authorizedNetwork: Network? = null

    override fun authorizeCurrentNetwork() {
        authorizedNetwork = try {
            context.getSystemService(ConnectivityManager::class.java)?.activeNetwork
        } catch (_: SecurityException) {
            null
        }
    }

    override fun revokeAuthorization() {
        authorizedNetwork = null
    }
    private val inFlight = AtomicBoolean(false)
    private val worker = Executors.newSingleThreadExecutor { task ->
        Thread(task, "securex-gateway-test").apply { isDaemon = true }
    }

    override suspend fun assess(
        onChecking: (RouterService) -> Unit,
        onResult: (RouterServiceCheck) -> Unit
    ): List<RouterServiceCheck> = try {
        assessGateway(onChecking, onResult)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SecurityException) {
        all(RouterServiceResult.UNCONFIRMED)
    } catch (_: UnsupportedOperationException) {
        all(RouterServiceResult.UNCONFIRMED)
    }

    private suspend fun assessGateway(
        onChecking: (RouterService) -> Unit,
        onResult: (RouterServiceCheck) -> Unit
    ): List<RouterServiceCheck> {
        val manager = context.getSystemService(ConnectivityManager::class.java)
            ?: return all(RouterServiceResult.UNCONFIRMED)
        val network = manager.activeNetwork ?: return all(RouterServiceResult.NOT_APPLICABLE)
        if (network != authorizedNetwork) return all(RouterServiceResult.NOT_AUTHORIZED)
        val gateway = try {
            val caps = manager.getNetworkCapabilities(network)
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) != true ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            ) {
                return all(RouterServiceResult.NOT_APPLICABLE)
            }
            manager.getLinkProperties(network)?.routes.orEmpty()
                .filter { it.isDefaultRoute }.mapNotNull { it.gateway }
                .filter { isPrivateGateway(it) }.distinct().singleOrNull()
        } catch (_: SecurityException) {
            null
        } catch (_: UnsupportedOperationException) {
            null
        } ?: return all(RouterServiceResult.NOT_APPLICABLE)
        val results = mutableListOf<RouterServiceCheck>()
        for (service in RouterService.entries) {
            if (manager.activeNetwork != network) return all(RouterServiceResult.NETWORK_CHANGED)
            onChecking(service)
            val result = if (service == RouterService.UPNP) {
                probeGatewayUpnp(network, gateway)
            } else {
                probe(service) { network.socketFactory.createSocket() to gateway }
            }
            results.add(RouterServiceCheck(service, result))
            onResult(results.last())
        }
        return if (manager.activeNetwork ==
            network
        ) {
            results
        } else {
            all(RouterServiceResult.NETWORK_CHANGED)
        }
    }

    private suspend fun probe(
        service: RouterService,
        open: () -> Pair<Socket, InetAddress>
    ): RouterServiceResult {
        if (!inFlight.compareAndSet(false, true)) return RouterServiceResult.UNCONFIRMED
        return withTimeoutOrNull(3_500) {
            suspendCancellableCoroutine { continuation ->
                val socket = AtomicReference<Socket?>()
                continuation.invokeOnCancellation { closeQuietly(socket.get()) }
                worker.execute {
                    val result = try {
                        val (opened, gateway) = open()
                        socket.set(opened)
                        if (!continuation.isActive) {
                            RouterServiceResult.UNCONFIRMED
                        } else {
                            readGatewayService(opened, gateway, service)
                        }
                    } catch (failure: ConnectException) {
                        classifyConnectionFailure(failure)
                    } catch (_: Exception) {
                        RouterServiceResult.UNCONFIRMED
                    } finally {
                        closeQuietly(socket.get())
                        inFlight.set(false)
                    }
                    if (continuation.isActive) continuation.resume(result)
                }
            }
        } ?: RouterServiceResult.UNCONFIRMED
    }

    private fun all(result: RouterServiceResult) = RouterService.entries.map {
        RouterServiceCheck(it, result)
    }
}

/** Only an explicit kernel refusal proves rejection. Routing errors and timeout are not closed ports. */
internal fun classifyConnectionFailure(failure: ConnectException): RouterServiceResult =
    if ((failure.cause as? ErrnoException)?.errno == OsConstants.ECONNREFUSED) {
        RouterServiceResult.CONNECTION_REFUSED
    } else {
        RouterServiceResult.UNCONFIRMED
    }

internal fun isPrivateGateway(address: InetAddress): Boolean {
    if (address !is Inet4Address) return false
    val bytes = address.address.map { it.toInt() and 255 }
    return bytes[0] == 10 || (bytes[0] == 172 && bytes[1] in 16..31) ||
        (bytes[0] == 192 && bytes[1] == 168)
}

private fun readGatewayService(
    socket: Socket,
    gateway: InetAddress,
    service: RouterService
): RouterServiceResult {
    val port = when (service) {
        RouterService.TELNET -> 23
        RouterService.FTP -> 21
        RouterService.HTTP -> 80
        RouterService.SSH -> 22
        RouterService.UPNP -> error("UPnP uses bounded unicast UDP, not this TCP reader")
    }
    socket.soTimeout = 1_200
    socket.connect(InetSocketAddress(gateway, port), 1_200)
    if (service == RouterService.HTTP) {
        // Deliberate cleartext protocol test, fixed bytes only; no auth, cookie, URL or body.
        socket.getOutputStream().write("HEAD / HTTP/1.0\r\n\r\n".toByteArray(Charsets.US_ASCII))
        socket.getOutputStream().flush()
    }
    val buffer = ByteArray(512)
    var count = 0
    // Bound memory and reads; retain no raw banner. First full line or Telnet negotiation suffices.
    while (count < buffer.size) {
        val next = socket.getInputStream().read()
        if (next < 0) break
        buffer[count++] = next.toByte()
        if (service == RouterService.TELNET && count >= 3 &&
            classifyGatewayBanner(service, buffer.copyOf(count)) ==
            RouterServiceResult.SERVICE_RESPONDED
        ) {
            break
        }
        if (next == 10 && service != RouterService.HTTP) break
        if (service == RouterService.HTTP && count >= 4 && buffer[count - 4] == 13.toByte() &&
            buffer[count - 3] == 10.toByte() &&
            buffer[count - 2] == 13.toByte() &&
            buffer[count - 1] == 10.toByte()
        ) {
            break
        }
    }
    return classifyGatewayBanner(service, buffer.copyOf(count))
}

internal fun classifyGatewayBanner(service: RouterService, bytes: ByteArray): RouterServiceResult {
    if (bytes.size > 512) return RouterServiceResult.UNCONFIRMED
    val text = bytes.toString(Charsets.US_ASCII)
    val recognized = when (service) {
        RouterService.TELNET -> bytes.asList().windowed(3).any {
            (it[0].toInt() and 255) == 255 && (it[1].toInt() and 255) in 251..254
        }

        RouterService.FTP -> text.startsWith("220 ") && text.contains("ftp", ignoreCase = true)

        RouterService.SSH -> text.startsWith("SSH-2.0-") && text.endsWith("\r\n") &&
            text.length in 11..255 && text.substring(8).substringBefore(' ').trim().isNotEmpty()

        RouterService.UPNP -> false

        RouterService.HTTP -> (text.startsWith("HTTP/1.0 ") || text.startsWith("HTTP/1.1 ")) &&
            text.length >= 12 && (text.substring(9, 12).toIntOrNull() ?: 0) in 100..599 &&
            (text.length == 12 || text[12] in " \r\n")
    }
    return when {
        !recognized -> RouterServiceResult.UNCONFIRMED

        service == RouterService.HTTP &&
            (
                text.startsWith("HTTP/1.1 301") || text.startsWith("HTTP/1.1 302") ||
                    text.startsWith("HTTP/1.0 301") ||
                    text.startsWith("HTTP/1.0 302") ||
                    text.startsWith("HTTP/1.1 307") ||
                    text.startsWith("HTTP/1.1 308")
                ) &&
            text.lineSequence().any {
                it.startsWith("Location: https://", ignoreCase = true)
            } -> RouterServiceResult.HTTPS_REDIRECT

        else -> RouterServiceResult.SERVICE_RESPONDED
    }
}

private fun closeQuietly(socket: Socket?) {
    try {
        socket?.close()
    } catch (_: IOException) { /* No exception/log output. */ }
}
