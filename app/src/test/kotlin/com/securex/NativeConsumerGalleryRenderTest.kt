package com.securex

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.LayerDrawable
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.DarkSecureXColors
import com.securex.core.designsystem.theme.LightSecureXColors
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.navigation.TopLevelDestination
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test fun englishFirstRun() = renderFirstRun("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicFirstRun() = renderFirstRun("ar", LayoutDirection.Rtl)

    @Test fun englishDeviceTabReviewRenders() = renderDeviceTabReview("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicDeviceTabReviewRenders() = renderDeviceTabReview("ar", LayoutDirection.Rtl)

    private fun renderDeviceTabReview(locale: String, direction: LayoutDirection) {
        val scenario = mutableStateOf("device-root")
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    key(scenario.value, dark.value) { Gallery(scenario.value) }
                }
            }
        }
        val resources = RuntimeEnvironment.getApplication().resources
        val output = outputDirectory("output/graduation-stage-4a/device")
        for (night in listOf(false, true)) {
            for (case in listOf(
                "device-root",
                "device-root-finding",
                "device-root-error",
                "device-guidance",
                "device-safety-guide"
            )) {
                compose.runOnIdle {
                    dark.value = night
                    scenario.value = case
                }
                val theme = if (night) "dark" else "light"
                val guide = resources.getString(com.securex.feature.analyze.R.string.device_guide)
                if (case.startsWith("device-root")) compose.onNodeWithText(guide).assertExists()
                saveCapture(File(output, "$locale-$theme-$case.png"))
                if (case == "device-safety-guide") {
                    val task = resources.getString(
                        com.securex.feature.awareness.R.string.gallery_camera_title
                    )
                    compose.onNodeWithText(task).performScrollTo().performClick()
                    val example = resources.getString(
                        com.securex.feature.awareness.R.string.gallery_permission_request
                    )
                    compose.onNodeWithText(example).performScrollTo().assertIsDisplayed()
                    saveCapture(File(output, "$locale-$theme-device-guide-example.png"))
                }
                if (case == "device-guidance") {
                    val task = resources.getString(
                        com.securex.feature.analyze.R.string.device_developer_title
                    )
                    compose.onNodeWithText(task).performScrollTo().performClick()
                    val end = resources.getString(
                        com.securex.feature.analyze.R.string.device_manual_scope
                    )
                    compose.onNodeWithText(end).performScrollTo()
                    saveCapture(File(output, "$locale-$theme-device-steps.png"))
                }
                if (case == "device-root-finding") {
                    compose.onNodeWithText(guide).performScrollTo().assertIsDisplayed()
                    saveCapture(File(output, "$locale-$theme-device-root-tools.png"))
                }
            }
        }
    }

    private fun renderFirstRun(locale: String, direction: LayoutDirection) {
        val resources = RuntimeEnvironment.getApplication().resources
        val brand = resources.getString(
            com.securex.core.designsystem.R.string.designsystem_brand_name
        )
        val next = resources.getString(com.securex.feature.onboarding.R.string.consumer_next)
        val finish = resources.getString(com.securex.feature.onboarding.R.string.setup_continue)
        val dark = mutableStateOf(false)
        val finished = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    key(dark.value) {
                        if (finished.value) {
                            Gallery("home")
                        } else {
                            com.securex.feature.onboarding.RenderOnboardingAudit("setup-flow") {
                                finished.value =
                                    true
                            }
                        }
                    }
                }
            }
        }
        val output = outputDirectory("output/final-polish/first-run")
        val steps = listOf("welcome" to next, "access" to finish)
        for (theme in listOf(false, true)) {
            compose.runOnIdle {
                finished.value = false
                dark.value = theme
            }
            val prefix = "$locale-${if (theme) "dark" else "light"}"
            for ((screen, action) in steps) {
                compose.onNodeWithContentDescription(brand).assertDoesNotExist()
                saveCapture(File(output, "$prefix-$screen.png"))
                compose.onNodeWithText(action).assertIsDisplayed().performClick()
            }
            compose.onNodeWithContentDescription(brand).assertIsDisplayed()
            saveCapture(File(output, "$prefix-home.png"))
        }
    }

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicHomeWithRootNavigation() {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = false) { Gallery("home") }
            }
        }
        val resources = RuntimeEnvironment.getApplication().resources
        val settings = resources.getString(R.string.nav_settings)
        compose.onAllNodesWithText(settings).assertCountEquals(1)
        compose.onNodeWithText(settings).assertIsDisplayed()
        compose.onNodeWithContentDescription("الإعدادات وإدارة البيانات").assertDoesNotExist()

        val quickTitle = resources.getString(com.securex.feature.home.R.string.home_gallery_quick)
        val link = resources.getString(com.securex.feature.home.R.string.home_tool_link)
        val titleBottom = compose.onNodeWithText(quickTitle).getUnclippedBoundsInRoot().bottom
        val toolsTop = compose.onNodeWithText(link).getUnclippedBoundsInRoot().top
        assertTrue("Space below the Quick checks title", toolsTop - titleBottom >= 12.dp)

        val capture = File(
            outputDirectory("output/home-gallery/reference-match"),
            "ar-light-home-app-shell.png"
        )
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        capture.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicSettingsWithRootNavigation() {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = dark.value) { Gallery("settings") }
            }
        }
        val output = outputDirectory("output/settings-gallery/native")
        val resources = RuntimeEnvironment.getApplication().resources
        val settingsTab = hasText(resources.getString(R.string.nav_settings)) and
            SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
        val title =
            hasText(
                resources.getString(com.securex.feature.settings.R.string.consumer_settings_title)
            ) and
                SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        val language = resources.getString(com.securex.feature.settings.R.string.settings_language)
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            compose.onNode(settingsTab).assertIsDisplayed().assertIsSelected()
            val titleBounds = compose.onNode(title).getUnclippedBoundsInRoot()
            val languageBounds = compose.onNodeWithText(language).getUnclippedBoundsInRoot()
            assertEquals(languageBounds.right, titleBounds.right)
            assertTrue(
                "Space below the Settings title",
                languageBounds.top - titleBounds.bottom >= 18.dp
            )
            val back = resources.getString(com.securex.core.designsystem.R.string.designsystem_back)
            compose.onNodeWithContentDescription(back).assertDoesNotExist()
            compose.onNodeWithText(
                resources.getString(com.securex.feature.settings.R.string.data_title)
            )
                .assertIsDisplayed()
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            try {
                File(
                    output,
                    "ar-${if (theme) "dark" else "light"}-settings-app-shell.png"
                ).outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally {
                bitmap.recycle()
            }
        }
    }

    @Test fun navigationIconsAreCenteredInTheSharedIndicator() {
        val selected = mutableStateOf(TopLevelDestination.HOME)
        val dark = mutableStateOf(false)
        val direction = mutableStateOf(LayoutDirection.Ltr)
        val destinations = TopLevelDestination.visible
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction.value) {
                SecureXTheme(darkTheme = dark.value) {
                    SecureXBottomBar {
                        for (destination in destinations) {
                            SecureXBottomBarItem(
                                selected = destination == selected.value,
                                label = androidx.compose.ui.res.stringResource(destination.label),
                                icon = destination.icon,
                                onClick = { selected.value = destination }
                            )
                        }
                    }
                }
            }
        }

        val indicator = compose.onNode(
            hasTestTag("navigation-indicator") and
                hasAnyAncestor(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)),
            useUnmergedTree = true
        )
        for (layout in LayoutDirection.entries) {
            for (theme in listOf(false, true)) {
                val palette = if (theme) DarkSecureXColors else LightSecureXColors
                for (destination in destinations) {
                    compose.runOnIdle {
                        selected.value = destination
                        dark.value = theme
                        direction.value = layout
                    }
                    val bitmap = indicator.captureToImage().asAndroidBitmap()
                    try {
                        assertCenteredIcon(
                            bitmap,
                            palette.onGold.toArgb(),
                            palette.gold.toArgb(),
                            destination.name
                        )
                    } finally {
                        bitmap.recycle()
                    }
                }
            }
        }
    }

    private fun assertCenteredIcon(
        bitmap: Bitmap,
        iconColor: Int,
        indicatorColor: Int,
        destination: String
    ) {
        assertEquals(64, bitmap.width)
        assertEquals(32, bitmap.height)
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val goldRed = Color.red(indicatorColor)
        val inkThreshold = goldRed - (goldRed - Color.red(iconColor)) / 4
        val radius = bitmap.height / 2
        // Include antialiased strokes and the small Wi-Fi dot while excluding the rounded ends.
        val ink = pixels.indices.filter { index ->
            val x = index % bitmap.width
            x in radius until (bitmap.width - radius) && Color.red(pixels[index]) < inkThreshold
        }
        assertTrue("Visible icon for $destination", ink.isNotEmpty())
        val left = ink.minOf { it % bitmap.width }
        val right = ink.maxOf { it % bitmap.width }
        val top = ink.minOf { it / bitmap.width }
        val bottom = ink.maxOf { it / bitmap.width }
        assertEquals(
            "Horizontal center for $destination",
            bitmap.width / 2f,
            (left + right + 1) / 2f,
            1f
        )
        assertEquals(
            "Vertical center for $destination",
            bitmap.height / 2f,
            (top + bottom + 1) / 2f,
            1f
        )
    }

    private fun render(locale: String, direction: LayoutDirection) {
        val context = RuntimeEnvironment.getApplication()
        val packages = shadowOf(context.packageManager)
        listOf(
            Triple("org.example.synthetic", SecureXIcons.Message, Color.rgb(28, 119, 79)),
            Triple("org.example.messages", SecureXIcons.Message, Color.rgb(39, 94, 168)),
            Triple("org.example.calendar", SecureXIcons.Calendar, Color.rgb(122, 68, 39)),
            Triple("org.example.camera", SecureXIcons.Camera, Color.rgb(82, 70, 130))
        ).forEach { (name, icon, color) ->
            val tile = GradientDrawable().apply {
                setColor(color)
                cornerRadius = 11f
            }
            val symbol = requireNotNull(context.getDrawable(icon)).mutate().apply {
                setTint(Color.WHITE)
            }
            packages.setApplicationIcon(
                name,
                LayerDrawable(arrayOf(tile, InsetDrawable(symbol, 20)))
            )
        }
        val current = mutableStateOf("home")
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    key(current.value, dark.value) { Gallery(current.value) }
                }
            }
        }
        val output = outputDirectory("output/consumer-fidelity/native")
        val cases = mapOf(
            "home" to "home", "device" to "device", "network-overview" to "network-overview",
            "apps" to "permissions",
            "content" to "content", "sms" to "content-message-input",
            "url-result" to "content-link-result",
            "sms-result" to "content-message-result", "qr-permission" to "content-qr-permission",
            "settings" to "settings", "welcome" to "welcome", "setup" to "onboarding-access",
            "appearance" to "settings-appearance", "url" to "focused-link",
            "assessment-finding" to "assessment-finding",
            "apps-list" to "permissions-app-list",
            "actions-usb-finding" to "device-open-findings",
            "issue-usb" to "device-finding-detail",
            "timeline-sample" to "device-timeline",
            "apps-detail" to "device-permissions-detail",
            "apps-camera" to "device-permissions-camera",
            "apps-special" to "device-special-access",
            "device-guidance" to "device-guidance",
            "device-safety-guide" to "device-safety-guide"
        )
        for ((fixture, reference) in cases) {
            for (theme in listOf(false, true)) {
                compose.runOnIdle {
                    current.value = fixture
                    dark.value = theme
                }
                val resources = context.resources
                val wordmark = compose.onNodeWithContentDescription(
                    resources.getString(
                        com.securex.core.designsystem.R.string.designsystem_brand_name
                    )
                )
                if (fixture in setOf("home", "device", "network-overview", "content", "settings")) {
                    wordmark.assertIsDisplayed()
                    assertTrue(wordmark.getUnclippedBoundsInRoot().right < 195.dp)
                    val title = when (fixture) {
                        "home" -> com.securex.feature.home.R.string.home_tab

                        "device" -> com.securex.feature.analyze.R.string.device_title

                        "network-overview" -> {
                            com.securex.feature.wifianalyzer.R.string.network_scan_title
                        }

                        "content" -> com.securex.feature.urlscanner.R.string.content_title

                        else -> com.securex.feature.settings.R.string.consumer_settings_title
                    }
                    val layouts = mutableListOf<TextLayoutResult>()
                    compose.onNode(
                        hasText(resources.getString(title)) and
                            SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
                    ).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                    val layout = layouts.single()
                    assertEquals(layout.size.width.toFloat(), layout.getLineRight(0), 1f)
                } else if (fixture in setOf(
                        "assessment-finding",
                        "actions-usb-finding",
                        "issue-usb",
                        "timeline-sample"
                    )
                ) {
                    // Standard-width result pages carry the same physical-left wordmark.
                    wordmark.assertIsDisplayed()
                    assertTrue(wordmark.getUnclippedBoundsInRoot().right < 195.dp)
                } else {
                    wordmark.assertDoesNotExist()
                }
                if (fixture == "timeline-sample") {
                    // Both changes in the first assessment share one timestamp.
                    val time = SemanticsMatcher("observation time") { node ->
                        node.config.getOrNull(SemanticsProperties.Text)?.any {
                            Regex("""\d{1,2}:\d{2}""").containsMatchIn(it.text)
                        } == true
                    }
                    compose.onAllNodes(time, useUnmergedTree = true).assertCountEquals(2)
                    val optional = resources.getString(
                        com.securex.feature.securityscore.R.string.result_optional_event
                    )
                    compose.onNodeWithText(optional).performScrollTo().assertIsDisplayed()
                }
                saveCapture(
                    File(output, "$locale-${if (theme) "dark" else "light"}-$reference.png")
                )
            }
        }
    }

    private fun saveCapture(path: File) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        try {
            path.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        } finally {
            bitmap.recycle()
        }
    }

    private fun outputDirectory(path: String): File {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.take(6).first { File(it, "settings.gradle.kts").isFile }
        return File(root, path).apply { mkdirs() }
    }
}
