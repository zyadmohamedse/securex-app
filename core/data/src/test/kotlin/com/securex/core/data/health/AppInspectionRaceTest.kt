package com.securex.core.data.health

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.InstallSourceInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import com.securex.core.model.InstallSourceStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowApplicationPackageManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31], shadows = [DisappearingInstallSourceShadow::class])
class AppInspectionRaceTest {
    @Test fun installerFailureKeepsPackageEvidence() = runBlocking {
        val report = inspect("example.unsupported")
        assertTrue(report.incomplete)
        assertEquals(InstallSourceStatus.UNKNOWN, report.apps.single().installSource)
    }

    @Test(expected = CancellationException::class)
    fun cancellationIsNotAnEmptyReport() {
        runBlocking { inspect("example.cancelled") }
    }

    @Test
    fun uninstallBetweenMetadataAndInstallerReadsMarksTheObservationPartial() = runBlocking {
        val report = inspect("example.disappearing")
        assertTrue(report.incomplete)
        assertEquals(InstallSourceStatus.UNKNOWN, report.apps.single().installSource)
    }

    private suspend fun inspect(name: String): com.securex.core.model.AppInspection {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = shadowOf(context.packageManager)
        manager.installPackage(PackageInfo().apply { packageName = name })
        manager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            ResolveInfo().apply {
                activityInfo = ActivityInfo().apply { packageName = name }
            }
        )
        return AndroidAppInspector(context, AndroidSpecialAccessReader(context)).inspect()
    }
}

@Implements(className = "android.app.ApplicationPackageManager")
class DisappearingInstallSourceShadow : ShadowApplicationPackageManager() {
    @Implementation
    override fun getInstallSourceInfo(packageName: String): InstallSourceInfo = when (packageName) {
        "example.unsupported" -> throw UnsupportedOperationException()
        "example.cancelled" -> throw CancellationException()
        else -> throw PackageManager.NameNotFoundException()
    }
}
