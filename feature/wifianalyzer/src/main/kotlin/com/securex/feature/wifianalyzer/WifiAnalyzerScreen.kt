package com.securex.feature.wifianalyzer

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.ui.FeaturePlaceholderScreen
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data object WifiAnalyzerDestination

fun NavController.navigateToWifiAnalyzer() = navigate(WifiAnalyzerDestination)

fun NavGraphBuilder.wifiAnalyzerScreen(onBack: () -> Unit) {
    composable<WifiAnalyzerDestination> { WifiAnalyzerScreen(onBack = onBack) }
}

/** Placeholder until roadmap phase 6. Shows what the feature will do, nothing fake. */
@Composable
internal fun WifiAnalyzerScreen(onBack: () -> Unit) {
    FeaturePlaceholderScreen(
        eyebrow = stringResource(R.string.wifianalyzer_eyebrow),
        title = stringResource(R.string.wifianalyzer_title),
        subtitle = stringResource(R.string.wifianalyzer_subtitle),
        plannedDescription = stringResource(R.string.wifianalyzer_planned),
        plannedPhase = 6,
        onBack = onBack,
    )
}
