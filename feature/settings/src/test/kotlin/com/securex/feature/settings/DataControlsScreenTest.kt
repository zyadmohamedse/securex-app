package com.securex.feature.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class DataControlsScreenTest {
    @get:Rule val compose = createComposeRule()
    private val switch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

    @Test fun `consent has one labeled switch and clicking label changes it once`() {
        var changes = 0
        compose.setContent {
            SecureXTheme {
                DataControlsScreen(HistoryUiState(loading = false), {
                }, { changes++ }, {}, {}, {}, {})
            }
        }
        compose.onNode(
            switch
        ).assertTextContains("Keep URL history").assertIsOff().assertIsEnabled()
            .performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, changes) }
    }

    @Test fun `unreadable consent cannot be enabled`() {
        compose.setContent {
            SecureXTheme {
                DataControlsScreen(HistoryUiState(loading = false, failed = true), {
                }, {}, {}, {}, {}, {})
            }
        }
        compose.onNode(switch).assertIsNotEnabled()
    }

    @Test fun `clearing history requires visible confirmation`() {
        var requests = 0
        var confirmations = 0
        compose.setContent {
            SecureXTheme {
                DataControlsScreen(HistoryUiState(loading = false), {
                }, {}, { requests++ }, { confirmations++ }, {}, {})
            }
        }
        compose.onNodeWithText("Clear history").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, requests)
            assertEquals(0, confirmations)
        }
    }

    @Test
    @Config(qualifiers = "ar")
    fun `Arabic dark large text retains the labeled consent action`() {
        var changes = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, fontScale = 2f)
            ) {
                SecureXTheme(darkTheme = true) {
                    DataControlsScreen(HistoryUiState(loading = false), {
                    }, { changes++ }, {}, {}, {}, {})
                }
            }
        }
        compose.onNode(switch).assertTextContains("حفظ سجل الروابط").assertIsEnabled()
            .performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, changes) }
    }

    @Test fun `confirmed deletion is explicit and cancelable`() {
        var confirmations = 0
        var cancellations = 0
        compose.setContent {
            SecureXTheme {
                DataControlsScreen(
                    HistoryUiState(loading = false, confirmClear = true),
                    {},
                    {},
                    {},
                    { confirmations++ },
                    { cancellations++ },
                    {}
                )
            }
        }
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {
            assertEquals(1, cancellations)
            assertEquals(0, confirmations)
        }
    }
}
