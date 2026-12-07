package com.securex.feature.onboarding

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
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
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
class ConsumerWelcomeRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishThemeGeometryAndHostRenders() = render(
        "en",
        LayoutDirection.Ltr
    )

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicThemeGeometryAndHostRenders() = render("ar", LayoutDirection.Rtl)

    private fun render(locale: String, direction: LayoutDirection) {
        val dark = mutableStateOf(false)
        val exploring = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    if (exploring.value) {
                        SetupScreen(onContinue = {}, onBack = { exploring.value = false })
                    } else {
                        WelcomeScreen(onContinue = {}, onExploreSetup = { exploring.value = true })
                    }
                }
            }
        }
        val resources = RuntimeEnvironment.getApplication().resources
        val welcomeTitle = compose.onNodeWithText(
            resources.getString(R.string.onboarding_fidelity_welcome_title)
        )
        val setupTitle = compose.onNodeWithText(resources.getString(R.string.intro_access_title))
        val explore = compose.onNodeWithText(resources.getString(R.string.intro_explore_setup))
        val welcomeBounds = welcomeTitle.getUnclippedBoundsInRoot()
        explore.performClick()
        val setupBounds = setupTitle.getUnclippedBoundsInRoot()
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/consumer-native-renders").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            compose.runOnIdle {
                dark.value = theme
                exploring.value = false
            }
            val prefix = "$locale-${if (theme) "dark" else "light"}"
            assertEquals(welcomeBounds, welcomeTitle.getUnclippedBoundsInRoot())
            save(File(output, "$prefix-welcome.png"))
            explore.performClick()
            assertEquals(setupBounds, setupTitle.getUnclippedBoundsInRoot())
            save(File(output, "$prefix-access.png"))
        }
    }

    private fun save(file: File) {
        val screenshot = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
