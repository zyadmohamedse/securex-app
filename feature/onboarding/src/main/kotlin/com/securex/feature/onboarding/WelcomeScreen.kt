package com.securex.feature.onboarding

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun WelcomeScreen(
    onStart: () -> Unit,
    onSkip: (() -> Unit)? = null,
    state: OnboardingUiState = OnboardingUiState()
) {
    OnboardingFrame(0, onSkip, !state.busy && !state.completed, footer = {
        if (state.failed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(R.string.consumer_save_failed)
            )
        }
        SecureXPrimaryButton(
            stringResource(R.string.welcome_start),
            onStart,
            enabled =
                !state.busy && !state.completed
        )
        Text(
            stringResource(R.string.welcome_footer),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted,
            textAlign = TextAlign.Center
        )
    }) {
        OnboardingArtwork(R.drawable.consumer_welcome)
        Text(
            stringResource(R.string.onboarding_fidelity_welcome_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
            color = SecureXTheme.colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
            }
        )
        Text(
            stringResource(R.string.onboarding_fidelity_welcome_body),
            style = MaterialTheme.typography.bodyMedium,
            color = SecureXTheme.colors.muted,
            textAlign = TextAlign.Center
        )
    }
}
