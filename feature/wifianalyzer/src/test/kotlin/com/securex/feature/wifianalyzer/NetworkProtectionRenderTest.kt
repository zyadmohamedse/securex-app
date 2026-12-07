package com.securex.feature.wifianalyzer

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.securex.core.designsystem.component.LocalSecureXCompactPage
import com.securex.core.designsystem.component.LocalSecureXWorkspaceHeader
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXUtilityRow
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXNetworkTheme
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.domain.network.AppTrafficTotal
import com.securex.core.domain.network.BlockedAttempt
import com.securex.core.domain.network.BlockedHistory
import com.securex.core.domain.network.ConnectionProtocol
import com.securex.core.domain.network.DeviceDiscoveryResult
import com.securex.core.domain.network.DownloadSample
import com.securex.core.domain.network.EgressDetails
import com.securex.core.domain.network.EndpointSpeed
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficInterval
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficRate
import com.securex.core.domain.network.TrafficUsage
import com.securex.core.domain.network.VisibleDevice
import com.securex.core.domain.network.expandedAppLimit
import com.securex.core.model.health.WifiSecurityType
import java.io.File
import kotlinx.coroutines.flow.flowOf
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
        val rates = List(60) { index ->
            val download =
                2.4 + kotlin.math.sin(index * .18) * .72 + kotlin.math.sin(index * .62) * .31
            val upload = .54 + kotlin.math.sin(index * .23) * .19
            TrafficRate(download, upload, index * 2_000L, defaultInterfaceOnly = true)
        }
        val sampleLink = NetworkLinkDetails(
            "Home_WiFi",
            "5 GHz",
            R.string.network_link_wpa3,
            listOf("192.168.1.12", "2001:db8::12"),
            wifiReceiveMbps = 433,
            wifiTransmitMbps = 390
        )
        val windows = TrafficPeriod.HOUR.windows(
            1_793_172_240_000L,
            java.time.ZoneId.systemDefault()
        )
        val totals = NetworkTrafficUi(
            rate = rates.last(),
            usage = TrafficUsage.Available(
                listOf(
                    AppTrafficTotal(
                        setOf("synthetic.1"),
                        TrafficBytes(178_000_000, 8_000_000),
                        windows.mapIndexed {
                                index,
                                window
                            ->
                            TrafficInterval(
                                window,
                                TrafficBytes(
                                    listOf(12L, 25L, 16L, 48L, 43L, 34L)[index] * 1_000_000,
                                    listOf(1L, 1L, 1L, 2L, 1L, 2L)[index] * 1_000_000
                                )
                            )
                        }
                    ),
                    AppTrafficTotal(setOf("synthetic.2"), TrafficBytes(48_000_000, 4_000_000)),
                    AppTrafficTotal(setOf("synthetic.3"), TrafficBytes(22_000_000, 6_000_000))
                ),
                mobileIncluded = true,
                intervals = windows.mapIndexed { i, window ->
                    TrafficInterval(
                        window,
                        TrafficBytes(
                            listOf(19L, 36L, 32L, 65L, 57L, 39L)[i] * 1_000_000,
                            listOf(1L, 2L, 3L, 3L, 5L, 4L)[i] * 1_000_000
                        )
                    )
                }
            )
        )
        val rulesEnabled = mutableStateOf(true)
        val appBlocked = mutableStateOf(false)
        val dialFraction = mutableStateOf(0f)
        var requestedPeriod: TrafficPeriod? = null
        var blockRequests = 0
        var starts = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides
                    if (locale == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(1f, if (large) 1.6f else 1f),
                LocalSecureXCompactPage provides true
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    SecureXNetworkTheme {
                        key(page.value, dark.value) {
                            when (page.value) {
                                0, 2, 6 -> Column(Modifier.fillMaxSize()) {
                                    Box(Modifier.weight(1f)) {
                                        val selected = when (page.value) {
                                            2 -> NetworkPanel.ACTIVITY
                                            6 -> NetworkPanel.TOOLS
                                            else -> NetworkPanel.HUB
                                        }
                                        CompositionLocalProvider(
                                            LocalSecureXWorkspaceHeader provides {
                                                NetworkGalleryHeader(selected, { panel ->
                                                    page.value = when (panel) {
                                                        NetworkPanel.ACTIVITY -> 2
                                                        NetworkPanel.TOOLS -> 6
                                                        else -> 0
                                                    }
                                                })
                                            }
                                        ) {
                                            when (selected) {
                                                NetworkPanel.TOOLS -> NetworkTools({}, {}, {})

                                                NetworkPanel.ACTIVITY -> InternetActivityScreen(
                                                    firewall,
                                                    {},
                                                    appsReady = true,
                                                    apps = ui.value.apps,
                                                    traffic = totals,
                                                    onLoadUsage = { requestedPeriod = it }
                                                ) { page.value = 1 }

                                                else -> NetworkHubScreen(
                                                    networkFixture(
                                                        WifiSecurityType.WPA3
                                                    ),
                                                    NetworkTestSession(), firewall, null,
                                                    onApps = { page.value = 1 }, onActivity = {
                                                        page.value =
                                                            2
                                                    },
                                                    onScan = { page.value = 4 }, onAdditional = {
                                                        page.value =
                                                            3
                                                    },
                                                    onSettings = {}, onIssue = {},
                                                    trafficRate = rates.last(),
                                                    link = NetworkLinkDetails(
                                                        name = "Home_WiFi",
                                                        band = "5 GHz",
                                                        encryption = R.string.network_link_wpa3
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    if (large) {
                                        SecureXUtilityRow(SecureXIcons.List, "Navigation", {})
                                    } else {
                                        RootNavigationFixture()
                                    }
                                }

                                4 -> WifiAnalyzerScreen(
                                    networkFixture(
                                        com.securex.core.model.health.WifiSecurityType.WPA3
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
                                        routerActive = RouterService.FTP
                                    )
                                )

                                1 -> InternetAccessScreen(
                                    ui = ui.value,
                                    firewall = if (rulesEnabled.value) {
                                        firewall.copy(
                                            selectedPackages = setOf(
                                                "synthetic.1",
                                                "synthetic.2",
                                                "synthetic.4"
                                            )
                                        )
                                    } else {
                                        FirewallState()
                                    },
                                    onBack = { page.value = 0 },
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
                                    onReload = {}, onSave = { starts++ },
                                    onFilter = { ui.value = ui.value.copy(filter = it, limit = 20) }
                                )

                                3 -> NetworkAdditionalScreen(showPrivateDns = true) {
                                    page.value = 0
                                }

                                7 -> WifiAnalyzerScreen(
                                    networkFixture(),
                                    false,
                                    {},
                                    {},
                                    {},
                                    {},
                                    {},
                                    initiallyShowOptions = true
                                )

                                8 -> NetworkDevicesScreen(
                                    DevicesUi(
                                        result = DeviceDiscoveryResult.Complete(
                                            listOf(
                                                VisibleDevice("192.168.1.20", "Living Room TV"),
                                                VisibleDevice("192.168.1.24", "Laptop"),
                                                VisibleDevice("192.168.1.36", null)
                                            ),
                                            partial = false,
                                            localAddress = "192.168.1.12"
                                        )
                                    ),
                                    sampleLink,
                                    {},
                                    {},
                                    {},
                                    {}
                                )

                                9 -> AppTrafficScreen(
                                    ui.value.apps.first(),
                                    totals,
                                    {
                                    },
                                    {},
                                    {},
                                    false,
                                    isBlocked = appBlocked.value,
                                    blocked = {
                                        flowOf(
                                            BlockedHistory.Watching(
                                                listOf(
                                                    BlockedAttempt(
                                                        "203.0.113.24",
                                                        443,
                                                        ConnectionProtocol.TCP,
                                                        1_793_145_600_000
                                                    )
                                                )
                                            )
                                        )
                                    }
                                ) { blockRequests++ }

                                10, 11 -> NetworkMeasurementContent(
                                    speed = page.value == 10,
                                    ui = if (page.value == 10) {
                                        DiagnosticsUi(
                                            speed = EndpointSpeed(
                                                86.4,
                                                18.2,
                                                24,
                                                rates.mapIndexed {
                                                        index,
                                                        rate
                                                    ->
                                                    DownloadSample(
                                                        (index + 1) * 500_000_000L,
                                                        rate.downloadMbps * 35
                                                    )
                                                }
                                            )
                                        )
                                    } else {
                                        DiagnosticsUi(
                                            egress = EgressDetails(
                                                "203.0.113.24",
                                                "EG",
                                                64500,
                                                "Example provider"
                                            )
                                        )
                                    },
                                    link = sampleLink,
                                    host = "measure.example",
                                    back = {
                                    },
                                    onRun = {},
                                    onCancel = {}
                                )

                                12, 13, 14 -> DnsDiagnosticsContent(
                                    DnsDiagnosticsUiState(
                                        facts = ResolverNetworkFacts(
                                            connectionObserved = true,
                                            validated = true,
                                            canTest = true,
                                            privateDns = true,
                                            captivePortal = false
                                        ),
                                        loading = false,
                                        running = page.value == 13,
                                        observation = if (page.value ==
                                            14
                                        ) {
                                            ResolverObservation(ResolverOutcome.ANSWERS, 2, 36)
                                        } else {
                                            null
                                        }
                                    ),
                                    {},
                                    { false },
                                    {},
                                    {},
                                    {}
                                )

                                19 -> NetworkDialFace(1, 2, dns = true) { dialFraction.value }

                                16 -> NetworkAdditionalScreen(showPrivateDns = false) {}

                                17, 18 -> NetworkMeasurementContent(
                                    speed = page.value == 17,
                                    ui = DiagnosticsUi(),
                                    link = sampleLink,
                                    host = null,
                                    back = {},
                                    onRun = {},
                                    onCancel = {}
                                )

                                else -> error("Unknown preview")
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithText(if (locale == "ar") "الأدوات" else "Tools").performClick()
        compose.onNodeWithText(
            if (locale ==
                "ar"
            ) {
                "اختبار السرعة"
            } else {
                "Speed test"
            }
        ).performScrollTo().assertExists()
        compose.onNodeWithText(if (locale == "ar") "نظرة عامة" else "Overview").performClick()
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/network-fidelity/native").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            for (screen in (0..18).filterNot { it == 15 }) {
                compose.runOnIdle {
                    dark.value = theme
                    page.value = screen
                }
                val name = "$locale-${if (theme) "dark" else "light"}-$screen"
                fun capture(suffix: String = "") {
                    val image = compose.onRoot().captureToImage().asAndroidBitmap()
                    try {
                        File(output, "$name$suffix.png").outputStream().use {
                            check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
                        }
                    } finally {
                        image.recycle()
                    }
                }
                if (screen == 11) {
                    val map = if (locale == "ar") "خريطة مصر" else "Outline of Egypt"
                    compose.waitUntil(5_000) {
                        compose.onAllNodes(
                            androidx.compose.ui.test.hasContentDescription(map)
                        ).fetchSemanticsNodes().isNotEmpty()
                    }
                }
                val brand =
                    stringResourceForTest(
                        com.securex.core.designsystem.R.string.designsystem_brand_name
                    )
                val wordmark = compose.onNode(androidx.compose.ui.test.hasContentDescription(brand))
                if (screen == 0 || screen == 2 || screen == 6) {
                    wordmark.assertIsDisplayed()
                } else {
                    wordmark.assertDoesNotExist()
                }
                capture()
                if (!large && screen == 1) {
                    compose.runOnIdle { rulesEnabled.value = false }
                    capture("-off")
                    compose.runOnIdle { rulesEnabled.value = true }
                }
                if (!large && screen == 9) {
                    val before = blockRequests
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.traffic_block_app)
                    ).performClick()
                    compose.runOnIdle {
                        assertEquals(before + 1, blockRequests)
                        appBlocked.value = true
                    }
                    compose.onNodeWithText("المحظور").performScrollTo().performClick()
                    compose.onNodeWithText(
                        "عرض الاتصالات المحجوبة الآن"
                    ).performScrollTo().performClick()
                    capture("-blocked")
                    compose.runOnIdle { appBlocked.value = false }
                }
                if (!large && screen == 2) {
                    val label = trafficWindowLabel(windows.first())
                    compose.onNode(
                        hasContentDescription(label, substring = true)
                    ).performScrollTo().performClick()
                    compose.onNodeWithText(label).assertIsDisplayed()
                    capture("-interval")
                    compose.onNode(hasContentDescription(label, substring = true)).performClick()
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.traffic_hours_one)
                    ).performClick()
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.traffic_five_minutes)
                    ).performClick()
                    compose.runOnIdle { assertEquals(TrafficPeriod.FIVE_MINUTES, requestedPeriod) }
                    compose.onNodeWithText("حزم محجوبة حسب قواعدك").performScrollTo().performClick()
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.firewall_activity_scope)
                    ).performScrollTo()
                    capture("-blocked-count")
                    compose.onNodeWithText("عرض السجل").performScrollTo().performClick()
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.activity_history_scope)
                    ).performScrollTo()
                    capture("-expanded")
                }
                if (!large && screen == 13) {
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.resolver_query_started)
                    ).assertIsDisplayed()
                    compose.onAllNodesWithText(
                        stringResourceForTest(R.string.resolver_wait_answer)
                    ).assertCountEquals(2)
                    if (!theme) {
                        compose.runOnIdle { page.value = 19 }
                        repeat(12) { frame ->
                            compose.runOnIdle { dialFraction.value = frame / 12f }
                            capture("-motion-$frame")
                        }
                    }
                }
                if (!large && screen == 12) {
                    compose.onNodeWithText(
                        stringResourceForTest(R.string.resolver_run)
                    ).assertIsDisplayed().performClick()
                    capture("-consent")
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
        val save = if (locale == "ar") "حفظ القواعد" else "Save rules"
        compose.runOnIdle { assertEquals(0, starts) }
        compose.onNodeWithText(save).performClick()
        compose.runOnIdle { assertEquals(1, starts) }
    }

    private fun stringResourceForTest(id: Int): String =
        ApplicationProvider.getApplicationContext<Context>().getString(
            id
        )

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
            SecureXIcons.DevicePhone,
            SecureXIcons.Wifi,
            SecureXIcons.Layers,
            SecureXIcons.SettingsGear
        )
        SecureXBottomBar {
            labels.forEachIndexed { index, label ->
                SecureXBottomBarItem(index == 2, {}, icons[index], stringResource(label))
            }
        }
    }
}
