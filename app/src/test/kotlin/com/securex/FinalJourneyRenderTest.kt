package com.securex

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.testing.FakeUrlHistoryRepository
import com.securex.core.testing.FakeUrlThreatDetector
import com.securex.feature.analyze.R as ApkR
import com.securex.feature.settings.R as SettingsR
import com.securex.feature.settings.RenderSettingsAudit
import com.securex.feature.smsscanner.R as SmsR
import com.securex.feature.smsscanner.RenderSmsscannerAudit
import com.securex.feature.smsscanner.SmsScannerDestination
import com.securex.feature.urlscanner.R as LinkR
import com.securex.feature.urlscanner.SharedUrlInput
import com.securex.feature.urlscanner.UrlScannerRoute
import com.securex.feature.urlscanner.UrlScannerViewModel
import com.securex.feature.urlscanner.navigation.UrlScannerDestination
import com.securex.feature.urlscanner.navigation.navigateToUrlScanner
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
class FinalJourneyRenderTest {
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

    @Test fun english() = render("en")

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabic() = render("ar")

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun arabicDoubleText() = render("ar-double", 2f)

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun englishLargeText() = render("en-large", 1.6f)

    @Test
    @Config(qualifiers = "ar-w800dp-h360dp-land-mdpi")
    fun landscape() = render("ar-landscape")

    @Test fun englishMessageHandoff() = messageHandoff("en")

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicMessageHandoff() = messageHandoff("ar")

