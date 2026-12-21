package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.ProxyInfo
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.NetworkPosturePolicy
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowConnectivityManager
import org.robolectric.shadows.ShadowNetwork
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 28, 31], shadows = [ControlledConnectivityShadow::class])
class NetworkPostureProviderTest {
    private lateinit var context: Context
    private lateinit var manager: ConnectivityManager

    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        manager = context.getSystemService(ConnectivityManager::class.java)
        ControlledConnectivityShadow.network = ShadowNetwork.newInstance(100)
        ControlledConnectivityShadow.changed = false
        ControlledConnectivityShadow.denied = false
        ControlledConnectivityShadow.calls = 0
        ControlledConnectivityShadow.linkCalls = 0
        ControlledConnectivityShadow.capsCalls = 0
        ControlledConnectivityShadow.notReady = 0
        ControlledConnectivityShadow.firstRouteMissing = false
    }
    private fun provider() = AndroidNetworkPostureProvider(context, NetworkPosturePolicy())

    @Test fun transientlyMissingDefaultIsRetriedBeforeReadingTheLink() = runBlocking {
        ControlledConnectivityShadow.firstRouteMissing = true
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        val checks = provider().assess()
        assertEquals(
            CheckOutcome.PASS,
            checks.single { it.id == HealthCheckId.VALIDATED_CONNECTIVITY }.outcome
        )
        assertTrue(checks.none { it.observation == HealthObservation.NO_CONNECTION })
    }

    @Test fun api28SupportsConnectivityButCannotInventWifiSecurity() = runBlocking {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        shadowOf(manager).setLinkProperties(ControlledConnectivityShadow.network, LinkProperties())
        val checks = provider().assess().associateBy { it.id }
        assertEquals(
            if (Build.VERSION.SDK_INT <
                31
            ) {
                CapabilityAvailability.UNSUPPORTED
            } else {
                CapabilityAvailability.UNAVAILABLE
            },
            checks[HealthCheckId.WIFI_SECURITY]!!.availability
        )
        assertEquals(CheckOutcome.PASS, checks[HealthCheckId.VALIDATED_CONNECTIVITY]!!.outcome)
        assertEquals(CheckOutcome.NOT_ASSESSED, checks[HealthCheckId.PRIVATE_DNS]!!.outcome)
    }

    @Test fun lateCapabilitiesAndLinkRecoverOnceOnTheSameConnection() = runBlocking {
        val network = requireNotNull(ControlledConnectivityShadow.network)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(manager).setNetworkCapabilities(network, caps)
        shadowOf(manager).setLinkProperties(network, LinkProperties())
        ControlledConnectivityShadow.notReady = 1
        val checks = provider().assess().associateBy { it.id }
        assertEquals(2, ControlledConnectivityShadow.capsCalls)
        assertEquals(2, ControlledConnectivityShadow.linkCalls)
        assertEquals(
            CheckOutcome.PASS,
            checks.getValue(HealthCheckId.VALIDATED_CONNECTIVITY).outcome
        )
        assertEquals(
            HealthObservation.DISABLED,
            checks.getValue(HealthCheckId.NETWORK_PROXY).observation
        )
    }

    @Test fun missingCapabilitiesStillAllowIndependentLinkEvidence() = runBlocking {
        val network = requireNotNull(ControlledConnectivityShadow.network)
        shadowOf(manager).setLinkProperties(network, LinkProperties())
        val checks = provider().assess().associateBy { it.id }
        assertEquals(2, ControlledConnectivityShadow.capsCalls)
        assertEquals(1, ControlledConnectivityShadow.linkCalls)
        assertEquals(
            HealthObservation.DISABLED,
            checks.getValue(HealthCheckId.NETWORK_PROXY).observation
        )
        assertEquals(
            CheckOutcome.NOT_ASSESSED,
            checks.getValue(HealthCheckId.VALIDATED_CONNECTIVITY).outcome
        )
    }

    @Test fun connectionChangeDuringRetryDiscardsEvenTheReadableLink() = runBlocking {
        ControlledConnectivityShadow.changed = true
        ControlledConnectivityShadow.notReady = 1
        assertTrue(provider().assess().all { it.observation == HealthObservation.READ_ERROR })
        assertEquals(1, ControlledConnectivityShadow.capsCalls)
    }

    @Test fun noDefaultNetworkDoesNotPass() = runBlocking {
        ControlledConnectivityShadow.network = null
        assertTrue(provider().assess().all { it.outcome == CheckOutcome.NOT_ASSESSED })
    }

    @Test fun deniedReadIsUnassessedAndDoesNotThrowSensitiveException() = runBlocking {
        ControlledConnectivityShadow.denied = true
        assertTrue(
            provider().assess().all {
                it.availability ==
                    CapabilityAvailability.PERMISSION_REQUIRED &&
                    it.outcome == CheckOutcome.NOT_ASSESSED
            }
        )
    }

    @Test fun networkChangeDiscardsMixedSnapshot() = runBlocking {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        ControlledConnectivityShadow.changed = true
        assertTrue(provider().assess().all { it.observation == HealthObservation.READ_ERROR })
    }

    @Test fun proxyPresenceIsReadWithoutCreatingSecurityPassOrAttackFinding() = runBlocking {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        for (configured in listOf(false, true)) {
            val properties = LinkProperties()
            if (configured) properties.httpProxy = ProxyInfo.buildDirectProxy("proxy.invalid", 8080)
            shadowOf(manager).setLinkProperties(ControlledConnectivityShadow.network, properties)
            val proxy = provider().assess().first { it.id == HealthCheckId.NETWORK_PROXY }
            assertEquals(
                if (configured) HealthObservation.ENABLED else HealthObservation.DISABLED,
                proxy.observation
            )
            assertEquals(CheckOutcome.NOT_ASSESSED, proxy.outcome)
        }
    }

    @Test fun absentLinkPropertiesCannotMeanNoProxy() = runBlocking {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        shadowOf(manager).setLinkProperties(ControlledConnectivityShadow.network, null)
        val checks = provider().assess().associateBy { it.id }
        assertEquals(
            HealthObservation.UNKNOWN,
            checks.getValue(HealthCheckId.NETWORK_PROXY).observation
        )
        assertEquals(
            CheckOutcome.PASS,
            checks.getValue(HealthCheckId.VALIDATED_CONNECTIVITY).outcome
        )
    }

    @Test
    @Config(sdk = [28])
    fun unsupportedPrivateDnsDoesNotEraseIndependentConnectivityFacts() = runBlocking {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
        ControlledConnectivityShadow.unsupportedDns = true
        try {
            val checks = provider().assess().associateBy { it.id }
            assertEquals(
                CheckOutcome.NOT_ASSESSED,
                checks.getValue(HealthCheckId.PRIVATE_DNS).outcome
            )
            assertEquals(
                CheckOutcome.PASS,
                checks.getValue(HealthCheckId.VALIDATED_CONNECTIVITY).outcome
            )
            assertEquals(
                HealthObservation.UNKNOWN,
                checks.getValue(HealthCheckId.NETWORK_PROXY).observation
            )
        } finally {
            ControlledConnectivityShadow.unsupportedDns = false
        }
    }
}

/** Synthetic platform boundary only; not a detector or network attack simulation. */
@Implements(ConnectivityManager::class)
class ControlledConnectivityShadow : ShadowConnectivityManager() {
    @Implementation
    override fun getNetworkCapabilities(network: Network): NetworkCapabilities? {
        if (++capsCalls <= notReady) return null
        return super.getNetworkCapabilities(network)
    }

    @Implementation
    override fun getLinkProperties(network: Network): LinkProperties? {
        if (++linkCalls <= notReady) return null
        if (unsupportedDns) throw UnsupportedOperationException()
        return super.getLinkProperties(network)
    }

    @Implementation
    override fun getActiveNetwork(): Network? {
        if (denied) throw SecurityException()
        calls++
        if (firstRouteMissing && calls == 1) return null
        return if (changed && calls > 1) ShadowNetwork.newInstance(101) else network
    }
    companion object {
        var network: Network? = null
        var firstRouteMissing = false
        var changed = false
        var denied = false
        var calls = 0
        var unsupportedDns = false
        var linkCalls = 0
        var capsCalls = 0
        var notReady = 0
    }
}
