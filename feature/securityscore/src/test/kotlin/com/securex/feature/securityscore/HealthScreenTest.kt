package com.securex.feature.securityscore

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.DeviceProtectionFacts
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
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
class HealthScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun deviceCardKeepsOneStatusWhileScanIsRunning() {
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentCard(HealthUiState(loading = false, busy = true), {}, {}, {})
            }
        }
        compose.onNodeWithText("Checking phone settings, apps and connection…").assertExists()
        compose.onNodeWithText("Start device scan").assertDoesNotExist()
        compose.onNodeWithText("Scan details").assertDoesNotExist()
    }

    @Test fun deviceCardWithUnknownUsbDoesNotShowAllClear() {
        val checks = DeviceProtectionPolicy().evaluate(
            DeviceProtectionFacts(
                secureLock = true,
                androidApi = 34,
                patchAgeDays = null,
                developerOptions = false,
                usbDebugging = null
            )
        )
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentCard(
                    HealthUiState(
                        snapshot = HealthSnapshot(1234, "test", checks, emptyList()),
                        loading = false
                    ),
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Limited scan result").assertExists()
        compose.onNodeWithText("No action needed").assertDoesNotExist()
    }

    @Test fun savedDeviceResultOffersDetailsAndExplicitRecheck() {
        val snapshot = runBlocking { GraduationHealthFixture().scan(lock = false) }
        var refreshes = 0
        var opened: String? = null
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentCard(
                    HealthUiState(snapshot, CalculateSecurityHealth()(snapshot), loading = false),
                    onRefresh = { refreshes++ },
                    onRetry = {},
                    onDetails = {},
                    onIssue = { opened = it }
                )
            }
        }
        compose.onNodeWithText("Review screen lock").performClick()
        compose.runOnIdle {
            assertEquals(
                snapshot.issues.first {
                    it.checkId == HealthCheckId.SECURE_LOCK
                }.id,
                opened
            )
        }
        compose.onNodeWithText("Start device scan").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, refreshes) }
        compose.onNodeWithText("Check again").performClick()
        compose.runOnIdle { assertEquals(1, refreshes) }
    }

    @Test fun deviceCardShowsScopeAndDispatchesExplicitRefresh() {
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentCard(HealthUiState(loading = false), { refreshes++ }, {})
            }
        }
        compose.onNodeWithText("Not checked yet").assertExists()
        compose.onNodeWithText("default network", substring = true).assertExists()
        compose.runOnIdle { assertEquals(0, refreshes) }
        compose.onNodeWithText("Start device scan").performClick()
        compose.runOnIdle { assertEquals(1, refreshes) }
    }

    @Test fun deviceCardOffersRetryWhenSavedAssessmentCannotLoad() {
        var retries = 0
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentCard(
                    HealthUiState(loading = false, readFailed = true),
                    {},
                    { retries++ }
                )
            }
        }
        compose.onNodeWithText(
            "The saved assessment could not load.",
            substring = true
        ).assertExists()
        compose.onNodeWithText("Not checked yet").assertDoesNotExist()
        compose.onNodeWithText("Start device scan").assertDoesNotExist()
        compose.onNodeWithText("Retry").performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun findingShowsObservedTimeAndDispatchesItsSafeAction() {
        var action: HealthAction? = null
        val id = HealthCheckId.SECURE_LOCK
        val issue = SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.HIGH,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 1234,
            action = HealthAction.SECURITY_SETTINGS
        )
        val state =
            HealthUiState(
                snapshot = HealthSnapshot(5678, "test", emptyList(), listOf(issue)),
                loading = false
            )
        compose.setContent {
            SecureXTheme { IssueDetailScreen(id.name, state, {}, { action = it }) }
        }
        compose.onNodeWithText("Secure screen lock").assertExists()
        compose.onNodeWithText("Last checked:", substring = true).assertExists()
        compose.onNodeWithText(
            "Previously observed; not reconfirmed in the latest assessment.",
            substring = true
        ).assertExists()
        compose.onNodeWithText("Open system settings").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(HealthAction.SECURITY_SETTINGS, action) }
    }

    @Test fun initialLoadingCannotRefreshOrClaimAssessment() {
        compose.setContent { SecureXTheme { SecurityScoreScreen(HealthUiState(), {}, {}, {}, {}) } }
        compose.onNodeWithText("Loading the last result…").assertExists()
        compose.onNodeWithText("Refresh assessment").assertIsNotEnabled()
    }

    @Test fun currentFindingIsExplicitlyReconfirmed() {
        val id = HealthCheckId.SECURE_LOCK
        val issue = SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.HIGH,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 1234
        )
        val check = com.securex.core.model.health.HealthCheck(
            id = id,
            availability = com.securex.core.model.health.CapabilityAvailability.AVAILABLE,
            outcome = com.securex.core.model.health.CheckOutcome.FAIL,
            observation = com.securex.core.model.health.HealthObservation.DISABLED
        )
        val snapshot = HealthSnapshot(1234, "test", listOf(check), listOf(issue))
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(id.name, HealthUiState(snapshot = snapshot, loading = false), {
                }, {})
            }
        }
        compose.onNodeWithText(
            "Observed again in the latest recorded assessment.",
            substring = true
        ).assertExists()
        compose.onNodeWithText(
            "Previously observed; not reconfirmed in the latest assessment.",
            substring = true
        ).assertDoesNotExist()
    }

    @Test fun loadedEmptyStateOffersExplicitRefresh() {
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                SecurityScoreScreen(HealthUiState(loading = false), {}, { refreshes++ }, {}, {})
            }
        }
        compose.onNodeWithText("Refresh assessment").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, refreshes) }
    }

    @Test fun missingIssueDoesNotExposeSettingsAction() {
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen("missing", HealthUiState(loading = false), {}, {})
            }
        }
        compose.onNodeWithText("Open system settings").assertDoesNotExist()
    }

    @Test fun protectionFilterExcludesNetworkFindingsWithoutChangingTheSource() {
        val id = HealthCheckId.WIFI_SECURITY
        val issue = SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 1234
        )
        val snapshot = HealthSnapshot(1234, "test", emptyList(), listOf(issue))
        compose.setContent {
            SecureXTheme {
                SecurityScoreScreen(
                    HealthUiState(snapshot = snapshot, loading = false),
                    {},
                    {},
                    {},
                    {},
                    domain = com.securex.core.model.health.SecurityDomain.DEVICE_PROTECTION
                )
            }
        }
        compose.onNodeWithText("Wi-Fi encryption").assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(issue), snapshot.issues) }
    }
}
