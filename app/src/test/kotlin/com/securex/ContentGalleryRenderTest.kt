package com.securex

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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

/** Renders production Compose layouts against the gallery's synthetic states. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "ar-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ContentGalleryRenderTest {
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

    @Test fun arabicPortrait() = render("ar", LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun englishPortrait() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w320dp-h700dp-mdpi")
    fun arabicNarrowLargeText() =
        render("ar-narrow", LayoutDirection.Rtl, fontScale = 1.6f, cases = stressedCases)

    @Test
    @Config(qualifiers = "en-w700dp-h390dp-land-mdpi")
    fun englishLandscapeLargeText() =
        render("en-land", LayoutDirection.Ltr, fontScale = 1.6f, cases = stressedCases)

    private fun render(
        locale: String,
        direction: LayoutDirection,
        fontScale: Float = 1f,
        cases: List<String> = allCases
    ) {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/content-phase-4/native").apply { mkdirs() }
        val sample = File(root, "new designs/app-journeys-2026-11-22/assets/qr-scene.png")
        val preview = if (sample.isFile) {
            BitmapFactory.decodeFile(
                sample.path
            )?.asImageBitmap()
        } else {
            null
        }
        val name = mutableStateOf(cases.first())
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(1f, fontScale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    // Match the source phone's inset envelope. No Android status UI is synthesized.
                    Box(
                        Modifier.fillMaxSize().background(
                            SecureXTheme.colors.canvas
                        ).padding(top = 31.dp, bottom = 20.dp)
                    ) {
                        key(name.value, dark.value) {
                            Gallery(name.value) {
                                if (preview != null) {
                                    Image(
                                        preview,
                                        null,
                                        Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        val resources = RuntimeEnvironment.getApplication().resources
        for (scenario in cases) {
            for (night in listOf(false, true)) {
                compose.runOnIdle {
                    name.value = scenario
                    dark.value = night
                }
                val filename = "$locale-${if (night) "dark" else "light"}-$scenario.png"
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                try {
                    File(output, filename).outputStream().use {
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                } finally {
                    bitmap.recycle()
                }
                if (scenario == "qr-decoded") {
                    val disclosure = compose.onNodeWithText(
                        resources.getString(
                            com.securex.feature.urlscanner.R.string.urlscanner_combined_disclosure
                        )
                    )
                    disclosure.performScrollTo().assertIsDisplayed()
                    val submit = compose.onNodeWithText(
                        resources.getString(
                            com.securex.feature.urlscanner.R.string.urlscanner_analyze
                        )
                    )
                    if (!submit.isDisplayed()) submit.performScrollTo()
                    submit.assertIsDisplayed()
                }
                if (scenario == "apk-unreadable") {
                    compose.onNodeWithText(
                        resources.getString(com.securex.feature.analyze.R.string.apk_choose_another)
                    )
                        .assertIsDisplayed()
                }
            }
        }
    }

    private companion object {
        val allCases = listOf(
            "content",
            "url-filled",
            "url-loading",
            "url-phishing-result",
            "qr-permission",
            "qr-camera",
            "qr-decoded",
            "sms-filled",
            "sms-result",
            "sms-link",
            "apk-input",
            "apk-working",
            "apk-result",
            "url-offline",
            "apk-unreadable",
            "apk-match",
            "url-no-risk-result",
            "qr-unsupported",
            "sms-loading"
        )
        val stressedCases = listOf("content", "qr-decoded", "sms-result", "apk-unreadable")
    }
}
