package com.securex.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme

/** First screen on first launch (design: welcome.png). Always dark, like the brand's splash. */
@Composable
internal fun WelcomeScreen(onStart: () -> Unit) {
    val colors = SecureXTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.deep)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(SecureXSpacing.page),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SecureXSpacing.md),
    ) {
        Spacer(Modifier.size(SecureXSpacing.xxl))
        Box(
            modifier = Modifier
                .size(152.dp)
                .clip(SecureXShapes.hero)
                .background(colors.iconTile)
                .border(1.dp, colors.goldText.copy(alpha = 0.5f), SecureXShapes.hero),
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(SecureXIcons.BrandMark), contentDescription = null, modifier = Modifier.size(76.dp))
        }
        Spacer(Modifier.size(SecureXSpacing.sm))
        Text(
            text = stringResource(R.string.onboarding_brand),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onDeep,
        )
        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onDeep,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.welcome_body),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onDeepMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(SecureXSpacing.xxl))
        SecureXPrimaryButton(
            text = stringResource(R.string.welcome_start),
            onClick = onStart,
            containerColor = colors.gold,
            contentColor = colors.onGold,
        )
        Text(
            text = stringResource(R.string.welcome_footer),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onDeepMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(locale = "ar")
@Composable
private fun WelcomeScreenPreview() {
    SecureXTheme { WelcomeScreen {} }
}
