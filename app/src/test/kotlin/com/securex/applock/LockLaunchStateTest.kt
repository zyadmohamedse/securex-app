package com.securex.applock

import android.content.Intent
import android.os.Bundle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class LockLaunchStateTest {
    @Test fun appIdentityCannotInjectControlTextOrUnboundedLabels() {
        org.junit.Assert.assertEquals("BadLabel", appLockDisplayLabel("\u202eBad\nLabel"))
        org.junit.Assert.assertEquals(80, appLockDisplayLabel("a".repeat(1000)).length)
        org.junit.Assert.assertEquals("", appLockDisplayLabel("\n\t\u2066"))
    }

    @Test fun foregroundObservationRequiresReadableCompletedSetup() {
        val config = com.securex.core.domain.applock.AppLockConfiguration()
        assertFalse(lockObservationEnabled(config))
        assertFalse(lockObservationEnabled(config.copy(loading = false)))
        assertFalse(lockObservationEnabled(config.copy(configured = true)))
        assertFalse(
            lockObservationEnabled(
                config.copy(loading = false, configured = true, readFailed = true)
            )
        )
        assertTrue(lockObservationEnabled(config.copy(loading = false, configured = true)))
    }

    @Test fun enforcementSurvivesRotationAfterInternalIntentIsCleared() {
        val original = Intent().putExtra(AppLockActivity.ENFORCE, true)
        assertTrue(enforcementMode(null, original))
        val saved = Bundle().apply { putBoolean(AppLockActivity.ENFORCE, true) }
        assertTrue(enforcementMode(saved, Intent()))
        assertFalse(enforcementMode(null, Intent()))
    }

    @Test fun onlyVerifiedSystemBiometricSurfaceIsIgnoredDuringAnActivePrompt() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val name = "com.samsung.android.biometrics.app.setting"
        val info = android.content.pm.PackageInfo().apply {
            packageName = name
            applicationInfo = android.content.pm.ApplicationInfo().apply {
                packageName = name
                flags = android.content.pm.ApplicationInfo.FLAG_SYSTEM
            }
        }
        org.robolectric.Shadows.shadowOf(context.packageManager).installPackage(info)
        assertFalse(isSystemAuthenticationSurface(context, name, false))
        assertTrue(isSystemAuthenticationSurface(context, name, true))
        assertFalse(isSystemAuthenticationSurface(context, "org.example.other", true))
        info.applicationInfo!!.flags = 0
        org.robolectric.Shadows.shadowOf(context.packageManager).installPackage(info)
        assertFalse(isSystemAuthenticationSurface(context, name, true))
    }
}
