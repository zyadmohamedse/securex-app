package com.securex.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXWordmark
import com.securex.core.designsystem.theme.SecureXTheme

/** Introduction chrome: identity left, Skip opposite; no document-style page heading. */
@Composable
internal fun OnboardingFrame(
    step: Int,
    onSkip: (() -> Unit)?,
    enabled: Boolean,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val direction = LocalLayoutDirection.current
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxSize().background(
            colors.canvas
        ).windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                Modifier.fillMaxWidth().heightIn(
                    min = 76.dp
                ).padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecureXWordmark()
                Spacer(Modifier.weight(1f))
                if (onSkip != null) {
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        TextButton(onClick = onSkip, enabled = enabled) {
                            Text(
                                stringResource(R.string.consumer_skip),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (enabled) colors.ink else colors.muted
                            )
                        }
                    }
                }
            }
        }
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f)) {
            val compact =
                maxHeight < 600.dp ||
                    androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
            val controls = @Composable {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OnboardingProgress(step)
                    footer()
                }
            }
            if (compact) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        content = content
                    )
                    controls()
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.weight(
                            1f
                        ).verticalScroll(
                            rememberScrollState()
                        ).padding(horizontal = 20.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        content = content
                    )
                    controls()
                }
            }
        }
    }
}

@Composable
private fun OnboardingProgress(step: Int) {
    val colors = SecureXTheme.colors
    val progress = stringResource(R.string.consumer_step, step + 1, 4)
    Row(
        Modifier.semantics {
            contentDescription = progress
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(4) { index ->
            Box(
                Modifier.size(
                    if (index ==
                        step
                    ) {
                        24.dp
                    } else {
                        8.dp
                    },
                    8.dp
                ).background(
                    if (index ==
                        step
                    ) {
                        colors.garnetText
                    } else {
                        colors.line
                    },
                    CircleShape
                )
            )
        }
    }
}