    private fun messageHandoff(locale: String) {
        val expected = "https://account.example/verify/request?id=1&next=%2Fprofile#details"
        val history = FakeUrlHistoryRepository()
        val detector = FakeUrlThreatDetector()
        val model = UrlScannerViewModel(AnalyzeUrlUseCase(detector, RiskVerdictPolicy()), history)
        val pending = mutableStateOf<SharedUrlInput?>(null)
        val night = mutableStateOf(true)
        compose.setContent {
            SecureXTheme(darkTheme = night.value) {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = SmsScannerDestination) {
                    composable<SmsScannerDestination> {
                        RenderSmsscannerAudit("sms-link-long") { link ->
                            pending.value = SharedUrlInput(-1L, link)
                            nav.navigateToUrlScanner()
                        }
                    }
                    composable<UrlScannerDestination> {
                        UrlScannerRoute(
                            onBack = { nav.popBackStack() },
                            sharedInput = pending.value,
                            onShareConsumed = { pending.value = null },
                            viewModel = model
                        )
                    }
                }
            }
        }
        val output = outputDirectory("output/graduation-stage-4a/final/native")
        val resources = RuntimeEnvironment.getApplication().resources
        val review = resources.getString(SmsR.string.message_link_review)
        compose.onNodeWithText(review).performScrollTo().assertIsDisplayed()
        assertTrue(model.input.value.isEmpty())
        compose.onNodeWithText(review).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(expected).assertIsDisplayed()
        compose.onNodeWithText("account.example").assertIsDisplayed()
        assertEquals(expected, model.input.value)
        assertEquals(null, pending.value)
        for (theme in listOf("dark", "light")) {
            compose.runOnIdle { night.value = theme == "dark" }
            saveCapture(File(output, "$locale-$theme-sms-draft.png"))
        }
        assertTrue(detector.inputs.isEmpty())
        assertTrue(history.recorded.isEmpty())
    }

    private val critical = listOf(
        "welcome", "setup", "content", "url-shared", "qr-decoded-long", "sms-link-long",
        "apk-result", "settings", "health-confirm", "data-confirm"
    )
    private val examples = critical + listOf(
        "setup-error", "network-overview", "url", "url-filled", "url-loading",
        "url-phishing-result", "url-no-risk-result", "url-result", "url-offline", "url-error",
        "qr-permission", "qr-denied", "qr-error", "qr-decoded", "qr-unsupported",
        "sms", "sms-error", "sms-result", "sms-link", "apk", "apk-publisher",
        "apk-reading", "apk-working", "apk-declarations", "apk-match",
        "apk-picker-error", "apk-too-large", "apk-unavailable",
        "apk-unreadable", "settings-error", "settings-save-error", "language", "appearance",
        "capabilities", "history", "history-list", "history-empty", "history-error",
        "history-paused", "data", "data-on", "data-error", "privacy", "about"
    )

    private fun render(locale: String, scale: Float = 1f) {
        val current = mutableStateOf("welcome")
        val dark = mutableStateOf(false)
        val direction = if (locale.startsWith("ar")) LayoutDirection.Rtl else LayoutDirection.Ltr
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(LocalDensity.current.density, scale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    key(current.value, dark.value) {
                        val page = current.value
                        if (page in setOf("welcome", "content", "settings", "network-overview") ||
                            listOf("setup", "url", "qr", "sms", "apk").any { page.startsWith(it) }
                        ) {
                            Gallery(page)
                        } else {
                            RenderSettingsAudit(page)
                        }
                    }
                }
            }
        }
        val out = outputDirectory("output/graduation-stage-4a/final/native")
        for (theme in listOf(false, true)) {
            for (page in if ('-' in locale) critical else examples) {
                compose.runOnIdle {
                    current.value = page
                    dark.value = theme
                }
                val prefix = "$locale-${if (theme) "dark" else "light"}-$page"
                saveCapture(File(out, "$prefix.png"))
                checkControls(page) { suffix -> saveCapture(File(out, "$prefix-$suffix.png")) }
            }
        }
    }

    private fun checkControls(page: String, capture: (String) -> Unit) {
        fun reveal(id: Int) = compose.onNodeWithText(
            RuntimeEnvironment.getApplication().getString(id)
        ).performScrollTo().assertIsDisplayed()

        when (page) {
            "apk-result" -> {
                val fingerprints = reveal(ApkR.string.apk_review_fingerprints)
                fingerprints.performClick()
                reveal(ApkR.string.apk_review_exact_only)
                capture("fingerprints")
                fingerprints.performScrollTo().performClick()
                compose.onNodeWithText(
                    RuntimeEnvironment.getApplication().getString(ApkR.string.apk_review_exact_only)
                ).assertDoesNotExist()
                reveal(ApkR.string.content_apk_declarations_title).performClick()
                compose.onNodeWithText("com.example.fixture", substring = true)
                    .performScrollTo().assertIsDisplayed()
                capture("access")
            }

            "qr-decoded-long" -> {
                reveal(LinkR.string.urlscanner_combined_disclosure)
                capture("disclosure")
                reveal(LinkR.string.urlscanner_analyze)
                capture("action")
            }

            "data-confirm", "health-confirm" -> {
                val health = page == "health-confirm"
                reveal(
                    if (health) {
                        SettingsR.string.gallery_health_keep_links
                    } else {
                        SettingsR.string.history_clear_body
                    }
                )
                reveal(SettingsR.string.history_cancel)
                reveal(
                    if (health) {
                        SettingsR.string.gallery_health_clear
                    } else {
                        SettingsR.string.gallery_clear_history
                    }
                )
                capture("actions")
            }

            "history-list" -> {
                compose.onNodeWithText("account.example", substring = true)
                    .performScrollTo().performClick()
                compose.onNodeWithText("ui-fixture", substring = true).assertIsDisplayed()
                capture("expanded")
            }

            "settings" -> {
                reveal(SettingsR.string.gallery_help_title).performClick()
                reveal(SettingsR.string.about_title)
                capture("help")
            }

            "privacy" -> {
                reveal(SettingsR.string.gallery_privacy_full).performClick()
                reveal(SettingsR.string.privacy_date)
                capture("policy")
            }

            "content" -> {
                reveal(com.securex.feature.analyze.R.string.analyze_qr_title)
                reveal(com.securex.feature.analyze.R.string.apk_check_title)
                capture("tools")
            }

            "setup" -> {
                val finish = compose.onNodeWithText(
                    RuntimeEnvironment.getApplication().getString(
                        com.securex.feature.onboarding.R.string.setup_continue
                    )
                )
                if (!finish.isDisplayed()) finish.performScrollTo()
                finish.assertIsDisplayed()
                capture("continue")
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
