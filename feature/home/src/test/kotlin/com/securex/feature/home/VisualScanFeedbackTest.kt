package com.securex.feature.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.DeviceProtectionFacts
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class VisualScanFeedbackTest {
    @get:Rule val compose = createComposeRule()
    private val checks = DeviceProtectionPolicy().evaluate(
        DeviceProtectionFacts(true, 34, 100, false, false)
    )

    @Test fun partialResultLeadsWithAStateAndExplainsCoverageBehindAnExplicitControl() {
        val snapshot = HealthSnapshot(1000, "health-coverage-3", checks, emptyList())
        compose.setContent {
            SecureXTheme {
                HealthCoverageStrip(
                    HealthUiState(snapshot, CalculateSecurityHealth()(snapshot), loading = false)
                )
            }
        }
        compose.onNodeWithText("Some checks could not be completed").assertExists()
        compose.onNodeWithText("Partial assessment · available checks only").assertExists()
        // The fixture has no encryption reading, so it remains unanswered.
        compose.onNodeWithText("Assessed 3 · Informational 2 · Unanswered 10").assertExists()
        val counts = "Passed 3 · Flagged 0 · Unassessed 12"
        compose.onNodeWithText(counts, substring = true).assertDoesNotExist()
        compose.onNodeWithText("What was assessed?").performClick()
        compose.onNodeWithText(counts, substring = true).assertExists()
    }

    @Test fun actualReadStagesKeepLimitedReadingsDistinctFromSuccessfulSecurityChecks() {
        compose.setContent {
            SecureXTheme {
                HealthCoverageStrip(
                    HealthUiState(
                        loading = false,
                        busy = true,
                        progress = HealthRefreshProgress(
                            setOf(HealthCheckId.WIFI_SECURITY),
                            checks,
                            13
                        )
                    )
                )
            }
        }
        compose.onNodeWithText("Device").assertExists()
        compose.onNodeWithText("Connection").assertExists()
        compose.onNodeWithText("Apps").assertExists()
        compose.onNodeWithText("Limited reading").assertExists()
        compose.onNodeWithText("Reading…").assertExists()
        compose.onNodeWithText("Waiting").assertExists()
        compose.onNodeWithText("Read complete").assertDoesNotExist()
        compose.onNodeWithText("Provisional readings · not saved yet").assertExists()
    }
}
