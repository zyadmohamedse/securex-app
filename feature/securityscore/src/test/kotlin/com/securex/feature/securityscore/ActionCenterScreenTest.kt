package com.securex.feature.securityscore

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class ActionCenterScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun historicalNetworkFindingShowsTimeScopeSeverityAndOpensOnlyItsCodedDetail() {
        val id = HealthCheckId.WIFI_SECURITY
        val snapshot =
            HealthSnapshot(
                checkedAtMillis = 200,
                policyVersion = "test",
                checks = emptyList(),
                issues = listOf(
                    SecurityIssue(
                        id = id.name,
                        domain = id.domain,
                        severity = Severity.LOW,
                        evidence = emptyList(),
                        status = IssueStatus.OPEN,
                        checkId = id,
                        observedAtMillis = 100
                    )
                )
            )
        val state =
            ActionCenterUiState(
                HealthUiState(
                    snapshot = snapshot,
                    summary = CalculateSecurityHealth()(snapshot),
                    loading = false
                ),
                ProjectHealthActions()(snapshot)
            )
        var opened: String? = null
        compose.setContent {
            SecureXTheme { ActionCenterScreen(state, {}, { opened = it }, {}, {}, {}) }
        }
        compose.onNodeWithText(
            "Previously observed;",
            substring = true
        ).performScrollTo().assertExists()
        compose.onNodeWithText("Severity: Low", substring = true).assertExists()
        compose.onNodeWithText(
            "Historical network observation:",
            substring = true
        ).performScrollTo().assertExists()
        compose.onNodeWithText(
            "Previously observed;",
            substring = true
        ).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(id.name, opened) }
    }

    @Test fun failedReadIsNotReportedAsEmptyAndRetryDispatchesOnce() {
        var retries = 0
        compose.setContent {
            SecureXTheme {
                ActionCenterScreen(
                    ActionCenterUiState(health = HealthUiState(loading = false, readFailed = true)),
                    { retries++ },
                    {},
                    {},
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("No recorded open findings", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun filtersExposeSelectionAndDispatchCategoryWithoutChangingAssessment() {
        var filter: HealthPresentationCategory? = null
        compose.setContent {
            SecureXTheme {
                ActionCenterScreen(
                    ActionCenterUiState(),
                    {},
                    {},
                    {},
                    {},
                    {},
                    filter = HealthPresentationCategory.DEVICE,
                    onFilter = { filter = it }
                )
            }
        }
        compose.onNodeWithText("Device").performScrollTo().assertIsSelected()
        compose.onNodeWithText("Network").performClick()
        compose.runOnIdle { assertEquals(HealthPresentationCategory.NETWORK, filter) }
    }

    @Test fun settingsFailureLeavesFindingOpenAndKeepsVerificationAdvice() {
        val id = HealthCheckId.SECURE_LOCK
        val finding = SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.HIGH,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 100
        )
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(
                    id.name,
                    HealthUiState(
                        snapshot = HealthSnapshot(100, "test", emptyList(), listOf(finding)),
                        loading = false
                    ),
                    {},
                    {},
                    actionFailed = true
                )
            }
        }
        compose.onNodeWithText(
            "Opening settings does not fix",
            substring = true
        ).performScrollTo().assertExists()
        compose.onNodeWithText(
            "Could not open settings.",
            substring = true
        ).performScrollTo().assertExists()
        compose.onNodeWithText(
            "In Android Settings, open Security, then Screen lock."
        ).assertExists()
        compose.onNodeWithText("Check again to confirm").assertExists()
        compose.runOnIdle { assertEquals(IssueStatus.OPEN, finding.status) }
    }
}
