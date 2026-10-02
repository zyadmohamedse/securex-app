package com.securex.feature.securityscore

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.ui.FeaturePlaceholderScreen
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data object SecurityScoreDestination

fun NavController.navigateToSecurityScore() = navigate(SecurityScoreDestination)

fun NavGraphBuilder.securityScoreScreen(onBack: () -> Unit) {
    composable<SecurityScoreDestination> { SecurityScoreScreen(onBack = onBack) }
}

/** Placeholder until roadmap phase 5. Shows what the feature will do, nothing fake. */
@Composable
internal fun SecurityScoreScreen(onBack: () -> Unit) {
    FeaturePlaceholderScreen(
        eyebrow = stringResource(R.string.securityscore_eyebrow),
        title = stringResource(R.string.securityscore_title),
        subtitle = stringResource(R.string.securityscore_subtitle),
        plannedDescription = stringResource(R.string.securityscore_planned),
        plannedPhase = 5,
        onBack = onBack,
    )
}
