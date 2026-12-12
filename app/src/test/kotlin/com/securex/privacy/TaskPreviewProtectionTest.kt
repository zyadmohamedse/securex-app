package com.securex.privacy

import android.app.Activity
import android.app.Application
import android.view.WindowManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class TaskPreviewProtectionTest {
    class RecordingActivity : Activity() {
        var screenshots: Boolean? = null

        override fun setRecentsScreenshotEnabled(enabled: Boolean) {
            screenshots = enabled
        }
    }

    @Test
    @Config(sdk = [37])
    fun modernAndroidDisablesTaskSnapshots() {
        val activity = Robolectric.buildActivity(RecordingActivity::class.java).setup().get()
        TaskPreviewProtection(activity).install()
        assertEquals(false, activity.screenshots)
    }

    @Test
    @Config(sdk = [26, 28, 31])
    fun pauseProtectsWindowAndPreservesExistingPolicy() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val flag = WindowManager.LayoutParams.FLAG_SECURE
        val policy = TaskPreviewProtection(activity)
        policy.install()
        policy.pause()
        assertEquals(flag, activity.window.attributes.flags and flag)
        policy.resume()
        assertEquals(0, activity.window.attributes.flags and flag)
        activity.window.addFlags(flag)
        policy.pause()
        policy.resume()
        assertEquals(flag, activity.window.attributes.flags and flag)
    }
}
