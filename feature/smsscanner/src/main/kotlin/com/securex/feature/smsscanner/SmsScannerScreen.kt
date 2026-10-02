package com.securex.feature.smsscanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.ui.FeaturePlaceholderScreen
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data object SmsScannerDestination

fun NavController.navigateToSmsScanner() = navigate(SmsScannerDestination)

fun NavGraphBuilder.smsScannerScreen(onBack: () -> Unit) {
    composable<SmsScannerDestination> { SmsScannerScreen(onBack = onBack) }
}

/** Placeholder until roadmap phase 4. Shows what the feature will do, nothing fake. */
@Composable
internal fun SmsScannerScreen(onBack: () -> Unit) {
    FeaturePlaceholderScreen(
        eyebrow = stringResource(R.string.smsscanner_eyebrow),
        title = stringResource(R.string.smsscanner_title),
        subtitle = stringResource(R.string.smsscanner_subtitle),
        plannedDescription = stringResource(R.string.smsscanner_planned),
        plannedPhase = 4,
        onBack = onBack,
    )
}
