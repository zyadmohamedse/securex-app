package com.securex.core.data.health

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ResolveInfo
import android.content.pm.ServiceInfo
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.test.core.app.ApplicationProvider
import com.securex.core.model.SpecialAccess
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SpecialAccessReaderTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test fun supportedPublicApisReturnPositiveObservationsWithoutOverlayOrInstallGuesses() {
        val service = AccessibilityServiceInfo()
        ReflectionHelpers.setField(
            service,
            "mResolveInfo",
            ResolveInfo().apply {
                serviceInfo = ServiceInfo().apply { packageName = "example.accessibility" }
            }
        )
        shadowOf(context.getSystemService(AccessibilityManager::class.java))
            .setEnabledAccessibilityServiceList(listOf(service))
        shadowOf(context.getSystemService(DevicePolicyManager::class.java))
            .setActiveAdmin(ComponentName("example.admin", "Admin"))
        Settings.Secure.putString(
            context.contentResolver,
            "enabled_notification_listeners",
            "example.listener/Listener"
        )
        val facts = AndroidSpecialAccessReader(context).read()
        assertEquals(setOf("example.accessibility"), facts[SpecialAccess.ACCESSIBILITY])
        assertEquals(setOf("example.admin"), facts[SpecialAccess.DEVICE_ADMIN])
        assertEquals(setOf("example.listener"), facts[SpecialAccess.NOTIFICATION_LISTENER])
        assertTrue(SpecialAccess.OVERLAY !in facts && SpecialAccess.INSTALL_UNKNOWN_APPS !in facts)
    }

    @Test fun noPositiveObservationIsNotAnEnabledOrDisabledClaim() {
        Settings.Secure.putString(context.contentResolver, "enabled_notification_listeners", "")
        assertTrue(AndroidSpecialAccessReader(context).read().values.all { it.isEmpty() })
    }

    @Test fun deniedCategoryDoesNotDiscardAnotherObservedCategory() {
        shadowOf(context.getSystemService(DevicePolicyManager::class.java))
            .setActiveAdmin(ComponentName("example.admin", "Admin"))
        val denied = object : ContextWrapper(context) {
            override fun getSystemService(name: String): Any? {
                if (name == Context.ACCESSIBILITY_SERVICE) throw SecurityException()
                return super.getSystemService(name)
            }
        }
        val facts = AndroidSpecialAccessReader(denied).read()
        assertTrue(facts.getValue(SpecialAccess.ACCESSIBILITY).isEmpty())
        assertEquals(setOf("example.admin"), facts[SpecialAccess.DEVICE_ADMIN])
    }

    @Test(expected = CancellationException::class)
    fun cancellationIsNotConvertedIntoMissingAccess() {
        val cancelled = object : ContextWrapper(context) {
            override fun getSystemService(name: String): Any? = throw CancellationException()
        }
        AndroidSpecialAccessReader(cancelled).read()
    }
}
