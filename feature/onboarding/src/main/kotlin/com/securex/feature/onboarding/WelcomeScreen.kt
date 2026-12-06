package com.securex.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun WelcomeScreen(
    onContinue: () -> Unit,
    onExploreSetup: () -> Unit,
    state: OnboardingUiState = OnboardingUiState()
) {
    val enabled = !state.busy && !state.completed
    val colors = SecureXTheme.colors
    OnboardingFrame(enabled = enabled, centerContent = true, footer = {
        ContinueToHome(state, onContinue, enabled)
        TextButton(onClick = onExploreSetup, enabled = enabled) {
            Text(
                stringResource(R.string.intro_explore_setup),
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) colors.ink else colors.muted
            )
        }
    }) {
        Text(
            stringResource(R.string.onboarding_fidelity_welcome_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 30.sp),
            color = colors.ink,
            modifier = Modifier.fillMaxWidth().semantics {
                heading()
            }
        )
        WelcomeArtwork()
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.intro_welcome_headline),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                color = colors.ink
            )
            Text(
                stringResource(R.string.onboarding_fidelity_welcome_body),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
    }
}
