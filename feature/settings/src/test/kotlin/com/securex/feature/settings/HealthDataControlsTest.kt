package com.securex.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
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
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class HealthDataControlsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun unavailableStorageDisablesClear() {
        compose.setContent {
            SecureXTheme { HealthDataFixture(HealthDataState(loading = false, failed = true)) }
        }
        compose.onNodeWithText("Delete phone check data").assertIsNotEnabled()
    }

    @Test fun openingAndCancelingConfirmationDoNotDeletePhoneChecks() {
        val state = mutableStateOf(HealthDataState(loading = false, hasData = true))
        var confirms = 0
        compose.setContent {
            SecureXTheme {
                HealthDataFixture(
                    state.value,
                    onClear = { state.value = state.value.copy(confirm = true) },
                    onConfirm = { confirms++ },
                    onCancel = { state.value = state.value.copy(confirm = false) }
                )
            }
        }
        compose.onNodeWithText("Delete phone check data").performScrollTo().performClick()
        compose.onNodeWithText("Latest phone check summary").assertExists()
        compose.onNodeWithText("Cancel").performScrollTo().performClick()
        compose.onNodeWithText("Data controls").assertExists()
        compose.runOnIdle { assertEquals(0, confirms) }
        compose.onNodeWithText("Delete phone check data").performScrollTo().performClick()
        compose.onNodeWithText("Delete phone check data").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, confirms) }
    }

    @Composable
    private fun HealthDataFixture(
        state: HealthDataState,
        onClear: () -> Unit = {},
        onConfirm: () -> Unit = {},
        onCancel: () -> Unit = {}
    ) {
        DataControlsScreen(
            state = HistoryUiState(loading = false),
            onBack = {},
            onEnabled = {},
            onClear = {},
            onConfirm = {},
            onCancel = {},
            onRetry = {},
            health = HealthDataControls(state, onClear, onConfirm, onCancel, onRetry = {})
        )
    }
}
