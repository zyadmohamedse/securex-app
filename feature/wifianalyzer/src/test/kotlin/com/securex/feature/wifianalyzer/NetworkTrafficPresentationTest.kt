package com.securex.feature.wifianalyzer

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficSample
import com.securex.core.domain.network.TrafficUsage
import com.securex.core.ui.health.HealthUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class NetworkTrafficPresentationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun ratesScaleByByteUnitsWithoutRoundingPositiveTrafficToZero() {
        assertEquals("0 B/s", liveTrafficRateLabel(0.0))
        assertEquals("<0.01 B/s", liveTrafficRateLabel(.0000000008))
        assertEquals("0.5 B/s", liveTrafficRateLabel(.000004))
        assertEquals("200 B/s", liveTrafficRateLabel(.0016))
        assertEquals("1 KB/s", liveTrafficRateLabel(.008))
        assertEquals("1 MB/s", liveTrafficRateLabel(8.0))
        assertEquals("1 GB/s", liveTrafficRateLabel(8_000.0))
    }

    @Test fun roundOnlyTheDisplayedAmountAndCarryAcrossUnitBoundaries() {
        assertEquals("0 B", trafficBytesLabel(0))
        assertEquals("999 B", trafficBytesLabel(999))
        assertEquals("181 KB/s", liveTrafficRateLabel(1.451272))
        assertEquals("88 KB/s", liveTrafficRateLabel(0.700248))
        assertEquals("999 KB", trafficBytesLabel(999_499))
        assertEquals("1 MB", trafficBytesLabel(999_500))
        assertEquals("1.5 GB", trafficBytesLabel(1_527_000_000))
        assertEquals("1 TB", trafficBytesLabel(999_999_999_999))
        assertEquals("\u206620 Mbps\u2069", trafficRateLabel(20.0))
        assertEquals("\u20660.13 Mbps\u2069", trafficRateLabel(.126))
        assertEquals("1 KB", trafficBytesLabel(1_001))
        assertEquals("1 MB", trafficBytesLabel(1_000_001))
        assertEquals("1 GB", trafficBytesLabel(1_000_000_001))
    }

    @Test fun overviewAndActivityShowTheSameSmallLiveReadingWithoutUsageAccess() {
        val earlier = TrafficSample(TrafficBytes(1_000, 2_000), 1_000, interfaceToken = 42)
        val latest = earlier.copy(bytes = TrafficBytes(1_401, 2_001), elapsedMillis = 3_000)
        val rate = requireNotNull(latest.rateSince(earlier))
        val showActivity = mutableStateOf(false)
        val firewall = FirewallState()
        compose.setContent {
            SecureXTheme {
                if (showActivity.value) {
                    InternetActivityScreen(
                        firewall = firewall,
                        onBack = {},
                        traffic = NetworkTrafficUi(rate = rate, usage = TrafficUsage.NeedsAccess),
                        appsReady = true,
                        onApps = {}
                    )
                } else {
                    NetworkHubScreen(
                        state = HealthUiState(loading = false),
                        session = NetworkTestSession(),
                        firewall = firewall,
                        onBack = null,
                        onApps = {},
                        onActivity = { showActivity.value = true },
                        onScan = {},
                        onAdditional = {},
                        onSettings = {},
                        onIssue = {},
                        trafficRate = rate
                    )
                }
            }
        }
        compose.onNode(hasText("201 B/s")).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("0.5 B/s").assertIsDisplayed()
        compose.onNodeWithText("Live device traffic").performClick()
        compose.onNodeWithText("201 B/s").assertIsDisplayed()
        compose.onNodeWithText("0.5 B/s").assertIsDisplayed()
        compose.onNodeWithText("\u2066401 B\u2069 since the last sample").assertExists()
        compose.onNodeWithText("\u20661 B\u2069 since the last sample").assertExists()
        compose.onNodeWithText("Open Usage Access settings").assertExists()
    }
}
