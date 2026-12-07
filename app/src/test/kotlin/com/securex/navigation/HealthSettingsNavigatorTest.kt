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
        var rejectedAction: String? = null
        val attempts = mutableListOf<String?>()

        override fun startActivity(intent: Intent) {
            attempts += intent.action
            if (rejectedAction == null || intent.action == rejectedAction) failure?.let { throw it }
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
    fun developerShortcutUnavailableOrDeniedFallsBackToPhoneSettings() {
        for (failure in listOf(ActivityNotFoundException(), SecurityException())) {
            val context = RecordingContext().apply {
                rejectedAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
                this.failure = failure
            }
            assertTrue(openHealthSettings(context, HealthAction.DEVELOPER_SETTINGS))
            assertEquals(
                listOf(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, Settings.ACTION_SETTINGS),
                context.attempts
            )
            assertNull(context.captured?.data)
            assertNull(context.captured?.extras)
        }
    }

    @Test
    fun findingShortcutReportsIfDeveloperOptionsCannotOpen() {
        val context = RecordingContext().apply {
            rejectedAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
            failure = ActivityNotFoundException()
        }
        assertFalse(openDeveloperOptions(context))
        assertEquals(listOf(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS), context.attempts)
        assertTrue(openHealthSettings(context, HealthAction.SYSTEM_SETTINGS))
        assertEquals(Settings.ACTION_SETTINGS, context.captured?.action)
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
