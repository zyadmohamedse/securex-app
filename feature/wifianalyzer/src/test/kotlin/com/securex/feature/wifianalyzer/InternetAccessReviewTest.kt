package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficInterval
import com.securex.core.domain.network.TrafficUsage
import com.securex.core.domain.network.TrafficWindow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class InternetAccessReviewTest {
    @get:Rule val compose = createComposeRule()

    @Test fun consentExplainsVpnConflictAndEmptyAllowListBeforeCancellation() {
        var dismissals = 0
        compose.setContent {
            SecureXTheme {
                InternetAccessConsent(
                    mode = FirewallMode.ALLOW_SELECTED,
                    onDismiss = { dismissals++ },
                    onConfirm = { error("Cancellation cannot request a VPN") }
                )
            }
        }
        compose.onNode(hasText("replaces your current VPN", substring = true)).assertExists()
        compose.onNode(hasText("An empty list blocks", substring = true)).assertExists()
        compose.onNodeWithText("Cancel").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, dismissals) }
    }

    @Test fun reviewClearsSearchAndActivationUsesOverviewWithoutEditingRules() {
        val saved = FirewallState(
            mode = FirewallMode.BLOCK_SELECTED,
            selectedPackages = setOf("a")
        )
        val state = mutableStateOf(
            InternetAccessState(
                loaded = true,
                mode = saved.mode,
                selection = saved.selectedPackages,
                apps = listOf(FirewallApp("a", "Alpha"), FirewallApp("b", "Beta")),
                query = "Beta"
            )
        )
        var visits = 0
        compose.setContent {
            SecureXTheme {
                InternetAccessScreen(
                    ui = state.value,
                    firewall = saved,
                    onBack = {},
                    onSelect = { _, _ -> error("Review cannot edit rules") },
                    onQuery = { state.value = state.value.copy(query = it) },
                    onMore = {},
                    onReload = {},
                    onSave = { error("Navigation cannot save rules") },
                    onFilter = { state.value = state.value.copy(filter = it) },
                    onStop = { visits++ }
                )
            }
        }
        compose.onNodeWithText("View selected (1)").performClick()
        compose.runOnIdle {
            assertEquals("", state.value.query)
            assertEquals("a", state.value.matching.single().packageName)
        }
        compose.onNodeWithText("Show all apps").performClick()
        compose.onNodeWithText("Open Overview to start blocking").performClick()
        compose.runOnIdle {
            assertEquals(2, state.value.matching.size)
            assertEquals(1, visits)
        }
    }

    @Test fun draftsPreventShortcutEvenWhenTheCallerLeavesTheActionEnabled() {
        compose.setContent {
            SecureXTheme {
                AppTrafficScreen(
                    app = FirewallApp("synthetic.a", "Alpha"),
                    traffic = NetworkTrafficUi(usage = TrafficUsage.NeedsAccess),
                    back = {},
                    onRefresh = {},
                    onUsageSettings = {},
                    usageSettingsFailed = true,
                    blocked = { error("Opening an app cannot start watching") },
                    hasDraft = true,
                    onBlock = { error("Cannot overwrite a draft") }
                )
            }
        }
        compose.onNodeWithText("Block app internet").assertIsNotEnabled()
        compose.onNodeWithText(
            "Save or undo changes in Manage apps before blocking."
        ).assertExists()
        compose.onNodeWithText("Couldn't open Usage Access settings.").assertExists()
        compose.onNodeWithText("Open Usage Access settings").performScrollTo().assertExists()
    }

    @Test fun activeBlockingCanBeReachedWithoutUsageAccess() {
        var visits = 0
        compose.setContent {
            SecureXTheme {
                InternetActivityScreen(
                    firewall = FirewallState(status = FirewallStatus.ACTIVE),
                    onBack = {},
                    traffic = NetworkTrafficUi(usage = TrafficUsage.NeedsAccess),
                    appsReady = true,
                    onStop = { visits++ },
                    onApps = {}
                )
            }
        }
        compose.onNodeWithText("Open Overview to stop blocking").performScrollTo().performClick()
        compose.onNodeWithText("Open Usage Access settings").assertExists()
        compose.runOnIdle { assertEquals(1, visits) }
    }

    @Test fun intervalTextSeparatesMissingReadingsFromMeasuredZero() {
        val intervals = listOf(
            TrafficInterval(TrafficWindow(0, 60_000), TrafficBytes(0, 1_001)),
            TrafficInterval(TrafficWindow(60_000, 120_000), null)
        )
        compose.setContent {
            SecureXTheme { Column { TrafficPeriodChart(intervals, null) {} } }
        }
        compose.onNode(hasText("Some intervals are missing", substring = true)).assertExists()
        compose.onNodeWithText("View history").performClick()
        compose.onNode(hasText("1 KB", substring = true)).assertExists()
        compose.onNode(hasText("Usage unavailable", substring = true)).assertExists()
    }
}
