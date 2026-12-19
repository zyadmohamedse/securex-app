package com.securex.feature.wifianalyzer

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Real Compose components, synthetic coded states, host graphics. Not phone acceptance. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ConsumerNetworkRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishHostRenders() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicHostRenders() = render("ar", LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "ar-w320dp-h844dp-mdpi")
    fun arabicLargeNarrowRenders() = render("ar-large", LayoutDirection.Rtl, 1.6f)

    @Test
    @Config(qualifiers = "en-w844dp-h390dp-land-mdpi")
    fun englishLandscapeRenders() = render("en-landscape", LayoutDirection.Ltr)

    private fun render(locale: String, direction: LayoutDirection, scale: Float = 1f) {
        val dark = mutableStateOf(false)
        val state = mutableStateOf(HealthUiState(loading = false))
        val session = mutableStateOf(NetworkTestSession())
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(LocalDensity.current.density, scale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    WifiAnalyzerScreen(state.value, false, null, {
                    }, {}, {}, {}, session = session.value)
                }
            }
        }
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/network-action/native").apply { mkdirs() }
        val clear = networkFixture()
        val review = networkFixture(WifiSecurityType.OPEN)
        val later = runBlocking {
            val fixture = GraduationHealthFixture()
            fixture.scan(wifi = WifiSecurityType.OPEN)
            val snapshot = fixture.scan(wifi = WifiSecurityType.PERSONAL)
            // Project the fixture clock's two ticks onto the same date as the other examples.
            snapshot.copy(
                checkedAtMillis = 1_793_145_600_000L,
                issues = snapshot.issues.map { it.copy(observedAtMillis = 1_793_142_000_000L) }
            )
        }
        val retained = HealthUiState(later, CalculateSecurityHealth()(later), loading = false)
        val states = listOf(
            "idle" to HealthUiState(loading = false),
            "clear" to clear,
            "review" to review,
            "limited" to networkFixture(WifiSecurityType.PERSONAL),
            "proxy" to networkFixture(proxyConfigured = true),
            "offline" to networkFixture(connected = false),
            "error" to review.copy(writeFailed = true),
            "retained" to retained,
            "progress" to clear.copy(
                busy = true,
                progress = HealthRefreshProgress(
                    activeChecks = HealthCheckId.entries.filter {
                        it.domain ==
                            com.securex.core.model.health.SecurityDomain.NETWORK
                    }.toSet(),
                    completed = emptyList(),
                    total = 13
                )
            )
        )
        for ((name, fixture) in states) {
            for (theme in listOf(false, true)) {
                compose.runOnIdle {
                    dark.value = theme
                    state.value = fixture
                }
                save(File(output, "$locale-${if (theme) "dark" else "light"}-$name.png"))
            }
        }
        for (theme in listOf(false, true)) {
            compose.runOnIdle {
                dark.value = theme
                state.value = clear
                session.value = NetworkTestSession()
            }
            compose.onNodeWithText(
                if (direction ==
                    LayoutDirection.Rtl
                ) {
                    "تفاصيل الفحص"
                } else {
                    "Scan details"
                }
            )
                .performScrollTo().performClick()
            compose.onNodeWithText(
                if (direction ==
                    LayoutDirection.Rtl
                ) {
                    "معلومات الاتصال"
                } else {
                    "Connection facts"
                }
            )
                .performScrollTo().performClick()
            save(File(output, "$locale-${if (theme) "dark" else "light"}-details.png"))
            compose.onNodeWithText(
                if (direction ==
                    LayoutDirection.Rtl
                ) {
                    "معلومات الاتصال"
                } else {
                    "Connection facts"
                }
            )
                .performClick()
            compose.onNodeWithText(
                if (direction ==
                    LayoutDirection.Rtl
                ) {
                    "تفاصيل الفحص"
                } else {
                    "Scan details"
                }
            )
                .performScrollTo().performClick()
        }
        val closed = RouterService.entries.map {
            RouterServiceCheck(it, RouterServiceResult.NOT_REACHABLE)
        }
        val activeStates = listOf(
            "router-progress" to
                NetworkTestSession(
                    work = NetworkWork.ROUTER,
                    routerAuthorized = true,
                    routerActive = RouterService.FTP,
                    routerResults = closed.take(1)
                ),
            "https-progress" to
                NetworkTestSession(
                    work = NetworkWork.HTTPS,
                    consented = true,
                    routerAuthorized = true,
                    routerResults = closed
                ),
            "active-results" to
                NetworkTestSession(
                    result = SecureConnectionResult.VERIFIED,
                    consented = true,
                    routerAuthorized = true,
                    routerResults =
                        closed.filter { it.service != RouterService.HTTP } +
                            RouterServiceCheck(
                                RouterService.HTTP,
                                RouterServiceResult.SERVICE_RESPONDED
                            ),
                    checkedAtMillis = 1793145600000,
                    routerCheckedAtMillis = 1793145600000
                ),
            "inconclusive" to NetworkTestSession(
                result = SecureConnectionResult.UNAVAILABLE,
                consented = true,
                checkedAtMillis = 1793145600000
            ),
            "certificate-review" to
                NetworkTestSession(
                    result = SecureConnectionResult.CERTIFICATE_REJECTED,
                    consented = true,
                    checkedAtMillis = 1793145600000
                )
        )
        for ((name, active) in activeStates) {
            for (theme in listOf(false, true)) {
                compose.runOnIdle {
                    dark.value = theme
                    state.value = clear
                    session.value = active
                }
                save(File(output, "$locale-${if (theme) "dark" else "light"}-$name.png"))
            }
        }
    }

    @Test fun englishConsentAfterTap() = captureConsent("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w412dp-h892dp-mdpi")
    fun arabicConsentAfterTap() = captureConsent("ar", LayoutDirection.Rtl)

    private fun captureConsent(locale: String, direction: LayoutDirection) {
        val dark = mutableStateOf(false)
        var starts = 0
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    NetworkMeasurementContent(
                        speed = true,
                        ui = DiagnosticsUi(),
                        link = NetworkLinkDetails(),
                        host = "measure.example",
                        back = {},
                        onRun = { starts++ },
                        onCancel = {}
                    )
                }
            }
        }
        val app = RuntimeEnvironment.getApplication()
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/network-action/native").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            compose.onNodeWithText(app.getString(R.string.measure_start)).performClick()
            val cancel = compose.onNodeWithText(app.getString(R.string.resolver_cancel))
            cancel.performScrollTo().assertIsDisplayed()
            val dialog = compose.onNode(isDialog())
            val heading = compose.onNode(
                hasText(app.getString(R.string.gallery_speed)) and hasAnyAncestor(isDialog())
            ).fetchSemanticsNode().boundsInRoot
            val center = dialog.fetchSemanticsNode().boundsInRoot.center.x
            assertEquals(direction == LayoutDirection.Rtl, heading.center.x > center)
            val bitmap = dialog.captureToImage().asAndroidBitmap()
            val mode = if (theme) "dark" else "light"
            try {
                File(output, "$locale-$mode-measure-consent.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally {
                bitmap.recycle()
            }
            cancel.performClick()
            compose.runOnIdle { assertEquals(0, starts) }
        }
    }

    private fun save(file: File) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
