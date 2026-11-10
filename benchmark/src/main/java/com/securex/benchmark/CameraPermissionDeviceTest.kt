package com.securex.benchmark

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.util.regex.Pattern
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** External process: revoking CAMERA may kill the target. Restores the original granted state. */
@RunWith(AndroidJUnit4::class)
class CameraPermissionDeviceTest {
    @Test
    fun deniedCameraOffersSettingsAndRecoversAfterGrantOnResume() {
        val context = InstrumentationRegistry.getInstrumentation().context
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val permission = "android.permission.CAMERA"
        assumeTrue(context.packageManager.checkPermission(permission, APP_PACKAGE) == 0)
        val allow = By.text(Pattern.compile("Allow camera|السماح بالكاميرا"))
        try {
            device.pressBack()
            device.executeShellCommand("am force-stop $APP_PACKAGE")
            device.executeShellCommand("pm revoke $APP_PACKAGE $permission")
            device.executeShellCommand(
                "am start -W -n $APP_PACKAGE/com.securex.MainActivity -f 0x10008000"
            )
            val content = device.wait(
                Until.findObject(By.text(Pattern.compile("Content|المحتوى"))),
                10_000
            )
            assertNotNull("Content tab unavailable after fresh target launch", content)
            content.parent.click()
            val qr = By.text(Pattern.compile("QR code|رمز الاستجابة السريعة"))
            var row = device.wait(Until.findObject(qr), 2_000)
            if (row == null) {
                row = device.findObject(By.scrollable(true))
                    ?.scrollUntil(Direction.DOWN, Until.findObject(qr))
            }
            assertNotNull(row)
            row.click()
            val request = device.wait(Until.findObject(allow), 5_000)
            assertNotNull(request)
            request.click()
            val deny = device.wait(
                Until.findObject(
                    By.res(
                        Pattern.compile(".*:id/permission_deny(?:_and_dont_ask_again)?_button")
                    )
                ),
                5_000
            )
            val denyControl = deny ?: device.findObject(
                By.text(
                    Pattern.compile("Don.t allow|Deny|عدم السماح|رفض")
                )
            )
            assertNotNull(denyControl)
            denyControl.click()
            assertTrue(device.wait(Until.hasObject(allow), 5_000))
            val settings = device.findObject(
                By.text(
                    Pattern.compile(
                        "Open camera settings|فتح إعدادات الكاميرا"
                    )
                )
            )
            assertNotNull(settings)
            settings.click()
            assertTrue(device.wait(Until.hasObject(By.pkg("com.android.settings")), 5_000))
            // No OEM permission toggle is guessed. Grant through shell, then test real resume.
            device.executeShellCommand("pm grant $APP_PACKAGE $permission")
            device.pressBack()
            device.waitForIdle()
            assertTrue(device.wait(Until.gone(allow), 5_000))
        } finally {
            device.executeShellCommand("pm grant $APP_PACKAGE $permission")
            device.executeShellCommand("am start -n $APP_PACKAGE/com.securex.MainActivity")
        }
    }
}
