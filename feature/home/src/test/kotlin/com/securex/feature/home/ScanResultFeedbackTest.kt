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

    @Test fun retainedFindingAndSaveFailureStayVisibleDuringRecovery() {
        val issue = SecurityIssue(
            id = "special",
            domain = SecurityDomain.APPLICATION_TRUST,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = HealthCheckId.APP_SPECIAL_CAPABILITIES,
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
            "The last attempt was not saved. Any result shown is the previous saved assessment."
        ).assertExists()
        compose.onNodeWithText("Special capability indicators").assertExists()
        compose.onNodeWithText("Review").performScrollTo().performClick()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(listOf("special"), opened)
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
            "The last attempt was not saved. Any result shown is the previous saved assessment."
        ).assertDoesNotExist()
    }
}
