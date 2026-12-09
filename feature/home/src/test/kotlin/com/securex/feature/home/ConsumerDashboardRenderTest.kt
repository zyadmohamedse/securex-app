package com.securex.feature.home

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.DarkSecureXColors
import com.securex.core.designsystem.theme.LightSecureXColors
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.CheckOutcome
import com.securex.core.ui.health.HealthUiState
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
class ConsumerDashboardRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishThemeGeometryAndHostRenders() = render(
        locale = "en",
        direction = LayoutDirection.Ltr,
        checkLabel = "Start phone check",
        reviewLabel = "Review",
        reviewHeadline = "Some findings need review."
    )

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicThemeGeometryAndHostRenders() = render(
        locale = "ar",
        direction = LayoutDirection.Rtl,
        checkLabel = "بدء فحص الهاتف",
        reviewLabel = "مراجعة",
        reviewHeadline = "توجد نتائج تحتاج إلى مراجعة."
    )

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun narrowLargeTextKeepsActionsReachable() {
        compose.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, 1.6f)
            ) {
                SecureXTheme(darkTheme = true) { HomeScreen(state = homeTestAssessment(openWifi)) }
            }
        }
        compose.onNodeWithText("Some findings need review.").assertIsDisplayed()
        writeCapture("en-dark-network-narrow")
        for (label in listOf(
            "Review",
            "Check again",
            "Network",
            "QR code",
            "Security guide",
            "App access",
            "Assessment details"
        )) {
            compose.onNodeWithText(label).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ar-w844dp-h390dp-land-mdpi")
    fun landscapeKeepsReviewAndQuickChecksReachable() {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = false) { HomeScreen(state = homeTestAssessment(openWifi)) }
            }
        }
        writeCapture("ar-light-network-landscape")
        for (label in listOf("مراجعة", "إعادة الفحص", "رمز QR", "دليل الأمان")) {
            compose.onNodeWithText(label).performScrollTo().assertIsDisplayed()
        }
    }

    private fun render(
        locale: String,
        direction: LayoutDirection,
        checkLabel: String,
        reviewLabel: String,
        reviewHeadline: String
    ) {
        val dark = mutableStateOf(false)
        val state = mutableStateOf(HealthUiState(loading = false))
        val guideLabel = RuntimeEnvironment.getApplication().getString(R.string.home_guide_title)
        val qrLabel = RuntimeEnvironment.getApplication().getString(R.string.home_tool_qr)
        val deviceLabel = RuntimeEnvironment.getApplication().getString(R.string.home_domain_device)
        val networkLabel = RuntimeEnvironment.getApplication().getString(
            R.string.home_domain_network
        )
        val usbLabel = RuntimeEnvironment.getApplication().getString(
            com.securex.core.ui.R.string.health_adb
        )
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    HomeScreen(state = state.value)
                }
            }
        }
        val scenarios = listOf(
            Triple("first", HealthUiState(loading = false), checkLabel),
            Triple("usb", homeTestAssessment(usbWarning), reviewLabel),
            Triple(
                "urgent",
                homeTestAssessment(usbWarning.copy(outcome = CheckOutcome.FAIL)),
                reviewLabel
            ),
            Triple("network", homeTestAssessment(usbDisabled, openWifi), reviewLabel),
            Triple(
                "partial",
                homeTestAssessment(usbDisabled),
                if (locale == "ar") "إعادة الفحص" else "Check again"
            )
        )
        for ((name, snapshot, label) in scenarios) {
            compose.runOnIdle {
                state.value = snapshot
                dark.value = false
            }
            val bounds = compose.onNodeWithText(label).getUnclippedBoundsInRoot()
            for (theme in listOf(false, true)) {
                compose.runOnIdle { dark.value = theme }
                val palette = if (theme) DarkSecureXColors else LightSecureXColors
                writeCapture("$locale-${if (theme) "dark" else "light"}-$name")
                assertEquals(bounds, compose.onNodeWithText(label).getUnclippedBoundsInRoot())
                assertTrue(
                    "Action retains a 48 dp touch target",
                    bounds.bottom - bounds.top >= 48.dp
                )
                if (name == "usb") {
                    val identity = compose.onNodeWithText(deviceLabel, useUnmergedTree = true)
                        .getUnclippedBoundsInRoot()
                    val networkIdentity = compose.onNodeWithText(
                        networkLabel,
                        useUnmergedTree = true
                    )
                        .getUnclippedBoundsInRoot()
                    assertEquals(
                        "Both section labels stay on one line",
                        identity.bottom - identity.top,
                        networkIdentity.bottom - networkIdentity.top
                    )
                    val result = compose.onNodeWithText(
                        usbLabel,
                        substring = true,
                        useUnmergedTree = true
                    )
                        .getUnclippedBoundsInRoot()
                    val action = compose.onNodeWithText(label, useUnmergedTree = true)
                        .getUnclippedBoundsInRoot()
                    assertTrue(
                        "The reading stays below its title",
                        identity.bottom <= result.top
                    )
                    assertTrue(
                        "The review label stays outside the reading column",
                        if (direction == LayoutDirection.Rtl) {
                            action.right <= result.left
                        } else {
                            result.right <= action.left
                        }
                    )
                    assertRenderedContrast(reviewHeadline, palette.amberText, palette.amberSoft)
                    assertRenderedContrast(label, palette.amberText, palette.homeReading)
                    compose.onNodeWithText(guideLabel).performScrollTo()
                    assertRenderedContrast(guideLabel, palette.ink, palette.homeUtility)
                    compose.onNodeWithText(qrLabel).performScrollTo()
                    assertRenderedContrast(qrLabel, palette.ink, palette.paper)
                    compose.onNodeWithText(reviewHeadline).performScrollTo()
                }
                if (name == "urgent") {
                    val urgentLabel = RuntimeEnvironment.getApplication()
                        .getString(R.string.home_summary_urgent)
                    assertRenderedContrast(urgentLabel, palette.coralText, palette.coralSoft)
                }
                if (name == "partial") {
                    val clearLabel = RuntimeEnvironment.getApplication()
                        .getString(R.string.home_summary_completed_clear)
                    assertRenderedContrast(clearLabel, palette.greenText, palette.mint)
                }
            }
        }
    }

    private fun assertRenderedContrast(label: String, ink: Color, background: Color) {
        val bitmap = compose.onNodeWithText(
            label,
            useUnmergedTree = true
        ).captureToImage().asAndroidBitmap()
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        assertTrue("Visible foreground of $label", ink.toArgb() in pixels)
        assertTrue("Visible background of $label", background.toArgb() in pixels)
        val lighter = maxOf(ink.luminance(), background.luminance())
        val darker = minOf(ink.luminance(), background.luminance())
        assertTrue("Contrast of $label", (lighter + 0.05f) / (darker + 0.05f) >= 4.5f)
    }

    private fun writeCapture(name: String) {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/home-gallery/reference-match").apply { mkdirs() }
        val screenshot = compose.onRoot().captureToImage().asAndroidBitmap()
        File(output, "$name.png").outputStream().use {
            screenshot.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
