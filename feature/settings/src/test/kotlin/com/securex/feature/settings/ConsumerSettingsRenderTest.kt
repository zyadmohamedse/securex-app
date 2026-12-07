package com.securex.feature.settings

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Host-rendered Compose review artifact, not a device acceptance result. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ConsumerSettingsRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishHostRenders() =
        render("en", LayoutDirection.Ltr, listOf("settings", "data", "privacy"))

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicHostRenders() = render(
        "ar",
        LayoutDirection.Rtl,
        listOf(
            "settings", "language", "appearance", "data", "history-list", "health-confirm",
            "capabilities", "about", "privacy", "data-confirm", "settings-save-error"
        )
    )

    @Test
    @Config(qualifiers = "ar-w320dp-h680dp-mdpi")
    fun arabicNarrowLargeTextRenders() = render(
        "ar-narrow-large",
        LayoutDirection.Rtl,
        listOf("settings", "data", "health-confirm"),
        fontScale = 2f
    )

    @Test
    @Config(qualifiers = "en-w700dp-h360dp-land-mdpi")
    fun englishLandscapeRenders() = render(
        "en-landscape",
        LayoutDirection.Ltr,
        listOf("settings", "data-confirm")
    )

    private fun render(
        prefix: String,
        direction: LayoutDirection,
        cases: List<String>,
        fontScale: Float = 1f
    ) {
        val dark = mutableStateOf(false)
        val screen = mutableStateOf(cases.first())
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(LocalDensity.current.density, fontScale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    key(screen.value) { RenderSettingsAudit(screen.value) }
                }
            }
        }
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/settings-gallery/native").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            for (fixture in cases) {
                compose.runOnIdle {
                    dark.value = theme
                    screen.value = fixture
                }
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                val file = File(output, "$prefix-${if (theme) "dark" else "light"}-$fixture.png")
                try {
                    file.outputStream().use {
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }
}
