package com.securex.feature.settings

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
            SecureXTheme { HealthDataSection(HealthDataState(failed = true), {}, {}, {}, {}) }
        }
        compose.onNodeWithText("Clear saved health results").assertIsNotEnabled()
    }

    @Test fun confirmingClearRequiresExplicitDialogAction() {
        var confirms = 0
        compose.setContent {
            SecureXTheme {
                HealthDataSection(
                    HealthDataState(
                        loading = false,
                        hasData = true,
                        confirm = true
                    ),
                    {
                    },
                    { confirms++ },
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Cancel").assertExists()
        compose.onNode(
            hasText("Clear saved health results") and hasAnyAncestor(isDialog())
        ).performClick()
        compose.runOnIdle { assertEquals(1, confirms) }
    }
}
