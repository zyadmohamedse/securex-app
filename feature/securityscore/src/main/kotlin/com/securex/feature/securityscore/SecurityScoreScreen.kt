package com.securex.feature.securityscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.checkStatus
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data class SecurityScoreDestination(val deviceProtectionOnly: Boolean = false)

fun NavController.navigateToSecurityScore() = navigate(SecurityScoreDestination())
fun NavController.navigateToDeviceProtection() =
    navigate(SecurityScoreDestination(deviceProtectionOnly = true))

fun NavGraphBuilder.securityScoreScreen(
    onBack: () -> Unit,
    onIssue: (String, HealthPresentationCategory?) -> Unit,
    onManualCheck: (ManualCheck) -> Boolean,
    reviewTools: @Composable () -> Unit
) {
    composable<SecurityScoreDestination> { entry ->
        val viewModel: SecurityHealthViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val protection = entry.toRoute<SecurityScoreDestination>().deviceProtectionOnly
        SecurityScoreScreen(
            state,
            onBack,
            viewModel::refresh,
            viewModel::reload,
            { onIssue(it, if (protection) HealthPresentationCategory.DEVICE else null) },
            reviewTools = reviewTools,
            onManualCheck = onManualCheck,
            domain = if (protection) {
                SecurityDomain.DEVICE_PROTECTION
            } else {
                null
            }
        )
    }
}

/** Coverage and findings stay visible alongside the explicit assessment action. */
@Composable
internal fun SecurityScoreScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit,
    domain: SecurityDomain? = null,
    onManualCheck: ((ManualCheck) -> Boolean)? = null,
    reviewTools: @Composable () -> Unit = {}
) {
    if (domain == SecurityDomain.DEVICE_PROTECTION) {
        DeviceProtectionGallery(state, onBack, onRefresh, onRetry, onIssue)
        return
    }
    SavedResults(state, onBack, onRefresh, onRetry, onIssue, domain, reviewTools, onManualCheck)
}

@Composable
internal fun DeveloperSettingsActions(onAction: (HealthAction) -> Unit) {
    SecureXPrimaryButton(
        stringResource(R.string.device_usb_open),
        { onAction(HealthAction.DEVELOPER_SETTINGS) },
        icon = SecureXIcons.External
    )
    TextButton(onClick = { onAction(HealthAction.SYSTEM_SETTINGS) }) {
        Text(stringResource(R.string.device_usb_phone_settings))
    }
}

/** Inline Device uses the same repository and policy as the focused view. */
@Composable
fun DeviceProtectionPanel(onIssue: (String) -> Unit) {
    val viewModel: SecurityHealthViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    DeviceProtectionContent(state, onIssue)
}

@Composable
fun DeviceProtectionContent(state: HealthUiState, onIssue: (String) -> Unit) {
    if (state.snapshot == null && !state.loading && !state.busy && !state.failed) {
        SecureXScopeCaption(SecureXIcons.Info, stringResource(HealthR.string.health_not_assessed))
    }
    state.assessment?.readings?.filter {
        it.id.domain != SecurityDomain.NETWORK &&
            it.id != com.securex.core.model.health.HealthCheckId.ANDROID_VERSION &&
            it.id != com.securex.core.model.health.HealthCheckId.PATCH_AGE &&
            it.id != com.securex.core.model.health.HealthCheckId.APP_INSTALL_SOURCE
    }?.forEach { check ->
        val issue = state.assessment?.issues?.firstOrNull { it.checkId == check.id }
        com.securex.core.ui.health.HealthObservationRow(
            check,
            busy = state.busy,
            onIssue = issue?.let { { onIssue(it.id) } }
        )
    }
    // Retained findings stay actionable even if the latest read is missing or unknown.
    state.assessment?.previous?.filter {
        it.issue.domain != SecurityDomain.NETWORK
    }?.forEach { item ->
        val issue = item.issue
        issue.checkId?.let { id ->
            SecureXNavRow(
                SecureXIcons.Alert,
                stringResource(id.titleRes),
                supporting = stringResource(HealthR.string.health_retained),
                tone = com.securex.core.designsystem.component.Tone.REVIEW,
                onClick = { onIssue(issue.id) }
            )
        }
    }
}

/** Visible even while every Device category is collapsed. */
@Composable
fun DeviceRefreshControl(
    onDetails: () -> Unit,
    onIssue: (String) -> Unit,
    onAssessment: () -> Unit
) {
    val viewModel: SecurityHealthViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    DeviceAssessmentCard(
        state,
        onRefresh = {
            viewModel.refresh()
            onAssessment()
        },
        onRetry = viewModel::reload,
        onDetails = onDetails,
        onIssue = onIssue,
        onProgress = onAssessment
    )
}

@Composable
fun DevicePermissionCaption(): String = stringResource(R.string.device_permission_examples)

@Composable
internal fun DeviceAssessmentCard(
    state: HealthUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onDetails: (() -> Unit)? = null,
    onProgress: (() -> Unit)? = null,
    onIssue: ((String) -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.loading || state.busy) {
            SecureXWorkIndicator(
                stringResource(
                    if (state.busy) {
                        R.string.device_assessment_running
                    } else {
                        HealthR.string.health_visual_loading
                    }
                )
            )
            if (state.busy && onProgress != null) {
                SecureXSecondaryButton(stringResource(R.string.gallery_device_scan), onProgress)
            }
        } else {
            DeviceReading(state, onDetails, onIssue, onRefresh, onRetry)
        }
    }
}

@Composable
fun DeviceFactsPanel() {
    val viewModel: SecurityHealthViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.snapshot == null) {
        com.securex.core.designsystem.component.SecureXScopeCaption(
            SecureXIcons.Info,
            stringResource(HealthR.string.health_not_assessed)
        )
    }
    state.assessment?.readings?.filter {
        it.id == com.securex.core.model.health.HealthCheckId.ANDROID_VERSION ||
            it.id == com.securex.core.model.health.HealthCheckId.PATCH_AGE
    }?.forEach { check ->
        SecureXNavRow(
            SecureXIcons.DevicePhone,
            stringResource(check.id.titleRes),
            supporting = com.securex.core.ui.health.checkStatus(check)
        )
    }
}
