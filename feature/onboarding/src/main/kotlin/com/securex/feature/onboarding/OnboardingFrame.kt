package com.securex.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun OnboardingFrame(
    enabled: Boolean,
    onBack: (() -> Unit)? = null,
    centerContent: Boolean = false,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = SecureXTheme.colors
    val scroll = rememberScrollState()
    Column(
        Modifier.fillMaxSize().background(
            colors.canvas
        ).windowInsetsPadding(WindowInsets.statusBars)
    ) {
        if (onBack != null) {
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                IconButton(onClick = onBack, enabled = enabled) {
                    Icon(
                        painterResource(SecureXIcons.ArrowBack),
                        stringResource(R.string.consumer_previous)
                    )
                }
            }
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            val compact = maxHeight < 600.dp || LocalDensity.current.fontScale > 1.3f
            val controls = @Composable {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    footer()
                }
            }
            if (compact) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(scroll),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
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
                        ).verticalScroll(scroll).padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(
                            16.dp,
                            if (centerContent) Alignment.CenterVertically else Alignment.Top
                        ),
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
internal fun ContinueToHome(state: OnboardingUiState, onClick: () -> Unit, enabled: Boolean) {
    if (state.failed) SecureXNote(SecureXIcons.Alert, stringResource(R.string.consumer_save_failed))
    if (state.busy) SecureXWorkIndicator(stringResource(R.string.consumer_saving))
    val colors = SecureXTheme.colors
    SecureXPrimaryButton(
        stringResource(R.string.setup_continue),
        onClick,
        enabled = enabled,
        containerColor = colors.gold,
        contentColor = colors.onGold
    )
}
