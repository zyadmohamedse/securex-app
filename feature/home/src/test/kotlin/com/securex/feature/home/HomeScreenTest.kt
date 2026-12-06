package com.securex.feature.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.health.HealthUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class HomeScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun anAttemptedButUnassessedDomainDoesNotClaimItWasNeverChecked() {
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = homeTestAssessment())
            }
        }
        compose.onNodeWithText("Not checked yet").assertDoesNotExist()
        compose.onNodeWithText("Readings without an assessment").assertExists()
    }

    @Test fun refreshDisabledDuringLoadingAndBusyThenDispatchesWhenReady() {
        val state = mutableStateOf(HealthUiState())
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = state.value, onRefresh = { refreshes++ })
            }
        }
        compose.onNodeWithText("Start phone check").performScrollTo().assertIsNotEnabled()
        compose.runOnIdle { state.value = HealthUiState(loading = false, busy = true) }
        compose.onNodeWithText("Checking now").assertIsNotEnabled()
        compose.runOnIdle { state.value = HealthUiState(loading = false) }
        compose.onNodeWithText("Start phone check").performClick()
        compose.runOnIdle { assertEquals(1, refreshes) }
    }

    @Test fun homeShortcutsHaveDirectLabeledCallbacks() {
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(usbDisabled),
                    onOpenUrlScanner = { opened += "link" },
                    onOpenQrScanner = { opened += "qr" },
                    onOpenSmsScanner = { opened += "message" },
                    onOpenAwareness = { opened += "guide" },
                    onOpenPermissions = { opened += "apps" },
                    onOpenSecurityScore = { opened += "assessment" },
                    onOpenDevice = { opened += "device" },
                    onOpenNetwork = { opened += "network" }
                )
            }
        }
        val shortcuts = listOf(
            "Open Device",
            "Open Network",
            "Link",
            "QR code",
            "Message",
            "Security guide",
            "App access",
            "Assessment details"
        )
        for (label in shortcuts) {
            compose.onNodeWithText(label).performScrollTo().performClick()
        }
        compose.onNodeWithContentDescription("Settings and Data Controls").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                listOf("device", "network", "link", "qr", "message", "guide", "apps", "assessment"),
                opened
            )
        }
    }

    @Test fun featuredFindingFollowsTheSavedAssessmentAndClearsAfterAPass() {
        val state = mutableStateOf(homeTestAssessment(usbWarning))
        val opened = mutableListOf<String>()
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = state.value, onOpenFinding = {
                    opened += it
                }, onRefresh = { refreshes++ })
            }
        }
        compose.onNodeWithText("USB debugging", substring = true).assertExists()
        compose.onNodeWithText("Review").performClick()
        compose.onNodeWithText("Check again").performScrollTo().performClick()

        compose.runOnIdle { state.value = homeTestAssessment(usbDisabled, openWifi) }
        compose.onNodeWithText("USB debugging", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Open Wi-Fi").assertExists()
        compose.onNodeWithText("Review").performScrollTo().performClick()

        compose.runOnIdle { state.value = homeTestAssessment(usbDisabled) }
        compose.onNodeWithText("No findings in the check").assertExists()
        compose.onNodeWithText("Some checks couldn’t be assessed.").assertExists()
        compose.onNodeWithText("Review").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(listOf("USB_DEBUGGING", "WIFI_SECURITY"), opened)
            assertEquals(1, refreshes)
        }
    }

    @Test fun deviceAndNetworkFindingsKeepTheirOwnActionsAndSavedTime() {
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(usbWarning, openWifi),
                    onOpenFinding = { opened += it },
                    onOpenDevice = { opened += "device" },
                    onOpenNetwork = { opened += "network" }
                )
            }
        }
        compose.onNodeWithText("Security summary").assertExists()
        compose.onNodeWithText("Last saved check").assertExists()
        val findings = compose.onAllNodesWithText("Review")
        findings[0].performScrollTo().performClick()
        findings[1].performScrollTo().performClick()
        val details = compose.onAllNodesWithText("View details")
        listOf("Device details", "Network details").forEachIndexed { index, label ->
            details[index].assert(
                SemanticsMatcher(label) { node ->
                    node.config.getOrNull(SemanticsActions.OnClick)?.label == label
                }
            ).performScrollTo().performClick()
        }
        compose.runOnIdle {
            assertEquals(listOf("USB_DEBUGGING", "WIFI_SECURITY", "device", "network"), opened)
        }
    }

    @Test fun unreadableFirstAssessmentHasRetryWithoutAFirstRunClaim() {
        var retries = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = HealthUiState(loading = false, readFailed = true), onRetry = {
                    retries++
                })
            }
        }
        compose.onNodeWithText("Assessment unavailable").assertExists()
        compose.onNodeWithText("Start with a phone check").assertDoesNotExist()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun unassessedNetworkDetailsOpenSavedCoverage() {
        var coverageOpens = 0
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(usbWarning),
                    onOpenSecurityScore = { coverageOpens++ },
                    onRefresh = { refreshes++ }
                )
            }
        }
        compose.onAllNodesWithText("View details")[1].performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, coverageOpens)
            assertEquals(0, refreshes)
        }
    }
}
