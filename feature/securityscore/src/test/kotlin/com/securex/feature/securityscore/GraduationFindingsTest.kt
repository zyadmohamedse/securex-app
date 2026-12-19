package com.securex.feature.securityscore

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.health.HealthCheckId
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
class GraduationFindingsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun mixedResultOpensTheLeadFinding() {
        val saved = runBlocking { GraduationHealthFixture().mixed() }
        var opened: String? = null
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentScreen(
                    state = HealthUiState(snapshot = saved, loading = false),
                    onBack = {},
                    onRefresh = {},
                    onRetry = {},
                    onIssue = { opened = it },
                    onProtection = {},
                    animateScan = false
                )
            }
        }
        compose.onNodeWithText("Review finding").performClick()
        val expected = HealthCheckId.WIFI_SECURITY
        compose.runOnIdle { assertEquals(expected.name, opened) }
    }

    @Test fun networkFilterHeadlineForOneLockAndOneWifiFinding() {
        val saved = runBlocking {
            GraduationHealthFixture().scan(lock = false, wifi = WifiSecurityType.OPEN)
        }
        val health = HealthUiState(
            snapshot = saved,
            summary = CalculateSecurityHealth()(saved),
            loading = false
        )
        val state = ActionCenterUiState(health, ProjectHealthActions()(saved))
        compose.setContent {
            SecureXTheme {
                ActionCenterScreen(
                    state,
                    {},
                    {},
                    {},
                    {},
                    {},
                    filter = HealthPresentationCategory.NETWORK
                )
            }
        }
        val headline = "1 open finding"
        compose.onNodeWithText(headline).assertExists()
    }
}
