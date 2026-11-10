package com.securex.feature.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthUiState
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

    @Test fun retainedFindingAndSaveFailureStayVisibleAndAppGuidanceRoutesToAccess() {
        val issue = SecurityIssue(
            id = "special",
            domain = SecurityDomain.APPLICATION_TRUST,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = HealthCheckId.APP_SPECIAL_CAPABILITIES,
            observedAtMillis = 100
        )
        val snapshot = HealthSnapshot(200, "test", emptyList(), listOf(issue))
        val state = mutableStateOf(
            HealthUiState(
                snapshot = snapshot,
                summary = CalculateSecurityHealth()(snapshot),
                loading = false,
                writeFailed = true
            )
        )
        var opened = 0
        compose.setContent {
            SecureXTheme {
                Column {
                    HealthCoverageStrip(state.value)
                    DashboardNextStep(state.value, {}, {}, { opened++ })
                }
            }
        }
        compose.onNodeWithText("1 earlier observations still need review").assertExists()
        compose.onNodeWithText(
            "The last attempt was not saved. Any result shown is the previous saved assessment."
        ).assertExists()
        compose.onNodeWithText("Special capability indicators").performClick()
        compose.runOnIdle { assertEquals(1, opened) }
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
