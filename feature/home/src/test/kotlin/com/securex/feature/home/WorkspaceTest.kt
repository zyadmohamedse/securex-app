package com.securex.feature.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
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
class WorkspaceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun firstActionUsesTheSavedPriorityAndShowsCoverage() {
        val saved =
            runBlocking {
                GraduationHealthFixture().scan(lock = false, wifi = WifiSecurityType.OPEN)
            }
        var opened: String? = null
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false),
                    onOpenFinding = { opened = it }
                )
            }
        }
        compose.onNodeWithText("All results").assertExists()
        compose.onNodeWithText("Wi-Fi was open").assertExists()
        compose.onNodeWithText("Review screen lock").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(HealthCheckId.SECURE_LOCK.name, opened) }
    }
}
