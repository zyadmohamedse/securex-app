package com.securex.navigation

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import com.securex.core.model.health.HealthAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
class HealthSettingsNavigatorTest {
    private class RecordingContext : ContextWrapper(RuntimeEnvironment.getApplication()) {
        var captured: Intent? = null
        var failure: RuntimeException? = null

        override fun startActivity(intent: Intent) {
            failure?.let { throw it }
            captured = intent
        }
    }

    @Test
    fun everyHealthActionUsesFixedSettingsWithoutAnalysisPayload() {
        val expected = mapOf(
            HealthAction.SECURITY_SETTINGS to Settings.ACTION_SECURITY_SETTINGS,
            HealthAction.SYSTEM_SETTINGS to Settings.ACTION_SETTINGS,
            HealthAction.DEVELOPER_SETTINGS to Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            HealthAction.NETWORK_SETTINGS to Settings.ACTION_WIRELESS_SETTINGS
        )
        val context = RecordingContext()
        for ((action, destination) in expected) {
            assertTrue(openHealthSettings(context, action))
            assertEquals(destination, context.captured?.action)
            assertNull(context.captured?.data)
            assertNull(context.captured?.extras)
        }
    }

    @Test
    fun unavailableAndDeniedActionsFailWithoutInventingSuccess() {
        val context = RecordingContext()
        for (failure in listOf(ActivityNotFoundException(), SecurityException())) {
            context.failure = failure
            for (action in HealthAction.entries) {
                assertFalse(openHealthSettings(context, action))
                assertNull(context.captured)
            }
        }
    }
}
