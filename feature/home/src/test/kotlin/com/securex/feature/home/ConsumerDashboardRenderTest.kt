package com.securex.feature.home

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.DarkSecureXColors
import com.securex.core.designsystem.theme.LightSecureXColors
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustration
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState
import java.io.File
import kotlinx.coroutines.runBlocking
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

    @Test fun englishThemeGeometryAndHostRenders() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w412dp-h892dp-mdpi")
    fun arabicThemeGeometryAndHostRenders() = render("ar", LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "ar-w360dp-h800dp-mdpi")
    fun standardPhone() = render("ar-360", LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun narrowLargeTextKeepsActionsReachable() = stress("en-narrow", LayoutDirection.Ltr, 1.6f)

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun doubleSizeArabic() = stress("ar-large", LayoutDirection.Rtl, 2f)

    @Test
    @Config(qualifiers = "ar-w800dp-h360dp-land-mdpi")
    fun landscapeKeepsReviewAndQuickChecksReachable() =
        stress("ar-landscape", LayoutDirection.Rtl, 1f)

    private fun stress(name: String, direction: LayoutDirection, scale: Float) {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, scale),
                LocalLayoutDirection provides direction
            ) {
                SecureXTheme(dark.value) { HomeScreen(state = homeTestAssessment(openWifi)) }
            }
        }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            resetPageScroll()
            writeCapture("$name-$theme")
            for (id in listOf(
                R.string.home_review_wifi,
                UiR.string.health_breakdown,
                R.string.home_tool_qr,
                R.string.home_tool_apk,
                R.string.home_changes,
                R.string.home_gallery_check_again,
                R.string.home_guide_title,
                R.string.home_domain_network
            )) {
                compose.onNodeWithText(label(id)).performScrollTo().assertIsDisplayed()
            }
        }
    }

    private fun label(id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun render(locale: String, direction: LayoutDirection) {
        val dark = mutableStateOf(false)
        val state = mutableStateOf(HealthUiState(loading = false))
        val complete = fixture()
        val lock = fixture(lock = false, wifi = WifiSecurityType.PERSONAL)
        val scenarios = listOf(
            Triple("first", HealthUiState(loading = false), R.string.home_gallery_start),
            Triple("urgent", lock, R.string.home_review_lock),
            Triple("network", fixture(wifi = WifiSecurityType.OPEN), R.string.home_review_wifi),
            Triple("wep", fixture(wifi = WifiSecurityType.WEP), R.string.home_review_wifi),
            Triple("complete", complete, R.string.home_gallery_check_again),
            Triple("partial", homeTestAssessment(usbDisabled), R.string.home_gallery_check_again),
            Triple("unassessed", homeTestAssessment(), R.string.home_gallery_check_again),
            Triple("failed", lock.copy(writeFailed = true), UiR.string.health_retry),
            Triple(
                "read",
                HealthUiState(loading = false, readFailed = true),
                UiR.string.health_retry
            ),
            Triple(
                "previous",
                homeTestAssessment(
                    checkedAt = 1_797_410_400_000L,
                    retained = lock.snapshot!!.issues
                ),
                R.string.home_gallery_check_again
            ),
            Triple("two", fixture(false, WifiSecurityType.OPEN), R.string.home_review_lock),
            Triple(
                "running",
                complete.copy(
                    busy = true,
                    progress = HealthRefreshProgress(
                        emptySet(),
                        requireNotNull(complete.snapshot).checks.take(5),
                        requireNotNull(complete.snapshot).checks.size
                    )
                ),
                R.string.home_check_in_progress
            )
        )
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(dark.value) {
                    Column {
                        Box(Modifier.weight(1f)) { HomeScreen(state.value) }
                        SecureXBottomBar {
                            val tabs = listOf(
                                SecureXIcons.Home to R.string.home_tab,
                                SecureXIcons.DevicePhone to R.string.home_domain_device,
                                SecureXIcons.Wifi to R.string.home_domain_network,
                                SecureXIcons.Layers to R.string.consumer_content,
                                SecureXIcons.SettingsGear to null
                            )
                            tabs.forEachIndexed { index, (icon, name) ->
                                val settings = if (direction ==
                                    LayoutDirection.Rtl
                                ) {
                                    "الإعدادات"
                                } else {
                                    "Settings"
                                }
                                SecureXBottomBarItem(
                                    index == 0,
                                    {},
                                    icon,
                                    name?.let { stringResource(it) } ?: settings
                                )
                            }
                        }
                    }
                }
            }
        }
        for ((name, sample, actionId) in scenarios) {
            val lead = sample.homeAssessment().content(sample)
            when (name) {
                "urgent", "two" -> assertEquals(Art.drawable.sx_art_shield, lead.art)

                "network", "wep" -> {
                    assertEquals(Art.drawable.sx_art_router, lead.art)
                    val expected = if (name == "wep") R.string.home_wep else R.string.home_open_wifi
                    assertEquals(expected, lead.headline)
                }

                "read", "failed" -> assertEquals(Art.drawable.sx_art_error, lead.art)

                "first", "running" -> assertEquals(Art.drawable.sx_art_neutral, lead.art)

                "previous", "unassessed" -> assertEquals(Art.drawable.sx_art_unknown, lead.art)
            }
            compose.runOnIdle {
                state.value = sample
                dark.value = false
            }
            resetPageScroll()
            val action = compose.onNodeWithText(label(actionId))
            val bounds = action.getUnclippedBoundsInRoot()
            for (theme in listOf(false, true)) {
                compose.runOnIdle { dark.value = theme }
                resetPageScroll()
                val palette = if (theme) DarkSecureXColors else LightSecureXColors
                writeCapture("$locale-${if (theme) "dark" else "light"}-$name")
                action.assertIsDisplayed()
                assertEquals(bounds, action.getUnclippedBoundsInRoot())
                if (!sample.busy) {
                    assertTrue("48dp target for $name", bounds.bottom - bounds.top >= 48.dp)
                    action.assertHasClickAction()
                }
                if (name == "urgent") {
                    val gap = RuntimeEnvironment.getApplication().getString(
                        R.string.home_unknown,
                        label(UiR.string.health_wifi)
                    )
                    compose.onNodeWithText(gap).assertIsDisplayed()
                    assertRenderedContrast(gap, palette.amberText, palette.amberSoft)
                    assertRenderedContrast(
                        label(UiR.string.health_breakdown),
                        palette.illustration.title,
                        palette.illustration.secondary
                    )
                    val guide = label(R.string.home_guide_title)
                    compose.onNodeWithText(guide).performScrollTo()
                    assertRenderedContrast(guide, palette.ink, palette.canvas)
                    val qr = label(R.string.home_tool_qr)
                    compose.onNodeWithText(qr).performScrollTo()
                    assertRenderedContrast(qr, palette.ink, palette.canvas)
                }
            }
        }
    }

    private fun fixture(
        lock: Boolean = true,
        wifi: WifiSecurityType = WifiSecurityType.WPA3
    ): HealthUiState {
        val sample = runBlocking { GraduationHealthFixture().scan(lock = lock, wifi = wifi) }
        val date = 1_797_324_000_000L
        val saved = sample.copy(
            checkedAtMillis = date,
            issues = sample.issues.map { it.copy(observedAtMillis = date) }
        )
        return HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
    }

    private fun resetPageScroll() {
        compose.onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) {
            it(0f, -10_000f)
        }
        compose.waitForIdle()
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
        val output = File(root, "output/graduation-stage-4a/native").apply { mkdirs() }
        val screenshot = compose.onRoot().captureToImage().asAndroidBitmap()
        try {
            File(output, "$name.png").outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
