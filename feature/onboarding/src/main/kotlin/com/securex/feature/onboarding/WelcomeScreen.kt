package com.securex.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXStepPair
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun WelcomeScreen(onNext: () -> Unit) {
    val colors = SecureXTheme.colors
    OnboardingFrame(enabled = true, centerContent = true, footer = {
        SecureXPrimaryButton(
            stringResource(R.string.consumer_next),
            onNext,
            containerColor = colors.gold,
            contentColor = colors.onGold
        )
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
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
            SecureXStepPair(stringResource(R.string.intro_step_first), second = false)
            Text(
                stringResource(R.string.intro_optional_next),
                style = MaterialTheme.typography.labelLarge,
                color = colors.ink
            )
        }
    }
}
