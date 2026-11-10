package com.securex

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Actual shared shell + stateless debug fixtures; never a live scan or device acceptance claim. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class NativeConsumerGalleryRenderTest {
    @get:Rule(order = 0)
    val testActivity = object : ExternalResource() {
        override fun before() {
            val context = RuntimeEnvironment.getApplication()
            shadowOf(context.packageManager).addOrUpdateActivity(
                ActivityInfo().apply {
                    name = ComponentActivity::class.java.name
                    packageName = context.packageName
                    applicationInfo = context.applicationInfo
                    exported = false
                }
            )
        }
    }

    @get:Rule(order = 1)
    val compose = createComposeRule()

    @Test fun englishNativeShellRenders() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicNativeShellRenders() = render("ar", LayoutDirection.Rtl)

    private fun render(locale: String, direction: LayoutDirection) {
        val current = mutableStateOf("home")
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    key(current.value, dark.value) { Gallery(current.value) }
                }
            }
        }
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/consumer-fidelity/native").apply { mkdirs() }
        val cases = mapOf(
            "home" to "home", "device" to "device", "apps" to "permissions",
            "content" to "content", "sms" to "content-message-input",
            "url-result" to "content-link-result",
            "sms-result" to "content-message-result", "qr-permission" to "content-qr-permission",
            "settings" to "settings", "welcome" to "welcome", "setup" to "three-jobs",
            "device-populated" to "device-protection-expanded",
            "apps-list" to "permissions-camera-expanded"
        )
        for ((fixture, reference) in cases) {
            for (theme in listOf(false, true)) {
                compose.runOnIdle {
                    current.value = fixture
                    dark.value = theme
                }
                if (fixture == "device-populated" || fixture == "apps-list") {
                    val labelId = if (fixture == "device-populated") {
                        com.securex.feature.analyze.R.string.device_protection
                    } else {
                        com.securex.feature.permissioninspector.R.string.inspector_camera
                    }
                    val label = RuntimeEnvironment.getApplication().getString(labelId)
                    compose.onNodeWithText(label).performScrollTo().performClick()
                    compose.onNodeWithText(label).assert(
                        SemanticsMatcher.expectValue(
                            SemanticsProperties.StateDescription,
                            RuntimeEnvironment.getApplication().getString(
                                com.securex.core.ui.R.string.redesign_expanded
                            )
                        )
                    )
                }
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                File(
                    output,
                    "$locale-${if (theme) "dark" else "light"}-$reference.png"
                ).outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            }
        }
    }
}
