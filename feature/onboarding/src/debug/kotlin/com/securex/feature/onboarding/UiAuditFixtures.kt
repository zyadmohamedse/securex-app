package com.securex.feature.onboarding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderOnboardingAudit(name: String, onFinished: () -> Unit = {}) {
    if (name == "setup-flow") {
        var exploring by remember { mutableStateOf(false) }
        if (exploring) {
            SetupScreen(onContinue = onFinished, onBack = { exploring = false })
        } else {
            WelcomeScreen(onContinue = onFinished, onExploreSetup = { exploring = true })
        }
    } else if (name == "welcome") {
        WelcomeScreen(onContinue = {}, onExploreSetup = {})
    } else {
        SetupScreen(
            {},
            {},
            OnboardingUiState(
                failed =
                    name == "setup-error",
                busy = name == "setup-busy"
            )
        )
    }
}
