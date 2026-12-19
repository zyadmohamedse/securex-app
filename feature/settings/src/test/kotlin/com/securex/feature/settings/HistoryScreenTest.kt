package com.securex.feature.settings

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en-w360dp-h800dp", application = android.app.Application::class)
class HistoryScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun historySeparatesUnreadableOffAndEmptyWithAnExplicitRouteToControls() {
        val state = mutableStateOf(HistoryUiState())
        var retries = 0
        var opens = 0
        compose.setContent {
            SecureXTheme {
                HistoryScreen(state.value, {}, {}, {}, {}, { retries++ }, { opens++ })
            }
        }
        compose.onNodeWithText("Loading link history…").assertIsDisplayed()
        compose.onNodeWithText("Link history is off").assertDoesNotExist()
        compose.runOnIdle { state.value = HistoryUiState(loading = false, failed = true) }
        compose.onNodeWithText("No saved links yet").assertDoesNotExist()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, retries)
            state.value = HistoryUiState(loading = false)
        }
        compose.onNodeWithText("Link history is off").assertIsDisplayed()
        compose.onNodeWithText("Data controls").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, opens)
            state.value = HistoryUiState(loading = false, enabled = true)
        }
        compose.onNodeWithText("No saved links yet").assertIsDisplayed()
        compose.onNodeWithText("Clear link history").assertDoesNotExist()
    }

    @Test fun earlierHostAndResultStayVisibleWhilePausedAndVersionsExpandOnDemand() {
        compose.setContent { SecureXTheme { RenderSettingsAudit("history-paused") } }
        compose.onNodeWithText("Saving is off.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("High-risk signal", substring = true).assertExists()
        compose.onNodeWithText("ui-fixture", substring = true).assertDoesNotExist()
        val host = compose.onNodeWithText("\u2066account.example\u2069")
        host.performScrollTo().performClick()
        compose.onNodeWithText("Engine: ui-fixture", substring = true).assertExists()
        host.performClick()
        compose.onNodeWithText("ui-fixture", substring = true).assertDoesNotExist()
    }
}
