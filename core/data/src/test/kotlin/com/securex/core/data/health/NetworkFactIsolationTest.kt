package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.NetworkPosturePolicy
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
    shadows = [ControlledConnectivityShadow::class, DeniedWifiSecurityShadow::class]
)
class NetworkFactIsolationTest {
    @Test
    fun deniedWifiSecurityDoesNotEraseReadableConnectivityFacts() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = context.getSystemService(ConnectivityManager::class.java)
        ControlledConnectivityShadow.network = ShadowNetwork.newInstance(100)
        ControlledConnectivityShadow.changed = false
        ControlledConnectivityShadow.denied = false
        ControlledConnectivityShadow.calls = 0
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(caps).setTransportInfo(Shadow.newInstanceOf(WifiInfo::class.java))
        shadowOf(manager).setNetworkCapabilities(ControlledConnectivityShadow.network, caps)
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
class DeniedWifiSecurityShadow {
    @Implementation
    fun getCurrentSecurityType(): Int = throw SecurityException()
}
