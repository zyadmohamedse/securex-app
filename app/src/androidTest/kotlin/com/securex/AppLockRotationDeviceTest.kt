package com.securex

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.applock.AppLockActivity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real private host, no owner secret, inventory selection, enforcement target or screenshot. */
@RunWith(AndroidJUnit4::class)
class AppLockRotationDeviceTest {
    @Test fun rotationReflowsRealLockHostWithoutDestroyingOrFinishingIt() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ActivityScenario.launch<AppLockActivity>(
            Intent(context, AppLockActivity::class.java)
        ).use { scenario ->
            var original: AppLockActivity? = null
            scenario.onActivity { activity ->
                original = activity
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
            fun awaitOrientation(orientation: Int) {
                val deadline = SystemClock.elapsedRealtime() + 10_000L
                var matched = false
                while (!matched && SystemClock.elapsedRealtime() < deadline) {
                    scenario.onActivity { activity ->
                        assertSame("Rotation must not discard the lock host", original, activity)
                        assertFalse(activity.isFinishing)
                        matched = activity.resources.configuration.orientation == orientation
                    }
                    if (!matched) SystemClock.sleep(50)
                }
                assertTrue("Lock layout did not reach requested orientation", matched)
            }
            awaitOrientation(Configuration.ORIENTATION_LANDSCAPE)
            scenario.onActivity {
                it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            awaitOrientation(Configuration.ORIENTATION_PORTRAIT)
        }
    }
}
