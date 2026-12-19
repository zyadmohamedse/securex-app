package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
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
    onOpenDevice: () -> Unit,
    onOpenContent: () -> Unit,
    onOpenApk: () -> Unit,
    onOpenTimeline: () -> Unit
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
            onOpenDevice = onOpenDevice,
            onOpenContent = onOpenContent,
            onOpenApk = onOpenApk,
            onOpenTimeline = onOpenTimeline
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
    onOpenDevice: () -> Unit = {},
    onOpenContent: () -> Unit = {},
    onOpenApk: () -> Unit = {},
    onOpenTimeline: () -> Unit = {}
) {
    val assessment = state.homeAssessment()
    val scroll = rememberScrollState()
    // A scan started below the fold must surface its progress and outcome.
    LaunchedEffect(state.busy, state.failed) {
        if (state.busy || state.failed) scroll.scrollTo(0)
    }
    Column(
        Modifier.fillMaxSize().background(
            SecureXTheme.colors.canvas
        ).statusBarsPadding().verticalScroll(scroll)
    ) {
        HomeLead(state, assessment, onRefresh, onRetry, onOpenFinding, onOpenSecurityScore)
        Column(
            Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HomeEvidence(state, assessment, onOpenFinding, onOpenSecurityScore)
            HomeQuickChecks(
                onOpenContent,
                onOpenUrlScanner,
                onOpenQrScanner,
                onOpenSmsScanner,
                onOpenApk
            )
            if (state.snapshot != null) HomeChanges(onOpenTimeline)
            if (assessment.finding != null) {
                HomeRecheck(onRefresh)
            }
            HomeSupportingLinks(onOpenAwareness, onOpenPermissions, onOpenDevice, onOpenNetwork)
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun HomeScreenPreview() {
    SecureXTheme { HomeScreen() }
}
