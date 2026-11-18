package com.securex.feature.onboarding

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertHasNoClickAction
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
@Config(sdk = [28], qualifiers = "en-w390dp-h844dp", application = android.app.Application::class)
class ConsumerOnboardingTest {
    @get:Rule val compose = createComposeRule()

    @Test fun introductionStepsStayInPlaceAndOnlyTheFinalActionCompletesSetup() {
        var saved = 0
        compose.setContent { SecureXTheme { SetupScreen({ saved++ }, {}) } }
        compose.onNodeWithText("What can you do?").assertExists()
        compose.onNodeWithText("Next").performClick()
        compose.onNodeWithText("Choose who can\naccess your data").assertExists()
        compose.onNodeWithText("Next").performClick()
        compose.onNodeWithText("Your data stays with you").assertExists()
        compose.runOnIdle { assertEquals(0, saved) }
        compose.onNodeWithText("Continue to home").performClick()
        compose.runOnIdle { assertEquals(1, saved) }
    }

    @Test fun skipAndContinueAreDisabledDuringSaveAndFailureAllowsRetry() {
        val state = mutableStateOf(OnboardingUiState(busy = true))
        var saves = 0
        compose.setContent { SecureXTheme { SetupScreen({ saves++ }, {}, state.value) } }
        compose.onNodeWithText("Skip").assertIsNotEnabled()
        compose.onNodeWithText("Next").assertIsNotEnabled()
        compose.runOnIdle { state.value = OnboardingUiState(failed = true) }
        compose.onNodeWithText("Could not save your choice. Try again.").assertExists()
        compose.onNodeWithText("Skip").performClick()
        compose.runOnIdle { assertEquals(1, saves) }
    }

    @Test fun largeTextKeepsIntroductionActionsReachable() {
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides
                    androidx.compose.ui.unit.Density(1f, 2f)
            ) { SecureXTheme { SetupScreen({}, {}) } }
        }
        compose.onNodeWithText("Next").performScrollTo().performClick()
        compose.onNodeWithText("Choose who can\naccess your data").assertExists()
    }

    @Test fun cameraRequestIsOptionalAndGrantedStateRemovesTheRequestAction() {
        val cameraGranted = mutableStateOf(false)
        var requests = 0
        compose.setContent {
            SecureXTheme {
                SetupScreen(
                    onContinue = {},
                    onBack = {},
                    cameraGranted = cameraGranted.value,
                    onAllowCamera = { requests++ }
                )
            }
        }
        compose.onNodeWithText("Next").performClick()
        compose.onNodeWithText("Allow camera for QR scanning").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, requests)
            cameraGranted.value = true
        }
        compose.onNodeWithText("QR camera access allowed").assertHasNoClickAction()
        compose.onNodeWithText("Next").performClick()
        compose.onNodeWithText("Your data stays with you").assertExists()
    }
}
