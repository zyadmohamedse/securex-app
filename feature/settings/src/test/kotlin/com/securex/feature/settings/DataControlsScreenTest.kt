package com.securex.feature.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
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
import org.robolectric.RuntimeEnvironment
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
                DataControlsScreen(HistoryUiState(loading = false, enabled = true, failed = true), {
                }, {}, {}, {}, {}, {})
            }
        }
        compose.onNode(switch).assertIsNotEnabled().assertIsOff()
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
        compose.onNodeWithText("Clear link history").performScrollTo().performClick()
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
        compose.onNodeWithText("Cancel").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, cancellations)
            assertEquals(0, confirmations)
        }
    }

    @Test fun failedOptOutStillShowsThePreviouslySavedPreference() {
        var reloads = 0
        compose.setContent {
            SecureXTheme {
                DataControlsScreen(
                    HistoryUiState(
                        loading = false,
                        enabled = true,
                        failed = true,
                        failedWrite = true
                    ),
                    {},
                    {},
                    {},
                    {},
                    {},
                    { reloads++ }
                )
            }
        }
        compose.onNode(switch).assertIsNotEnabled().assertIsOn()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, reloads) }
    }

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun arabicLinkConfirmationReachesPreservedDataAndBothActions() {
        checkArabicConfirmation(
            DeletionScope.LINKS,
            R.string.history_clear_body,
            R.string.gallery_clear_history
        )
    }

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun arabicPhoneConfirmationReachesPreservedDataAndBothActions() {
        checkArabicConfirmation(
            DeletionScope.HEALTH,
            R.string.gallery_health_keep_links,
            R.string.gallery_health_clear
        )
    }

    private fun checkArabicConfirmation(scope: DeletionScope, disclosure: Int, confirm: Int) {
        val context = RuntimeEnvironment.getApplication()
        var deletes = 0
        var cancellations = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, fontScale = 2f)
            ) {
                SecureXTheme(darkTheme = true) {
                    DeletionPage(scope, onConfirm = { deletes++ }, onCancel = { cancellations++ })
                }
            }
        }
        compose.onNodeWithText(context.getString(disclosure)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.history_cancel))
            .performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(1, cancellations)
            assertEquals(0, deletes)
        }
        compose.onNodeWithText(
            context.getString(confirm)
        ).performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, deletes) }
    }
}
