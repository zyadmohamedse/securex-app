package com.securex.feature.wifianalyzer

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.component.SecureXUtilityRow
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.expandedAppLimit
import com.securex.core.ui.health.HealthUiState
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "ar-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class NetworkProtectionRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun productionScreensRenderAndAppRowsExpand20Then10() = renderAndInteract("ar", false)

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun narrowEnglishLargeTextRemainsScrollable() = renderAndInteract("en", true)

    private fun renderAndInteract(locale: String, large: Boolean) {
        val page = mutableStateOf(0)
        val dark = mutableStateOf(false)
        val ui = mutableStateOf(
            InternetAccessState(
                apps = (1..45).map {
                    FirewallApp("synthetic.$it", "App ${it.toString().padStart(2, '0')}")
                },
                loaded = true,
                selection = setOf("synthetic.1", "synthetic.2", "synthetic.3")
            )
        )
        val firewall = FirewallState(
            status = FirewallStatus.ACTIVE,
            selectedPackages = setOf("synthetic.1", "synthetic.2", "synthetic.3"),
            discardedPackets = 128
        )
        var starts = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides
                    if (locale == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(1f, if (large) 1.6f else 1f)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    when (page.value) {
                        0 -> Column(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(1f)) {
                                NetworkHubScreen(
                                    HealthUiState(
                                        loading = false
                                    ),
                                    NetworkTestSession(), firewall, null,
                                    onApps = { page.value = 1 }, onActivity = { page.value = 2 },
                                    onScan = { page.value = 4 }, onAdditional = { page.value = 3 },
                                    onSettings = {}, onIssue = {}
                                )
                            }
                            if (large) {
                                SecureXUtilityRow(SecureXIcons.List, "Navigation", {})
                            } else {
                                RootNavigationFixture()
                            }
                        }

                        4 -> WifiAnalyzerScreen(
                            networkFixture(
                                com.securex.core.model.health.WifiSecurityType.OPEN
                            ),
                            false,
                            { page.value = 0 }, {}, {}, {}, {},
                            session = NetworkTestSession(
                                result = SecureConnectionResult.VERIFIED
                            ),
                            onAdditional = { page.value = 3 }
                        )

                        5 -> WifiAnalyzerScreen(
                            networkFixture(),
                            false,
                            { page.value = 0 },
                            {},
                            {},
                            {},
                            {},
                            session = NetworkTestSession(
                                work = NetworkWork.ROUTER,
                                consented = true,
                                routerAuthorized = true,
                                routerActive = com.securex.core.domain.health.RouterService.FTP
                            )
                        )

                        1 -> InternetAccessScreen(
                            ui = ui.value, firewall = FirewallState(), onBack = { page.value = 0 },
                            onSelect = { name, allowed ->
                                ui.value =
                                    ui.value.copy(
                                        selection = if (allowed) {
                                            ui.value.selection + name
                                        } else {
                                            ui.value.selection -
                                                name
                                        }
                                    )
                            },
                            onQuery = { ui.value = ui.value.copy(query = it, limit = 20) },
                            onMore = {
                                ui.value =
                                    ui.value.copy(
                                        limit = expandedAppLimit(
                                            ui.value.limit,
                                            ui.value.matching.size
                                        )
                                    )
                            },
                            onReload = {}, onStart = { starts++ }, onStop = {},
                            onFilter = { ui.value = ui.value.copy(filter = it, limit = 20) }
                        )

                        2 -> InternetActivityScreen(firewall, { page.value = 0 }) { page.value = 1 }

                        else -> NetworkAdditionalScreen { page.value = 0 }
                    }
                }
            }
        }
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/network-firewall/native").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            for (screen in 0..5) {
                compose.runOnIdle {
                    dark.value = theme
                    page.value = screen
                }
                val image = compose.onRoot().captureToImage().asAndroidBitmap()
                File(
                    output,
                    "$locale-${if (theme) "dark" else "light"}-$screen.png"
                ).outputStream().use {
                    check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            }
        }
        compose.runOnIdle { page.value = 1 }
        compose.runOnIdle { assertEquals(20, ui.value.limit) }
        val more = if (locale == "ar") "عرض 10 إضافية" else "Show 10 more"
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(more))
        compose.onNodeWithText(more).performClick()
        compose.runOnIdle { assertEquals(30, ui.value.limit) }
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(more))
        compose.onNodeWithText(more).performClick()
        compose.runOnIdle { assertEquals(40, ui.value.limit) }
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("App 01"))
        compose.onNodeWithText("App 01").performClick()
        compose.runOnIdle { assertEquals(setOf("synthetic.2", "synthetic.3"), ui.value.selection) }
        val start = if (locale ==
            "ar"
        ) {
            "تشغيل الحجب بهذه القائمة"
        } else {
            "Start blocking with this list"
        }
        compose.onNodeWithText(start).performClick()
        compose.runOnIdle { assertEquals(0, starts) }
        // The app disclosure is a real consent step; dismissal must not activate anything.
        compose.onNodeWithText(
            if (locale ==
                "ar"
            ) {
                "إلغاء"
            } else {
                "Cancel"
            }
        ).performClick()
        compose.runOnIdle { assertEquals(0, starts) }
    }

    /** Same root widgets and label/icon order as the app shell; routes are tested in app tests. */
    @Composable
    private fun RootNavigationFixture() {
        val labels = listOf(
            R.string.code_network_home,
            R.string.code_network_device,
            R.string.network_scan_title,
            R.string.code_network_content,
            R.string.code_network_settings
        )
        val icons = listOf(
            SecureXIcons.Home,
            SecureXIcons.Shield,
            SecureXIcons.Wifi,
            SecureXIcons.Scan,
            SecureXIcons.Settings
        )
        SecureXBottomBar {
            labels.forEachIndexed { index, label ->
                SecureXBottomBarItem(index == 2, {}, icons[index], stringResource(label))
            }
        }
    }
}
