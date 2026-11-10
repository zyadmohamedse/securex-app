package com.securex.feature.onboarding
import androidx.compose.runtime.Composable

/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderOnboardingAudit(name: String) {
    if (name ==
        "welcome"
    ) {
        WelcomeScreen({}, onSkip = {})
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
