package com.securex.navigation

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import com.securex.core.model.SpecialAccess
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
class InspectorSettingsNavigatorTest {
    private class RecordingContext : ContextWrapper(RuntimeEnvironment.getApplication()) {
        var intent: Intent? = null
        var failure: RuntimeException? = null
        override fun startActivity(intent: Intent) {
            failure?.let { throw it }
            this.intent = intent
        }
    }

    @Test fun invalidTargetsCannotBecomeAnIntentAndValidPackageUsesFixedSettingsAction() {
        val context = RecordingContext()
        listOf(
            "https://example.com",
            "example.app?query=1",
            "example/app",
            "x".repeat(256)
        ).forEach {
            assertFalse(openInspectedAppSettings(context, it))
        }
        assertNull(context.intent)
        assertTrue(openInspectedAppSettings(context, "example.app"))
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.intent?.action)
        assertEquals("package:example.app", context.intent?.dataString)
    }

    @Test fun allCategoriesRouteToPublicFixedActionsWithoutPackageOrPermissionChanges() {
        val actions =
            listOf(
                Settings.ACTION_ACCESSIBILITY_SETTINGS,
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Settings.ACTION_SECURITY_SETTINGS,
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES
            )
        val context = RecordingContext()
        SpecialAccess.entries.zip(actions).forEach { (access, action) ->
            assertTrue(openSpecialAccessSettings(context, access))
            assertEquals(action, context.intent?.action)
            assertNull(context.intent?.data)
        }
    }

    @Test fun unavailableOrDeniedSettingsRemainRecoverable() {
        val context = RecordingContext()
        listOf(ActivityNotFoundException(), SecurityException()).forEach { failure ->
            context.failure = failure
            assertFalse(openSpecialAccessSettings(context, SpecialAccess.OVERLAY))
            assertFalse(openInspectedAppSettings(context, "example.app"))
        }
    }
}
