package com.securex.feature.permissioninspector

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.ui.FeaturePlaceholderScreen
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data object PermissionInspectorDestination

fun NavController.navigateToPermissionInspector() = navigate(PermissionInspectorDestination)

fun NavGraphBuilder.permissionInspectorScreen(onBack: () -> Unit) {
    composable<PermissionInspectorDestination> { PermissionInspectorScreen(onBack = onBack) }
}

/** Placeholder until roadmap phase 7. Shows what the feature will do, nothing fake. */
@Composable
internal fun PermissionInspectorScreen(onBack: () -> Unit) {
    FeaturePlaceholderScreen(
        eyebrow = stringResource(R.string.permissioninspector_eyebrow),
        title = stringResource(R.string.permissioninspector_title),
        subtitle = stringResource(R.string.permissioninspector_subtitle),
        plannedDescription = stringResource(R.string.permissioninspector_planned),
        plannedPhase = 7,
        onBack = onBack,
    )
}
