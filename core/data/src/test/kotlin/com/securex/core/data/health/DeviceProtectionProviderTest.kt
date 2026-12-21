package com.securex.core.data.health

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DeviceProtectionProviderTest {
    @Test fun onlyDefinitiveStorageStatesCanResolveAReading() {
        assertEquals(true, encryptionActive(DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE))
        assertEquals(true, encryptionActive(DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER))
        assertEquals(false, encryptionActive(DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE))
        assertEquals(null, encryptionActive(DevicePolicyManager.ENCRYPTION_STATUS_ACTIVATING))
        assertEquals(
            null,
            encryptionActive(DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY)
        )
        assertEquals(null, encryptionActive(null))
    }

    @Test fun missingSettingsAreUnknownAndKnownDebuggingIsReview() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Settings.Global.putString(context.contentResolver, Settings.Global.ADB_ENABLED, null)
        Settings.Global.putInt(
            context.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            1
        )
        val checks = AndroidDeviceProtectionProvider(
            context,
            DeviceProtectionPolicy(),
            AndroidHealthClock()
        )
            .assess().associateBy { it.id }
        assertEquals(CheckOutcome.NOT_ASSESSED, checks[HealthCheckId.USB_DEBUGGING]!!.outcome)
        assertEquals(CheckOutcome.WARNING, checks[HealthCheckId.DEVELOPER_OPTIONS]!!.outcome)
        Settings.Global.putInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0)
        assertEquals(
            CheckOutcome.PASS,
            AndroidDeviceProtectionProvider(context, DeviceProtectionPolicy(), AndroidHealthClock())
                .assess().first { it.id == HealthCheckId.USB_DEBUGGING }.outcome
        )
    }
}
