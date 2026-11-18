package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXQuickAction
import com.securex.core.designsystem.component.SecureXQuickActions
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthSummaryCard
import com.securex.core.ui.health.HealthUiState
import kotlinx.serialization.Serializable
/** Top-level route of the Home ("Health") tab. */
@Serializable
data object HomeDestination

fun NavGraphBuilder.homeScreen(
    onOpenSecurityScore: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenUrlScanner: () -> Unit,
    onOpenAwareness: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenActions: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDevice: () -> Unit
) {
    composable<HomeDestination> {
        val viewModel: HomeViewModel = hiltViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        HomeScreen(
            onOpenSecurityScore = onOpenSecurityScore,
            onOpenPermissions = onOpenPermissions,
            onOpenNetwork = onOpenNetwork,
            onOpenUrlScanner = onOpenUrlScanner,
            onOpenAwareness = onOpenAwareness,
            state = state,
            onRetry = viewModel::retry,
            onRefresh = viewModel::refresh,
            onOpenQrScanner = onOpenQrScanner,
            onOpenSmsScanner = onOpenSmsScanner,
            onOpenActions = onOpenActions,
            onOpenSettings = onOpenSettings,
            onOpenDevice = onOpenDevice
        )
    }
}

/**
 * Reads the latest saved assessment; opening Home never silently starts a check.
 */
@Composable
internal fun HomeScreen(
    onOpenSecurityScore: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenUrlScanner: () -> Unit,
    onOpenAwareness: () -> Unit,
    state: HealthUiState = HealthUiState(loading = false),
    onRetry: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onOpenSmsScanner: () -> Unit = {},
    onOpenActions: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenDevice: () -> Unit = {}
) {
    SecureXPage(stringResource(R.string.consumer_overview)) {
        DashboardScan(state, onRefresh)
        com.securex.core.ui.health.HealthCoverageStrip(state)
        if (state.failed) {
            SecureXPrimaryButton(stringResource(UiR.string.health_retry), onRetry)
        }
        DashboardHeading(
            stringResource(R.string.home_fidelity_areas),
            stringResource(R.string.home_fidelity_coverage)
        )
        DashboardAreas(state, onOpenDevice, onOpenPermissions, onOpenNetwork, onOpenUrlScanner)
        DashboardNextStep(state, onOpenDevice, onOpenNetwork, onOpenPermissions)
        com.securex.core.designsystem.component.SecureXNavRow(
            icon = SecureXIcons.Settings,
            title = stringResource(R.string.home_settings),
            onClick = onOpenSettings
        )
        DashboardHeading(stringResource(R.string.home_fidelity_tools))
        SecureXQuickActions(
            listOf(
                SecureXQuickAction(
                    SecureXIcons.Link,
                    stringResource(R.string.home_tool_link),
                    onOpenUrlScanner,
                    stringResource(R.string.home_fidelity_link_caption)
                ),
                SecureXQuickAction(
                    SecureXIcons.Qr,
                    stringResource(R.string.home_tool_qr),
                    onOpenQrScanner,
                    stringResource(R.string.home_fidelity_qr_caption)
                ),
                SecureXQuickAction(
                    SecureXIcons.Message,
                    stringResource(R.string.home_tool_message),
                    onOpenSmsScanner,
                    stringResource(R.string.home_fidelity_message_caption)
                )
            )
        )
        com.securex.core.designsystem.component.SecureXScopeCaption(
            SecureXIcons.Database,
            stringResource(R.string.home_fidelity_local)
        )
        com.securex.core.designsystem.component.SecureXScopeCaption(
            SecureXIcons.Info,
            stringResource(R.string.home_fidelity_partial)
        )
    }
}

@Preview(locale = "ar")
@Composable
private fun HomeScreenPreview() {
    SecureXTheme { HomeScreen({}, {}, {}, {}, {}) }
}
