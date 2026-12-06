package com.securex.feature.wifianalyzer

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.ui.health.HealthUiState
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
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
        val retained = review.copy(
            snapshot = requireNotNull(review.snapshot).copy(
                checkedAtMillis = requireNotNull(review.snapshot).checkedAtMillis + 10000
            )
        )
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

    private fun save(file: File) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
