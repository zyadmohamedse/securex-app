package com.securex.feature.home

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.health.HealthUiState
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Host-rendered Compose evidence. These are not emulator or physical-device screenshots. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ConsumerDashboardRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishThemeGeometryAndHostRenders() = render(
        "en",
        "Start checking",
        LayoutDirection.Ltr
    )

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicThemeGeometryAndHostRenders() = render("ar", "ابدأ الفحص", LayoutDirection.Rtl)

    private fun render(locale: String, scanLabel: String, direction: LayoutDirection) {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    HomeScreen({}, {}, {}, {}, {}, state = HealthUiState(loading = false))
                }
            }
        }
        val bounds = compose.onNodeWithText(scanLabel).getUnclippedBoundsInRoot()
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/consumer-native-renders").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            assertEquals(bounds, compose.onNodeWithText(scanLabel).getUnclippedBoundsInRoot())
            val screenshot = compose.onRoot().captureToImage().asAndroidBitmap()
            File(output, "$locale-${if (theme) "dark" else "light"}-home.png").outputStream().use {
                screenshot.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
