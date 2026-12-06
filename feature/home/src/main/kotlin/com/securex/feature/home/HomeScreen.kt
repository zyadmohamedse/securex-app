package com.securex.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.LocalSecureXWorkspaceHeader
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXQuickAction
import com.securex.core.designsystem.component.SecureXQuickActions
import com.securex.core.designsystem.component.SecureXWordmark
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.health.HealthUiState
import kotlinx.serialization.Serializable

@Serializable
data object HomeDestination

fun NavGraphBuilder.homeScreen(
    onOpenSecurityScore: () -> Unit,
    onOpenFinding: (String) -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenUrlScanner: () -> Unit,
    onOpenAwareness: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenDevice: () -> Unit
) {
    composable<HomeDestination> {
        val viewModel: HomeViewModel = hiltViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        HomeScreen(
            state = state,
            onRetry = viewModel::retry,
            onRefresh = viewModel::refresh,
            onOpenSecurityScore = onOpenSecurityScore,
            onOpenFinding = onOpenFinding,
            onOpenPermissions = onOpenPermissions,
            onOpenNetwork = onOpenNetwork,
            onOpenUrlScanner = onOpenUrlScanner,
            onOpenAwareness = onOpenAwareness,
            onOpenQrScanner = onOpenQrScanner,
            onOpenSmsScanner = onOpenSmsScanner,
            onOpenDevice = onOpenDevice
        )
    }
}

/** Reads the saved assessment. Opening Home never starts a check. */
@Composable
internal fun HomeScreen(
    state: HealthUiState = HealthUiState(loading = false),
    onRetry: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onOpenSecurityScore: () -> Unit = {},
    onOpenFinding: (String) -> Unit = {},
    onOpenPermissions: () -> Unit = {},
    onOpenNetwork: () -> Unit = {},
    onOpenUrlScanner: () -> Unit = {},
    onOpenAwareness: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onOpenSmsScanner: () -> Unit = {},
    onOpenDevice: () -> Unit = {}
) {
    val assessment =
        remember(state.snapshot, state.summary, state.loading, state.busy, state.failed) {
            state.homeAssessment()
        }
    val colors = SecureXTheme.colors
    val readingNeedsAttention = assessment.finding != null || state.failed
    CompositionLocalProvider(
        LocalSecureXWorkspaceHeader provides { HomeHeader(readingNeedsAttention) }
    ) {
        SecureXPage(
            title = stringResource(R.string.home_tab),
            itemSpacing = 18.dp,
            horizontalPadding = HomeGutter,
            containerColor = colors.homeCanvas
        ) {
            HomeLead(
                state,
                assessment,
                onRefresh,
                onRetry,
                onOpenFinding,
                onOpenDevice,
                onOpenNetwork,
                onOpenSecurityScore
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HomeQuickChecksHeading()
                SecureXQuickActions(
                    listOf(
                        SecureXQuickAction(
                            SecureXIcons.Link,
                            stringResource(R.string.home_tool_link),
                            onOpenUrlScanner,
                            artwork = { HomeQuickMark(QuickMark.LINK) }
                        ),
                        SecureXQuickAction(
                            SecureXIcons.Qr,
                            stringResource(R.string.home_tool_qr),
                            onOpenQrScanner,
                            artwork = { HomeQuickMark(QuickMark.QR) }
                        ),
                        SecureXQuickAction(
                            SecureXIcons.Message,
                            stringResource(R.string.home_tool_message),
                            onOpenSmsScanner,
                            artwork = { HomeQuickMark(QuickMark.MESSAGE) }
                        )
                    ),
                    iconContainerColor = colors.homeIconTile
                )
            }
            HomeSupportingLinks(
                hasAssessment = state.snapshot != null,
                onGuide = onOpenAwareness,
                onAppAccess = onOpenPermissions,
                onAssessment = onOpenSecurityScore
            )
        }
    }
}

@Composable
private fun HomeHeader(needsAttention: Boolean) {
    val colors = SecureXTheme.colors
    val wordmarkSurface = lerp(colors.homeCanvas, colors.homeIconTile, 0.75f)
    val direction = LocalLayoutDirection.current
    val largeText = LocalDensity.current.fontScale > 1.3f
    val title: @Composable (Modifier) -> Unit = { modifier ->
        Text(
            stringResource(R.string.home_tab),
            modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 19.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = colors.ink,
            textAlign = TextAlign.Start
        )
    }
    BoxWithConstraints(
        Modifier.fillMaxWidth().drawBehind {
            val slope = minOf(size.width * 0.56f, 240.dp.toPx())
            val lowerEdge = slope * 0.62f
            val washHeight = size.height - 9.dp.toPx()
            val wash = Path().apply {
                moveTo(0f, 0f)
                lineTo(slope, 0f)
                cubicTo(
                    slope * 0.78f,
                    washHeight * 0.46f,
                    slope * 0.79f,
                    washHeight,
                    lowerEdge,
                    washHeight
                )
                lineTo(0f, washHeight)
                close()
            }
            drawPath(wash, wordmarkSurface)
        }.windowInsetsPadding(WindowInsets.statusBars)
            .absolutePadding(left = 17.dp, right = 21.dp, top = 5.dp, bottom = 17.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            if (maxWidth < 266.dp || largeText) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    HomeBrand(needsAttention)
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        title(Modifier.fillMaxWidth())
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeBrand(needsAttention)
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        title(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBrand(needsAttention: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HomeSummaryShield(needsAttention, iconSize = 29.dp)
        SecureXWordmark(Modifier.size(width = 92.dp, height = 28.dp))
    }
}

@Preview(locale = "ar")
@Composable
private fun HomeScreenPreview() {
    SecureXTheme { HomeScreen() }
}
