package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.NetworkPosturePolicy
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowNetwork
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [31],
    shadows = [ControlledConnectivityShadow::class, ControlledWifiSecurityShadow::class]
)
class NetworkFactIsolationTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var caps: NetworkCapabilities

    @Before fun setup() {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        ControlledWifiSecurityShadow.deny = false
        ControlledConnectivityShadow.notReady = 0
        ControlledConnectivityShadow.capsCalls = 0
        ControlledConnectivityShadow.network = ShadowNetwork.newInstance(100)
        ControlledConnectivityShadow.changed = false
        ControlledConnectivityShadow.denied = false
        ControlledConnectivityShadow.calls = 0
        caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(caps).setTransportInfo(Shadow.newInstanceOf(WifiInfo::class.java))
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
    }

    @Test fun lateSecurityIsRecoveredButPskDoesNotProveCipherStrength() = runBlocking {
        val checks = AndroidNetworkPostureProvider(context, NetworkPosturePolicy()).assess()
        val wifi = checks.single { it.id == HealthCheckId.WIFI_SECURITY }
        assertEquals(2, ControlledConnectivityShadow.capsCalls)
        assertEquals(HealthObservation.WIFI_PERSONAL, wifi.observation)
        assertEquals(CheckOutcome.NOT_ASSESSED, wifi.outcome)
    }

    @Test fun vpnNeverUsesUnderlyingWifiEvenWhenAdvertised() = runBlocking {
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_VPN)
        val checks = AndroidNetworkPostureProvider(context, NetworkPosturePolicy()).assess()
        val wifi = checks.single { it.id == HealthCheckId.WIFI_SECURITY }
        assertEquals(1, ControlledConnectivityShadow.capsCalls)
        assertEquals(HealthObservation.UNKNOWN, wifi.observation)
        assertEquals(CheckOutcome.NOT_ASSESSED, wifi.outcome)
    }

    @Test fun deniedWifiSecurityDoesNotEraseReadableConnectivityFacts() = runBlocking {
        ControlledWifiSecurityShadow.deny = true
        val checks = AndroidNetworkPostureProvider(
            context,
            NetworkPosturePolicy()
        ).assess().associateBy {
            it.id
        }
        assertEquals(
            CheckOutcome.NOT_ASSESSED,
            checks.getValue(HealthCheckId.WIFI_SECURITY).outcome
        )
        assertEquals(
            CheckOutcome.PASS,
            checks.getValue(HealthCheckId.VALIDATED_CONNECTIVITY).outcome
        )
        assertEquals(CheckOutcome.PASS, checks.getValue(HealthCheckId.CAPTIVE_PORTAL).outcome)
    }
}

@Implements(WifiInfo::class)
class ControlledWifiSecurityShadow {
    companion object {
        var deny = false
    }

    @Implementation
    fun getCurrentSecurityType(): Int = when {
        deny -> throw SecurityException()
        ControlledConnectivityShadow.capsCalls < 2 -> WifiInfo.SECURITY_TYPE_UNKNOWN
        else -> WifiInfo.SECURITY_TYPE_PSK
    }
}
