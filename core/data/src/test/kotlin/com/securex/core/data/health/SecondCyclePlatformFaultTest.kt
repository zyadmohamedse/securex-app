package com.securex.core.data.health

import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.model.SpecialAccess
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SecondCyclePlatformFaultTest {
    @Test fun anUnreadableListenerSettingCannotReuseAnOlderPositiveObservation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reader = AndroidSpecialAccessReader(context)
        Settings.Secure.putString(
            context.contentResolver,
            "enabled_notification_listeners",
            "example.listener/Listener"
        )
        assertEquals(setOf("example.listener"), reader.read()[SpecialAccess.NOTIFICATION_LISTENER])
        Settings.Secure.putString(context.contentResolver, "enabled_notification_listeners", null)
        assertTrue(reader.read().getValue(SpecialAccess.NOTIFICATION_LISTENER).isEmpty())
    }

    @Test fun temporaryLockServiceFailureKeepsOtherDeviceValues() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val transient = object : ContextWrapper(context) {
            override fun getSystemService(name: String): Any? {
                if (name == Context.KEYGUARD_SERVICE) throw IllegalStateException()
                return super.getSystemService(name)
            }
        }
        val checks = AndroidDeviceProtectionProvider(
            transient,
            DeviceProtectionPolicy(),
            AndroidHealthClock()
        ).assess().associateBy { it.id }
        assertEquals(28L, checks.getValue(HealthCheckId.ANDROID_VERSION).number)
        assertEquals(CheckOutcome.NOT_ASSESSED, checks.getValue(HealthCheckId.SECURE_LOCK).outcome)
    }

    @Test fun anUnsupportedLockReaderCannotEraseReadableDebuggingFacts() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Settings.Global.putInt(context.contentResolver, Settings.Global.ADB_ENABLED, 1)
        val unsupported = object : ContextWrapper(context) {
            override fun getSystemService(name: String): Any? {
                if (name == Context.KEYGUARD_SERVICE) throw UnsupportedOperationException()
                return super.getSystemService(name)
            }
        }
        val checks = AndroidDeviceProtectionProvider(
            unsupported,
            DeviceProtectionPolicy(),
            AndroidHealthClock()
        )
            .assess().associateBy { it.id }
        assertEquals(CheckOutcome.NOT_ASSESSED, checks.getValue(HealthCheckId.SECURE_LOCK).outcome)
        assertEquals(CheckOutcome.WARNING, checks.getValue(HealthCheckId.USB_DEBUGGING).outcome)
    }
}
