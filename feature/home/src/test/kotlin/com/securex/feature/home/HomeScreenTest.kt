package com.securex.feature.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import kotlinx.coroutines.runBlocking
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
        compose.onNodeWithText("No checks could be assessed").assertExists()
    }

    @Test fun limitedWifiExplainsTheGapAndKeepsResultsSeparateFromRefresh() {
        val saved = runBlocking {
            GraduationHealthFixture().scan(
                usb = true,
                developer = true,
                wifi = WifiSecurityType.PERSONAL
            )
        }
        val state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
        val clicks = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = state,
                    onOpenSecurityScore = { clicks += "results" },
                    onRefresh = { clicks += "refresh" }
                )
            }
        }
        compose.onNodeWithText("Personal Wi-Fi (PSK)").assertExists()
        compose.onNodeWithText("All results").performScrollTo().performClick()
        compose.onNodeWithText("Check the router", substring = true)
            .performScrollTo().performClick()
        compose.onNodeWithText("Check again").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("results", "results", "refresh"), clicks) }
    }

    @Test fun startOnlyAppearsWhenReady() {
        val state = mutableStateOf(HealthUiState())
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = state.value, onRefresh = { refreshes++ })
            }
        }
        compose.onNodeWithText("Start phone check").assertDoesNotExist()
        compose.runOnIdle { state.value = HealthUiState(loading = false, busy = true) }
        compose.onNodeWithText("Checking now").assertExists()
        compose.onNodeWithText("Start phone check").assertDoesNotExist()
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
                    onOpenApk = { opened += "apk" },
                    onOpenContent = { opened += "content" },
                    onOpenTimeline = { opened += "timeline" },
                    onOpenAwareness = { opened += "guide" },
                    onOpenPermissions = { opened += "apps" },
                    onOpenSecurityScore = { opened += "assessment" },
                    onOpenDevice = { opened += "device" },
                    onOpenNetwork = { opened += "network" }
                )
            }
        }
        for (label in listOf("Open Device", "Open Network")) {
            compose.onNode(withActionLabel(label)).performScrollTo().performClick()
        }
        val shortcuts = listOf(
            "Link",
            "QR code",
            "Message",
            "App file",
            "All tools",
            "Changes between checks",
            "Safety guide",
            "App access",
            "All results"
        )
        for (label in shortcuts) {
            compose.onNodeWithText(label).performScrollTo().performClick()
        }
        compose.onNodeWithContentDescription("Settings and Data Controls").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    "device",
                    "network",
                    "link",
                    "qr",
                    "message",
                    "apk",
                    "content",
                    "timeline",
                    "guide",
                    "apps",
                    "assessment"
                ),
                opened
            )
        }
    }

    @Test fun featuredFindingFollowsTheSavedAssessmentAndClearsAfterAPass() {
        val state = mutableStateOf(homeTestAssessment(lockOff))
        val opened = mutableListOf<String>()
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = state.value, onOpenFinding = {
                    opened += it
                }, onRefresh = { refreshes++ })
            }
        }
        compose.onNodeWithText("Screen lock was off").assertExists()
        compose.onNodeWithText("Review screen lock").performClick()
        compose.onNodeWithText("Check again").performScrollTo().performClick()

        compose.runOnIdle { state.value = homeTestAssessment(usbDisabled, openWifi) }
        compose.onNodeWithText("Screen lock was off").assertDoesNotExist()
        compose.onNodeWithText("Wi-Fi was open").assertExists()
        compose.onNodeWithText("Review Wi-Fi").performScrollTo().performClick()

        compose.runOnIdle { state.value = homeTestAssessment(usbDisabled) }
        compose.onNodeWithText("Some checks could not be completed").assertExists()
        compose.onNodeWithText("Review Wi-Fi").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(listOf("SECURE_LOCK", "WIFI_SECURITY"), opened)
            assertEquals(1, refreshes)
        }
    }

    @Test fun eachFindingRowHasOneReviewActionAndShowsTheSavedTime() {
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(lockOff, openWifi),
                    onOpenFinding = { opened += it },
                    onOpenDevice = { opened += "device" },
                    onOpenNetwork = { opened += "network" }
                )
            }
        }
        compose.onNodeWithText("Screen lock was off").assertExists()
        compose.onNodeWithText("Last check", substring = true).assertExists()
        compose.onNodeWithText("Review screen lock").performScrollTo().performClick()
        compose.onNodeWithText("Wi-Fi was open").performScrollTo().performClick()
        compose.onNode(withActionLabel("Open Device")).performScrollTo().performClick()
        compose.onNode(withActionLabel("Open Network")).performScrollTo().performClick()
        compose.onNodeWithText("View details").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(listOf("SECURE_LOCK", "WIFI_SECURITY", "device", "network"), opened)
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
        compose.onNodeWithText("Couldn’t load the last check").assertExists()
        compose.onNodeWithText("Start with a phone check").assertDoesNotExist()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun missingChecksOpenTheSavedEvidenceWithoutARefresh() {
        var opens = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(),
                    onOpenSecurityScore = { opens++ },
                    onRefresh = { error("Evidence is read only") }
                )
            }
        }
        compose.onNodeWithText("Unanswered checks · 6").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, opens) }
    }

    @Test fun unassessedNetworkDetailsOpenSavedCoverage() {
        var coverageOpens = 0
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(lockOff),
                    onOpenSecurityScore = { coverageOpens++ },
                    onRefresh = { refreshes++ }
                )
            }
        }
        compose.onNodeWithText("All results").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, coverageOpens)
            assertEquals(0, refreshes)
        }
    }

    private fun withActionLabel(label: String) = SemanticsMatcher(label) { node ->
        node.config.getOrNull(SemanticsActions.OnClick)?.label == label
    }
}
