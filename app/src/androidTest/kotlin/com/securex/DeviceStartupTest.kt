package com.securex

import android.content.Intent
import android.content.pm.PackageManager
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** Separates real activity startup from Compose's virtual-clock test environment. */
@RunWith(AndroidJUnit4::class)
class DeviceStartupTest {
    @Test
    fun actualActivityReachesResumedWithoutComposeTestClock() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Match MainActivity's sanitized component-only intent, rather than ACTION_MAIN metadata.
        ActivityScenario.launch<MainActivity>(
            Intent(context, MainActivity::class.java)
        ).use { scenario ->
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
        }
    }

    @Test
    fun installedPackageHasOnlyApprovedNetworkPermissionAndNoBroadDataAccess() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        @Suppress("DEPRECATION")
        val requested = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        ).requestedPermissions.orEmpty().toSet()
        org.junit.Assert.assertTrue(requested.contains("android.permission.INTERNET"))
        for (permission in listOf(
            "android.permission.READ_SMS",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.QUERY_ALL_PACKAGES"
        )) {
            assertFalse(requested.contains(permission))
        }
    }
}
