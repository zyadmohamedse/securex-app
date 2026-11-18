package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import android.net.IpPrefix
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.RouteInfo
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketAddress
import java.net.URL
import java.net.URLConnection
import java.security.cert.Certificate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowNetwork
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], shadows = [ControlledConnectivityShadow::class, ProbeNetworkShadow::class])
class NetworkProbeAdapterTest {
    private lateinit var context: Context
    private lateinit var manager: ConnectivityManager

    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        manager = context.getSystemService(ConnectivityManager::class.java)
        ControlledConnectivityShadow.network = ShadowNetwork.newInstance(100)
        ControlledConnectivityShadow.calls = 0
        ControlledConnectivityShadow.changed = false
        ControlledConnectivityShadow.denied = false
        ProbeNetworkShadow.request = ProbeHttpsConnection()
        ProbeNetworkShadow.ports.clear()
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        val properties = LinkProperties().apply {
            interfaceName = "wlan0"
            // Synthetic API-28 fixture: the public SDK exposes route reads, not constructors.
            addRoute(
                ReflectionHelpers.callConstructor(
                    RouteInfo::class.java,
                    ClassParameter.from(
                        IpPrefix::class.java,
                        IpPrefix(InetAddress.getByName("0.0.0.0"), 0)
                    ),
                    ClassParameter.from(
                        InetAddress::class.java,
                        InetAddress.getByName("192.168.1.1")
                    ),
                    ClassParameter.from(String::class.java, "wlan0")
                )
            )
        }
        shadowOf(manager).setLinkProperties(ControlledConnectivityShadow.network, properties)
    }

    private fun routerProbe() = AndroidRouterSecurityProbe(context).apply {
        authorizeCurrentNetwork()
    }

    @Test fun httpsUsesFixedDestinationNoRedirectsCacheOrBodyAndDisconnects() = runBlocking {
        assertEquals(
            SecureConnectionResult.VERIFIED,
            AndroidSecureConnectionProbe(context).assess()
        )
        val request = ProbeNetworkShadow.request
        assertEquals(
            "https://connectivitycheck.gstatic.com/generate_204",
            ProbeNetworkShadow.lastDestination
        )
        assertFalse(request.instanceFollowRedirects)
        assertFalse(request.useCaches)
        assertEquals(4000, request.connectTimeout)
        assertEquals(4000, request.readTimeout)
        assertTrue(request.disconnected)
        assertEquals(0, request.bodyReads)
    }

    @Test fun networkChangeInvalidatesEvenSuccessfulHttpsResponse() = runBlocking {
        ControlledConnectivityShadow.changed = true
        assertEquals(
            SecureConnectionResult.NETWORK_CHANGED,
            AndroidSecureConnectionProbe(context).assess()
        )
    }

    @Test fun noNetworkNeverConnects() = runBlocking {
        ControlledConnectivityShadow.network = null
        assertEquals(
            SecureConnectionResult.NO_NETWORK,
            AndroidSecureConnectionProbe(context).assess()
        )
        assertEquals(0, ProbeNetworkShadow.request.responseReads)
    }

    @Test fun cancellingHttpsDisconnectsAndNeverPublishesSuccess() = runBlocking {
        val request = ProbeNetworkShadow.request
        request.waitForCancellation = true
        val task = async { AndroidSecureConnectionProbe(context).assess() }
        val entered = withContext(Dispatchers.IO) { request.entered.await(3, TimeUnit.SECONDS) }
        assertTrue(entered)
        task.cancelAndJoin()
        assertTrue(task.isCancelled)
        assertTrue(request.disconnected)
    }

    @Test fun gatewayPortsAndProgressStayBounded() = runBlocking {
        val started = mutableListOf<RouterService>()
        val completed = mutableListOf<RouterServiceCheck>()
        val results = routerProbe().assess(started::add, completed::add)
        assertEquals(listOf(23, 21, 80, 22), ProbeNetworkShadow.ports)
        assertEquals(RouterService.entries, started)
        assertEquals(results, completed)
        assertTrue(
            results.filter { it.service != RouterService.UPNP }.all {
                it.result == RouterServiceResult.SERVICE_RESPONDED
            }
        )
        assertEquals(RouterServiceResult.UNCONFIRMED, results.last().result)
    }

    @Test fun vpnDefaultNeverFallsBackToAnUnderlyingWifiGateway() = runBlocking {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_VPN)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        val results = routerProbe().assess({}, {})
        assertTrue(results.all { it.result == RouterServiceResult.NOT_APPLICABLE })
        assertTrue(ProbeNetworkShadow.ports.isEmpty())
    }

    @Test fun networkChangeNeverProbesAnotherGatewayOrReportsPassedTests() = runBlocking {
        val probe = routerProbe()
        ControlledConnectivityShadow.changed = true
        val results = probe.assess({}, {})
        assertTrue(results.all { it.result == RouterServiceResult.NOT_AUTHORIZED })
        assertTrue(ProbeNetworkShadow.ports.isEmpty())
    }
}

