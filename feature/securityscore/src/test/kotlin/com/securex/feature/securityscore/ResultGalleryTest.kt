package com.securex.feature.securityscore

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthVerification
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Native Compose renders. The observations use the same policy fixtures as the Home reference. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ResultGalleryTest {
    @get:Rule val compose = createComposeRule()
    private val lock = HealthCheckId.SECURE_LOCK
    private val wifi = HealthCheckId.WIFI_SECURITY
    private val time = 1_797_324_000_000L
    private val sample = runBlocking {
        GraduationHealthFixture().scan(lock = false, wifi = WifiSecurityType.PERSONAL)
    }.dated(time)
    private val confirmed = runBlocking {
        GraduationHealthFixture().scan(wifi = WifiSecurityType.PERSONAL)
    }.dated(time + 120_000)
    private val open = runBlocking {
        GraduationHealthFixture().scan(wifi = WifiSecurityType.OPEN)
    }.dated(time)
    private val past = runBlocking {
        val fixture = GraduationHealthFixture()
        fixture.scan(wifi = WifiSecurityType.OPEN)
        fixture.scan(wifi = WifiSecurityType.PERSONAL)
    }.let { saved ->
        saved.copy(
            checkedAtMillis = time + 120_000,
            issues = saved.issues.map {
                it.copy(observedAtMillis = time)
            }
        )
    }

    private fun HealthSnapshot.dated(at: Long) = copy(
        checkedAtMillis = at,
        issues = issues.map { it.copy(observedAtMillis = at) }
    )

    @Test
    @Config(qualifiers = "ar-w412dp-h892dp-xhdpi")
    fun arabic() = render("ar", true)

    @Test
    @Config(qualifiers = "en-w360dp-h800dp-mdpi")
    fun english() = render("en", false)

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun largeArabic() = render("large-ar", true, 2f)

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun narrowEnglish() = render("narrow-en", false, 1.6f)

    @Test
    @Config(qualifiers = "ar-w800dp-h360dp-land-mdpi")
    fun landscape() = render("wide-ar", true)

    private fun render(prefix: String, rtl: Boolean, scale: Float = 1f) {
        val screen = mutableStateOf("results")
        val dark = mutableStateOf(true)
        val cases =
            listOf("results", "scan", "protection", "findings", "detail", "proof", "changes")
        val extra =
            listOf(
                "failed", "previous", "manual", "network", "empty", "unknown", "wifi-proof",
                "context", "optional", "filters", "usb", "unchanged"
            )
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(density.density, scale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    key(screen.value, dark.value) { SampleScreen(screen.value) }
                }
            }
        }
        for (night in listOf(true, false)) {
            val theme = if (night) "dark" else "light"
            for (case in if (prefix in listOf("ar", "en")) cases + extra else cases) {
                compose.runOnIdle {
                    screen.value = case
                    dark.value = night
                }
                val name = "$prefix-$theme-$case"
                if (case == "context") {
                    val text = if (rtl) "التفاصيل" else "Details"
                    compose.onNodeWithText(text).performScrollTo().performClick()
                    compose.onNodeWithTag("reading-APP_SPECIAL_CAPABILITIES").performScrollTo()
                }
                capture(name)
                if (case == "results") {
                    compose.onNodeWithText(if (rtl) "التفاصيل" else "Details").performClick()
                    val text = if (rtl) "تفاصيل الفحص والتخزين" else "Scan details and storage"
                    compose.onNodeWithText(
                        text
                    ).performScrollTo().assertIsDisplayed()
                    val refresh = if (rtl) "تحديث التقييم" else "Refresh assessment"
                    compose.onNodeWithText(refresh).performScrollTo().assertIsDisplayed()
                    capture("$name-evidence")
                    if (prefix in listOf("ar", "en")) {
                        val label = if (rtl) "السجل التقني" else "Technical record"
                        compose.onNodeWithText(
                            label
                        ).performScrollTo().assertIsDisplayed().performClick()
                        compose.onNodeWithText(refresh).performScrollTo().assertIsDisplayed()
                        capture("$name-rules")
                    }
                }
                if (case == "detail") {
                    val text = if (rtl) "الخطوات اليدوية" else "Manual steps"
                    compose.onNodeWithText(
                        text
                    ).performScrollTo().assertIsDisplayed().performClick()
                    val verify = if (rtl) "أعد الفحص للتأكد" else "Check again to confirm"
                    compose.onNodeWithText(verify).performScrollTo().assertIsDisplayed()
                    capture("$name-steps")
                }
            }
        }
    }

    @Composable
    private fun SampleScreen(name: String) {
        val state = sample.ui()
        when (name) {
            "optional" -> SecurityScoreScreen(optional.ui(), {}, {}, {}, {})

            "usb" -> IssueDetailScreen(HealthCheckId.USB_DEBUGGING.name, optional.ui(), {}, {})

            "filters" -> ActionCenterScreen(
                ActionCenterUiState(optional.ui()),
                {},
                {},
                {},
                {},
                {},
                onBack = {},
                filter = HealthPresentationCategory.DEVICE
            )

            "unchanged" -> Comparison(lock, sample, sample.dated(time + 120_000))

            "results", "context" -> SecurityScoreScreen(state, {
            }, {}, {}, {}, onManualCheck = { true })

            "failed" -> SecurityScoreScreen(state.copy(writeFailed = true), {}, {}, {}, {})

            "previous" -> SecurityScoreScreen(past.ui(), {}, {}, {}, {})

            "protection" -> DeviceProtectionGallery(state, {}, {}, {}, {})

            "scan" -> DeviceAssessmentScreen(state, {}, {}, {}, {}, {})

            "findings" -> ActionCenterScreen(ActionCenterUiState(state), {
            }, {}, {}, {}, {}, onBack = {})

            "detail", "manual" -> IssueDetailScreen(
                lock.name,
                state,
                {},
                {},
                actionFailed =
                    name == "manual"
            )

            "network" -> IssueDetailScreen(wifi.name, open.ui(), {}, {})

            "proof" -> Comparison(lock, sample, confirmed)

            "unknown" -> Comparison(wifi, open, past)

            "wifi-proof" -> Comparison(wifi, past, strong)

            "empty" -> HealthTimelineScreen(HealthTimelineUiState(loading = false), {}, {})

            else -> HealthTimelineScreen(HealthTimelineUiState(false, events = events), {}, {})
        }
    }

    private val optional = runBlocking {
        GraduationHealthFixture().scan(usb = true, portal = true)
    }.dated(time)

    private val strong = runBlocking { GraduationHealthFixture().scan() }.dated(time + 240_000)

    @Composable
    private fun Comparison(id: HealthCheckId, before: HealthSnapshot, after: HealthSnapshot) {
        val proof = HealthVerification(
            id = id,
            previous = before.checks.firstOrNull { it.id == id && before !== past },
            observedAt = time,
            saved = after
        )
        IssueDetailScreen(id.name, after.ui().copy(verification = proof), {}, {})
    }

    private val events = listOf(
        HealthTimelineEvent(
            lock,
            HealthChange.FINDING_CLEARED,
            time + 120_000,
            sample.policyVersion
        ),
        HealthTimelineEvent(wifi, HealthChange.CHECK_CHANGED, time + 120_000, sample.policyVersion),
        HealthTimelineEvent(lock, HealthChange.FINDING_OPENED, time, sample.policyVersion),
        HealthTimelineEvent(
            HealthCheckId.APP_PERMISSION_GRANTS,
            HealthChange.FINDING_CLEARED,
            time - 86400000L,
            "health-coverage-4"
        )
    )

    private fun capture(name: String) {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.first { File(it, "settings.gradle.kts").isFile }
        val out = File(root, "output/graduation-stage-4a/results").apply { mkdirs() }
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        try {
            File(out, "$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            image.recycle()
        }
    }
}
