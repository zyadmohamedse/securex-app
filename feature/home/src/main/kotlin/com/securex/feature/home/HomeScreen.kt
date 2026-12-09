package com.securex.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXQuickAction
import com.securex.core.designsystem.component.SecureXQuickActions
import com.securex.core.designsystem.icon.SecureXIcons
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
    SecureXPage(
        title = stringResource(R.string.home_tab),
        itemSpacing = 18.dp,
        showWordmark = true,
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
            onOpenNetwork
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

@Preview(locale = "ar")
@Composable
private fun HomeScreenPreview() {
    SecureXTheme { HomeScreen() }
}
