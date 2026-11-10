package com.securex.feature.settings

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.AppLanguage
import com.securex.core.model.preferences.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en-w390dp-h844dp", application = android.app.Application::class)
class ConsumerSettingsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun inlineChoicesDispatchWithoutOpeningPreferencePagesAndDisableDuringSave() {
        val state = mutableStateOf(SettingsUiState(loading = false, themeMode = ThemeMode.LIGHT))
        var theme: ThemeMode? = null
        var language: AppLanguage? = null
        var pageOpens = 0
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    state.value,
                    SettingsActions({
                        pageOpens++
                    }, { pageOpens++ }, {}, {}, {}, {}),
                    onTheme = {
                        theme =
                            it
                    },
                    onLanguage = { language = it }
                )
            }
        }
        compose.onNodeWithText("Light").assertIsSelected()
        compose.onNodeWithText("Dark").performClick()
        compose.onNodeWithText("English").performClick()
        compose.runOnIdle {
            assertEquals(ThemeMode.DARK, theme)
            assertEquals(AppLanguage.ENGLISH, language)
            assertEquals(0, pageOpens)
            state.value = state.value.copy(busy = true)
        }
        compose.onNodeWithText("Dark").assertIsNotEnabled()
        compose.onNodeWithText("English").assertIsNotEnabled()
    }

    @Test fun dataSectionIsInlineAndStartsCollapsed() {
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    SettingsUiState(loading = false),
                    SettingsActions({
                    }, {
                    }, {
                    }, {
                    }, {
                    }, {
                    }),
                    dataContent = {
                        androidx.compose.material3.Text("test data controls")
                    }
                )
            }
        }
        compose.onNodeWithText("test data controls").assertDoesNotExist()
        compose.onNodeWithText("Privacy and data").performScrollTo().performClick()
        compose.onNodeWithText("test data controls").performScrollTo().assertExists()
    }

    @Test fun settingsDoesNotRenderSecurityFindingsFromLegacySlot() {
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    SettingsUiState(loading = false),
                    SettingsActions({}, {}, {}, {}, {}, {}),
                    reviewContent = { androidx.compose.material3.Text("legacy security findings") }
                )
            }
        }
        compose.onNodeWithText("Your review actions").assertDoesNotExist()
        compose.onNodeWithText("legacy security findings").assertDoesNotExist()
    }
}
