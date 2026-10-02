package com.securex.feature.awareness

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.ui.FeaturePlaceholderScreen
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data object AwarenessDestination

fun NavController.navigateToAwareness() = navigate(AwarenessDestination)

fun NavGraphBuilder.awarenessScreen(onBack: () -> Unit) {
    composable<AwarenessDestination> { AwarenessScreen(onBack = onBack) }
}

/** Placeholder until roadmap phase 8. Shows what the feature will do, nothing fake. */
@Composable
internal fun AwarenessScreen(onBack: () -> Unit) {
    FeaturePlaceholderScreen(
        eyebrow = stringResource(R.string.awareness_eyebrow),
        title = stringResource(R.string.awareness_title),
        subtitle = stringResource(R.string.awareness_subtitle),
        plannedDescription = stringResource(R.string.awareness_planned),
        plannedPhase = 8,
        onBack = onBack,
    )
}
