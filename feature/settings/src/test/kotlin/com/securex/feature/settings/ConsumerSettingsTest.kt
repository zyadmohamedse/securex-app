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
                    SettingsActions(onOpenLanguage = {
                        pageOpens++
                    }, onOpenAppearance = { pageOpens++ }),
                    onTheme = { theme = it },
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

    @Test fun dataRowsOpenTheirFocusedDestinations() {
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    SettingsUiState(loading = false),
                    SettingsActions(
                        onOpenAssessment = { opened += "report" },
                        onOpenHistory = { opened += "history" },
                        onOpenDataControls = { opened += "data" },
                        onOpenTimeline = { opened += "timeline" }
                    )
                )
            }
        }
        compose.onNodeWithText("Scan history").assertExists()
        compose.onNodeWithText("Latest security report").performScrollTo().performClick()
        compose.onNodeWithText("Link history").performScrollTo().performClick()
        compose.onNodeWithText("Data controls").performScrollTo().performClick()
        compose.onNodeWithText("Device state changes").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("report", "history", "data", "timeline"), opened) }
    }

    @Test fun accessSetupLinksToEachOwningControl() {
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                CapabilitiesScreen(
                    onBack = {},
                    onCamera = { opened += "qr" },
                    onApps = { opened += "apps" },
                    onNetwork = { opened += "network" },
                    onAppLock = { opened += "lock" }
                )
            }
        }
        for (title in listOf("QR scanner", "App permissions", "Network", "App Lock")) {
            compose.onNodeWithText(title).performScrollTo().performClick()
        }
        compose.runOnIdle { assertEquals(listOf("qr", "apps", "network", "lock"), opened) }
    }

    @Test fun helpStartsCollapsedAndOpensPrivacy() {
        var opens = 0
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    SettingsUiState(loading = false),
                    SettingsActions(onOpenPrivacy = { opens++ })
                )
            }
        }
        compose.onNodeWithText("Privacy").assertDoesNotExist()
        compose.onNodeWithText("Privacy and sharing").performScrollTo().performClick()
        compose.onNodeWithText("Privacy").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, opens) }
    }

    @Test fun expandedHelpKeepsAboutAndReplayIndependent() {
        val opened = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    SettingsUiState(loading = false),
                    SettingsActions(
                        onOpenAbout = { opened += "about" },
                        onReplayIntroduction = { opened += "replay" }
                    ),
                    history = HistoryPreference.OFF
                )
            }
        }
        compose.onNodeWithText("Off").assertExists()
        compose.onNodeWithText("Privacy and sharing").performScrollTo().performClick()
        compose.onNodeWithText("About SecureX").performScrollTo().performClick()
        compose.onNodeWithText("Replay introduction").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("about", "replay"), opened) }
    }

    @Test fun appearanceSaveFailureKeepsPreviousSelectionAndAllowsRetry() {
        var retried: ThemeMode? = null
        compose.setContent {
            SecureXTheme {
                SettingsScreen(
                    SettingsUiState(
                        loading = false,
                        themeMode = ThemeMode.LIGHT,
                        error = SettingsError.WRITE_FAILED
                    ),
                    SettingsActions(),
                    onTheme = { retried = it }
                )
            }
        }
        compose.onNodeWithText("Your previous appearance is still in use.").assertExists()
        compose.onNodeWithText("Data controls").assertExists()
        compose.onNodeWithText("Access setup").assertExists()
        compose.onNodeWithText("Light").assertIsSelected()
        compose.onNodeWithText("Dark").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(ThemeMode.DARK, retried) }
    }
}