@Implements(Network::class)
class ProbeNetworkShadow : ShadowNetwork() {
    // The UDP adapter is tested with protocol fixtures; never send host test traffic.
    @Implementation override fun bindSocket(socket: DatagramSocket): Unit = throw IOException()

    @Implementation fun openConnection(url: URL): URLConnection {
        lastDestination = url.toString()
        return request
    }

    @Implementation override fun getSocketFactory(): SocketFactory = object : SocketFactory() {
        override fun createSocket(): Socket = ProbeSocket()
        override fun createSocket(host: String, port: Int): Socket = error("No host lookup allowed")
        override fun createSocket(
            host: String,
            port: Int,
            localHost: InetAddress,
            localPort: Int
        ): Socket = error("Unexpected overload")
        override fun createSocket(host: InetAddress, port: Int): Socket =
            error("Unexpected overload")
        override fun createSocket(
            address: InetAddress,
            port: Int,
            localAddress: InetAddress,
            localPort: Int
        ): Socket = error("Unexpected overload")
    }
    companion object {
        lateinit var request: ProbeHttpsConnection
        var lastDestination = ""
        val ports = mutableListOf<Int>()
    }
}

class ProbeHttpsConnection : HttpsURLConnection(URL("https://synthetic.invalid/")) {
    var disconnected = false
    var bodyReads = 0
    var responseReads = 0
    var waitForCancellation = false
    val entered = CountDownLatch(1)
    private val released = CountDownLatch(1)
    override fun getResponseCode(): Int {
        responseReads++
        entered.countDown()
        if (waitForCancellation) check(released.await(3, TimeUnit.SECONDS))
        return 204
    }
    override fun disconnect() {
        disconnected = true
        released.countDown()
    }
    override fun usingProxy() = false
    override fun connect() = Unit
    override fun getCipherSuite() = "synthetic"
    override fun getLocalCertificates(): Array<Certificate>? = null
    override fun getServerCertificates(): Array<Certificate> = emptyArray()
    override fun getInputStream(): ByteArrayInputStream {
        bodyReads++
        return ByteArrayInputStream(byteArrayOf())
    }
}

private class ProbeSocket : Socket() {
    private var bytes = ByteArrayInputStream(byteArrayOf())
    override fun connect(endpoint: SocketAddress, timeout: Int) {
        val port = (endpoint as InetSocketAddress).port
        ProbeNetworkShadow.ports.add(port)
        bytes = ByteArrayInputStream(
            when (port) {
                23 -> byteArrayOf(255.toByte(), 251.toByte(), 1)
                21 -> "220 synthetic FTP\r\n".toByteArray()
                22 -> "SSH-2.0-synthetic\r\n".toByteArray()
                else -> "HTTP/1.1 200 OK\r\n\r\n".toByteArray()
            }
        )
    }
    override fun setSoTimeout(timeout: Int) = Unit
    override fun getInputStream() = bytes
    override fun getOutputStream() = ByteArrayOutputStream()
}
