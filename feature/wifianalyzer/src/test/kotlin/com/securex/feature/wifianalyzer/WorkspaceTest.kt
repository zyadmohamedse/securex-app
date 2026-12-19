package com.securex.feature.wifianalyzer

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.network.EndpointSpeed
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class WorkspaceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun toolsLabelBothMeasurementsWhenTheServiceIsAbsent() {
        compose.setContent {
            SecureXTheme { NetworkTools({}, {}, {}, measurementAvailable = false) }
        }
        compose.onNodeWithText("Wi-Fi link rate").assertExists()
        compose.onNodeWithText("Device IP addresses").assertExists()
        compose.onNodeWithText("Speed test").assertDoesNotExist()
        compose.onNodeWithText("Public IP address").assertDoesNotExist()
    }

    @Test fun completedSpeedShowsTheMeasuredHostWithoutNeedingAnSsid() {
        compose.setContent {
            SecureXTheme {
                NetworkMeasurementContent(
                    speed = true,
                    ui = DiagnosticsUi(speed = EndpointSpeed(20.0, 4.0, 120)),
                    link = NetworkLinkDetails(),
                    host = "speed.cloudflare.com",
                    back = {},
                    onRun = { error("No repeat") },
                    onCancel = {}
                )
            }
        }
        compose.onNodeWithText("speed.cloudflare.com", substring = true).assertExists()
        compose.onNodeWithText("20.00 Mbps", substring = true).assertExists()
        compose.onNodeWithText("Unavailable").assertDoesNotExist()
    }

    @Test fun savedAndLiveEvidenceStaySeparateAndStoppedRulesDoNotClaimBlocking() {
        val saved = runBlocking { GraduationHealthFixture().scan(wifi = WifiSecurityType.PERSONAL) }
        compose.setContent {
            SecureXTheme {
                NetworkHubScreen(
                    state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false),
                    session = NetworkTestSession(),
                    firewall = FirewallState(
                        mode = FirewallMode.BLOCK_SELECTED,
                        selectedPackages = setOf("test.example")
                    ),
                    onBack = null,
                    onApps = {},
                    onActivity = {},
                    onScan = {},
                    onAdditional = {},
                    onSettings = {},
                    onIssue = {},
                    link = NetworkLinkDetails(encryption = R.string.network_link_wpa3)
                )
            }
        }
        compose.onNodeWithText("Last saved check").assertExists()
        compose.onNodeWithText("Connected now").assertExists()
        compose.onNodeWithText("Selected in saved rules · 1").assertExists()
        compose.onNodeWithText("1 blocked").assertDoesNotExist()
    }
}
