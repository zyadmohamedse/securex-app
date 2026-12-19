package com.securex.feature.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class ScanResultFeedbackTest {
    @get:Rule val compose = createComposeRule()

    @Test fun optionalAndConnectionRowsOpenTheRightFinding() {
        val portal = usbWarning.copy(id = HealthCheckId.CAPTIVE_PORTAL)
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = homeTestAssessment(usbWarning, portal),
                    onOpenFinding = { opened += it },
                    onRefresh = { error("Unexpected refresh") }
                )
            }
        }
        compose.onNodeWithText("Network sign-in").performScrollTo().performClick()
        compose.onNodeWithText("USB debugging").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("CAPTIVE_PORTAL", "USB_DEBUGGING"), opened) }
    }

    @Test fun retainedFindingAndSaveFailureStayVisibleDuringRecovery() {
        val issue = SecurityIssue(
            id = "SECURE_LOCK",
            domain = SecurityDomain.DEVICE_PROTECTION,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = HealthCheckId.SECURE_LOCK,
            observedAtMillis = 100
        )
        val state = mutableStateOf(
            homeTestAssessment(checkedAt = 200, retained = listOf(issue)).copy(writeFailed = true)
        )
        val opened = mutableListOf<String>()
        var retries = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(state = state.value, onOpenFinding = {
                    opened += it
                }, onRetry = { retries++ })
            }
        }
        compose.onNodeWithText("Observed earlier on", substring = true).assertExists()
        compose.onNodeWithText(
            "The latest check did not confirm this finding.",
            substring = true
        ).assertExists()
        compose.onNodeWithText(
            "Couldn’t save this check"
        ).assertExists()
        compose.onNodeWithText("Secure screen lock").assertExists()
        compose.onNodeWithText("Secure screen lock").performScrollTo().performClick()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(listOf("SECURE_LOCK"), opened)
            assertEquals(1, retries)
        }
        compose.runOnIdle {
            state.value = state.value.copy(
                busy = true,
                writeFailed = false,
                progress = HealthRefreshProgress(emptySet(), emptyList(), 13, saving = true)
            )
        }
        compose.onNodeWithText("Saving assessment…").assertExists()
        compose.onNodeWithText(
            "Couldn’t save this check"
        ).assertDoesNotExist()
    }
}
