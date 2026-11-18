package com.securex.core.data.network

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.net.VpnService
import android.os.ParcelFileDescriptor
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.network.FirewallStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], shadows = [DiscardBuilderShadow::class])
class DiscardTunnelTest {
    @Test fun networkHelpersAreSelectableWithoutEnumeratingOtherNonLauncherApps() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (name in listOf("com.google.android.gms", "not.queried.synthetic")) {
            shadowOf(context.packageManager).installPackage(
                PackageInfo().apply {
                    packageName = name
                    applicationInfo = ApplicationInfo().apply {
                        packageName = name
                        nonLocalizedLabel = name
                        enabled = true
                    }
                }
            )
        }
        val controller = AndroidInternetFirewall(context)
        val apps = controller.visibleApps()
        assertTrue(apps.any { it.packageName == "com.google.android.gms" })
        assertTrue(apps.none { it.packageName == "not.queried.synthetic" })
        assertTrue(controller.state.value.selectedPackages.isEmpty())
        assertEquals(FirewallStatus.OFF, controller.state.value.status)
    }

    @Before fun reset() {
        DiscardBuilderShadow.calls.clear()
    }

    @Test fun actualBuilderRoutesBothFamiliesAndExcludesOnlySelectedPackages() {
        val service = Robolectric.buildService(VpnService::class.java).create().get()
        assertNull(service.createDiscardTunnel(setOf("test.youtube", "test.browser")))
        val calls = DiscardBuilderShadow.calls
        assertTrue("route:0.0.0.0/0" in calls)
        assertTrue("route:::/0" in calls)
        assertEquals(
            listOf("exclude:test.youtube", "exclude:test.browser"),
            calls.filter {
                it.startsWith("exclude:")
            }
        )
        assertEquals("establish", calls.last())
        assertTrue(calls.none { it == "bypass" || it.startsWith("include:") })
    }

    @Test fun emptyAllowlistStillInstallsDefaultDenyRoutes() {
        val service = Robolectric.buildService(VpnService::class.java).create().get()
        service.createDiscardTunnel(emptySet())
        assertEquals(2, DiscardBuilderShadow.calls.count { it.startsWith("route:") })
        assertTrue(DiscardBuilderShadow.calls.none { it.startsWith("exclude:") })
    }

    @Test fun selectedAppBlockRoutesOnlySelectedAppsAndRejectsEmptySelection() {
        val service = Robolectric.buildService(VpnService::class.java).create().get()
        val mode = com.securex.core.domain.network.FirewallMode.BLOCK_SELECTED
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            service.createDiscardTunnel(emptySet(), mode)
        }
        assertTrue(DiscardBuilderShadow.calls.isEmpty())
        service.createDiscardTunnel(setOf("test.game"), mode)
        assertTrue("include:test.game" in DiscardBuilderShadow.calls)
        assertTrue(DiscardBuilderShadow.calls.none { it.startsWith("exclude:") })
    }

    @Test fun controllerNeverClaimsActiveOnStartAndRejectsStaleSessionUpdates() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = AndroidInternetFirewall(context)
        controller.start(setOf("test.a"))
        val run = controller.generation
        assertEquals(FirewallStatus.STARTING, controller.state.value.status)
        controller.active(run)
        controller.discarded(run, 10)
        assertEquals(10L, controller.state.value.discardedPackets)
        controller.stopped(run)
        controller.start(emptySet())
        controller.failed(run)
        controller.discarded(run, 99)
        controller.stopped(run)
        assertEquals(FirewallStatus.STARTING, controller.state.value.status)
        assertEquals(0L, controller.state.value.discardedPackets)
        controller.failed(controller.generation)
        assertEquals(FirewallStatus.FAILED, controller.state.value.status)
    }
}

/** Records actual platform Builder calls, but never creates a device VPN in host tests. */
@Implements(VpnService.Builder::class)
class DiscardBuilderShadow {
    @RealObject private lateinit var real: VpnService.Builder

    @Implementation fun setSession(value: String): VpnService.Builder = real

    @Implementation fun setMtu(value: Int): VpnService.Builder = real

    @Implementation fun addAddress(value: String, prefix: Int): VpnService.Builder = real

    @Implementation fun addDnsServer(value: String): VpnService.Builder = real

    @Implementation fun setBlocking(value: Boolean): VpnService.Builder = real

    @Implementation fun addRoute(value: String, prefix: Int): VpnService.Builder {
        calls.add("route:$value/$prefix")
        return real
    }

    @Implementation fun addDisallowedApplication(value: String): VpnService.Builder {
        calls.add("exclude:$value")
        return real
    }

    @Implementation fun addAllowedApplication(value: String): VpnService.Builder {
        calls.add("include:$value")
        return real
    }

    @Implementation fun allowBypass(): VpnService.Builder {
        calls.add("bypass")
        return real
    }

    @Implementation fun establish(): ParcelFileDescriptor? {
        calls.add("establish")
        return null
    }
    companion object {
        val calls = mutableListOf<String>()
    }
}
