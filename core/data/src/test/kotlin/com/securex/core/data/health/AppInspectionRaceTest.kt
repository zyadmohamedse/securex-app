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
    @Test
    fun uninstallBetweenMetadataAndInstallerReadsMarksTheObservationPartial() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = shadowOf(context.packageManager)
        val name = "example.disappearing"
        manager.installPackage(PackageInfo().apply { packageName = name })
        manager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            ResolveInfo().apply {
                activityInfo = ActivityInfo().apply { packageName = name }
            }
        )
        val report = AndroidAppInspector(context, AndroidSpecialAccessReader(context)).inspect()
        assertTrue(report.incomplete)
        assertEquals(InstallSourceStatus.UNKNOWN, report.apps.single().installSource)
    }
}

@Implements(className = "android.app.ApplicationPackageManager")
class DisappearingInstallSourceShadow : ShadowApplicationPackageManager() {
    @Implementation
    override fun getInstallSourceInfo(packageName: String): InstallSourceInfo =
        throw PackageManager.NameNotFoundException()
}
