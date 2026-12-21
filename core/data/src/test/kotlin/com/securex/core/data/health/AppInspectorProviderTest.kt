package com.securex.core.data.health

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import android.content.pm.ServiceInfo
import androidx.test.core.app.ApplicationProvider
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppInspectorProviderTest {
    @Test fun debugObservationExcludesOwnAndSystemPackagesAndMissingMetadata() {
        val debug = ApplicationInfo.FLAG_DEBUGGABLE
        assertFalse(reportedDebuggableBuild("self", "self", debug))
        assertFalse(reportedDebuggableBuild("other", "self", null))
        assertFalse(reportedDebuggableBuild("other", "self", 0))
        assertFalse(reportedDebuggableBuild("other", "self", debug or ApplicationInfo.FLAG_SYSTEM))
        assertFalse(
            reportedDebuggableBuild(
                "other",
                "self",
                debug or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
            )
        )
        assertTrue(reportedDebuggableBuild("other", "self", debug))
    }

    @Test fun launcherMetadataSeparatesDeclaredFromEnabledAccess() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = shadowOf(context.packageManager)
        val name = "example.launcher"
        val info = PackageInfo().apply {
            packageName = name
            requestedPermissions =
                arrayOf(
                    "android.permission.CAMERA",
                    "android.permission.READ_SMS",
                    "android.permission.SYSTEM_ALERT_WINDOW"
                )
            requestedPermissionsFlags = intArrayOf(2, 0, 0)
            applicationInfo = ApplicationInfo().apply {
                packageName = name
                flags = ApplicationInfo.FLAG_DEBUGGABLE
            }
            firstInstallTime = 1234
            services = arrayOf(
                ServiceInfo().apply {
                    packageName = name
                    permission = "android.permission.BIND_ACCESSIBILITY_SERVICE"
                }
            )
        }
        manager.installPackage(info)
        val result = ResolveInfo().apply {
            activityInfo =
                ActivityInfo().apply { packageName = name }
        }
        manager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            result
        )
        val report = AndroidAppInspector(context, AndroidSpecialAccessReader(context)).inspect()
        assertFalse(report.incomplete)
        val app = report.apps.single { it.packageName == name }
        assertEquals(setOf(PermissionCluster.CAMERA), app.grantedClusters)
        assertEquals(
            setOf(SpecialAccess.OVERLAY, SpecialAccess.ACCESSIBILITY),
            app.declaredSpecialAccess
        )
        assertEquals(InstallSourceStatus.UNSUPPORTED, app.installSource)
        assertTrue(app.reportedDebuggableBuild)
        assertTrue(requireNotNull(report.observedAtMillis) > 0)
        assertEquals(1234L, app.firstInstallTimeMillis)
    }

    @Test fun emptyLauncherQueryStillReturnsAnEmptyReport() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val report = AndroidAppInspector(context, AndroidSpecialAccessReader(context)).inspect()
        assertTrue(report.apps.isEmpty())
        assertFalse(report.incomplete)
    }

    @Test fun disappearedPackageMarksPartialInsteadOfPassing() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context.packageManager).addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            ResolveInfo().apply {
                activityInfo =
                    ActivityInfo().apply { packageName = "example.missing" }
            }
        )
        val inspector = AndroidAppInspector(context, AndroidSpecialAccessReader(context))
        try {
            inspector.inspect()
            fail("Unreadable packages cannot establish zero counts")
        } catch (_: IllegalStateException) {
            assertNull(inspector.latest.value)
        }

        val manager = shadowOf(context.packageManager)
        manager.installPackage(PackageInfo().apply { packageName = "example.readable" })
        manager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            ResolveInfo().apply {
                activityInfo = ActivityInfo().apply { packageName = "example.readable" }
            }
        )
        val report = inspector.inspect()
        assertTrue(report.incomplete)
        assertEquals("example.readable", report.apps.single().packageName)
    }

    @Test fun duplicateLaunchersAreDeduplicatedAndMetadataWorkIsBounded() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = shadowOf(context.packageManager)
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        repeat(201) { index ->
            val name = "example.app$index"
            manager.installPackage(PackageInfo().apply { packageName = name })
            val result = ResolveInfo().apply {
                activityInfo =
                    ActivityInfo().apply { packageName = name }
            }
            manager.addResolveInfoForIntent(intent, result)
            manager.addResolveInfoForIntent(intent, result)
        }
        val report = AndroidAppInspector(context, AndroidSpecialAccessReader(context)).inspect()
        assertTrue(report.incomplete)
        assertEquals(200, report.apps.size)
        assertEquals(200, report.apps.map { it.packageName }.distinct().size)
    }
}
