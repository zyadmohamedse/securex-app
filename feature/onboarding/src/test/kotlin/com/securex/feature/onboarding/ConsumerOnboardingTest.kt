package com.securex.feature.onboarding

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
@Config(sdk = [28], qualifiers = "en-w390dp-h844dp", application = android.app.Application::class)
class ConsumerOnboardingTest {
    @get:Rule val compose = createComposeRule()

    @Test fun theAccessOverviewCanBeSkippedWithOneContinueAction() {
        var saved = 0
        compose.setContent { SecureXTheme { SetupScreen({ saved++ }, {}) } }
        compose.onNodeWithText("Set up access").assertExists()
        compose.onNodeWithText("App traffic totals").assertExists()
        compose.onNodeWithText("App internet blocking").assertExists()
        compose.onNodeWithText("App Lock").assertExists()
        compose.runOnIdle { assertEquals(0, saved) }
        compose.onNodeWithText("Continue to Home").performClick()
        compose.runOnIdle { assertEquals(1, saved) }
    }

    @Test fun finishingAndGoingBackAreDisabledDuringSaveAndFailureAllowsRetry() {
        val state = mutableStateOf(OnboardingUiState())
        var saves = 0
        compose.setContent { SecureXTheme { SetupScreen({ saves++ }, {}, state.value) } }
        compose.onNodeWithText("Continue to Home").performClick()
        compose.runOnIdle { state.value = OnboardingUiState(busy = true) }
        compose.onNodeWithContentDescription("Previous").assertIsNotEnabled()
        compose.onNodeWithText("Continue to Home").assertIsNotEnabled()
        compose.runOnIdle { state.value = OnboardingUiState(failed = true) }
        compose.onNodeWithText("Could not save your choice. Try again.").assertExists()
        compose.onNodeWithText("Continue to Home").performClick()
        compose.runOnIdle { assertEquals(2, saves) }
    }

    @Test fun largeTextKeepsIntroductionActionsReachable() {
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides
                    androidx.compose.ui.unit.Density(1f, 2f)
            ) { SecureXTheme { SetupScreen({}, {}) } }
        }
        compose.onNodeWithText("Continue to Home").performScrollTo().assertIsDisplayed()
    }

    @Test fun welcomeCanContinueDirectlyAndExploreSetupSeparately() {
        val state = mutableStateOf(OnboardingUiState())
        val actions = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                WelcomeScreen(
                    onContinue = { actions += "home" },
                    onExploreSetup = { actions += "setup" },
                    state = state.value
                )
            }
        }
        compose.onNodeWithText("Continue to Home").assertIsDisplayed().performClick()
        compose.onNodeWithText("Explore optional setup").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(listOf("home", "setup"), actions)
            state.value = OnboardingUiState(busy = true)
        }
        compose.onNodeWithText("Continue to Home").assertIsNotEnabled()
        compose.onNodeWithText("Explore optional setup").assertIsNotEnabled()
    }
}
