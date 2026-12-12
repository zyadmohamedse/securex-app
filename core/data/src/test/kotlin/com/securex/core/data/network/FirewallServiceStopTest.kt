package com.securex.core.data.network

import android.content.Context
import android.content.Intent
import android.os.ParcelFileDescriptor
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class FirewallServiceStopTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun revocationEndsActiveStatusAndIgnoresLateCallbacks() = runTest {
        val service = Robolectric.buildService(InternetFirewallService::class.java).get()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = AndroidInternetFirewall(context)
        service.controller = controller
        controller.start(emptySet())
        val run = controller.generation
        controller.active(run)
        service.onRevoke()
        assertEquals(FirewallStatus.STOPPING, controller.state.value.status)
        controller.active(run)
        controller.discarded(run, 300)
        assertEquals(0L, controller.state.value.discardedPackets)
        service.onDestroy()
        assertEquals(FirewallStatus.OFF, controller.state.value.status)
    }

    @Test fun stopClosesTheActualDescriptorWithoutWaitingForOnDestroy() = runTest {
        // Attach without onCreate: supply the controller directly instead of Hilt injection.
        val service = Robolectric.buildService(InternetFirewallService::class.java).get()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = AndroidInternetFirewall(context)
        service.controller = controller
        controller.start(emptySet())
        controller.active(controller.generation)
        val pipe = ParcelFileDescriptor.createPipe()
        try {
            val sessionType = Class.forName(
                "com.securex.core.data.network.InternetFirewallService\$DiscardSession"
            )
            val constructor = sessionType.getDeclaredConstructor(
                ParcelFileDescriptor::class.java,
                Long::class.javaPrimitiveType
            )
            constructor.isAccessible = true
            val current = constructor.newInstance(pipe[0], controller.generation)
            service.javaClass.getDeclaredField("session").apply {
                isAccessible = true
            }.set(service, current)
            controller.stop()
            service.onStartCommand(Intent().setAction(InternetFirewallService.ACTION_STOP), 0, 1)
            // This assertion precedes destruction and persistence completion: the original defect.
            assertFalse(pipe[0].fileDescriptor.valid())
            val command = service.javaClass.getDeclaredField("command").apply {
                isAccessible = true
            }.get(service) as Job
            command.join()
            assertEquals(FirewallStatus.OFF, controller.state.value.status)
            assertFalse(controller.rules.read().enabled)
        } finally {
            pipe.forEach { it.close() }
            service.onDestroy()
        }
    }
}
