package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScanButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthCheckList
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.HealthSummaryCard
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.reviewCount
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data class SecurityScoreDestination(val deviceProtectionOnly: Boolean = false)

fun NavController.navigateToSecurityScore() = navigate(SecurityScoreDestination())
fun NavController.navigateToDeviceProtection() =
    navigate(SecurityScoreDestination(deviceProtectionOnly = true))

fun NavGraphBuilder.securityScoreScreen(onBack: () -> Unit, onIssue: (String) -> Unit) {
    composable<SecurityScoreDestination> { entry ->
        val viewModel: SecurityHealthViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        SecurityScoreScreen(
            state,
            onBack,
            viewModel::refresh,
            viewModel::reload,
            onIssue,
            domain = if (entry.toRoute<SecurityScoreDestination>().deviceProtectionOnly) {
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
    domain: SecurityDomain? = null
) {
    if (domain == SecurityDomain.DEVICE_PROTECTION) {
        DeviceProtectionGallery(state, onBack, onRefresh, onRetry, onIssue)
        return
    }
    HealthScaffold(
        title = stringResource(HealthR.string.health_breakdown),
        onBack = onBack
    ) {
        com.securex.core.ui.health.HealthCoverageStrip(state, domain)
        SecureXNote(SecureXIcons.Info, stringResource(HealthR.string.health_storage))
        com.securex.core.designsystem.component.SecureXScanButton(
            stringResource(HealthR.string.health_refresh),
            onRefresh,
            enabled = !state.loading && !state.busy
        )
        if (state.failed) {
            SecureXPrimaryButton(
                stringResource(HealthR.string.health_retry),
                onRetry,
                enabled = !state.loading && !state.busy
            )
        }
        state.summary?.domains?.filter {
            domain == null || it.domain == domain
        }?.forEach { coverage ->
            SecureXNavRow(
                SecureXIcons.Shield,
                stringResource(coverage.domain.titleRes),
                supporting = if (coverage.total ==
                    0
                ) {
                    stringResource(HealthR.string.health_not_assessed)
                } else {
                    stringResource(
                        HealthR.string.health_domain_counts,
                        coverage.assessed,
                        coverage.total,
                        state.reviewCount(coverage.domain)
                    )
                }
            )
        }
        HealthCheckList(state, onIssue, domain = domain)
        SecureXSectionTitle(stringResource(HealthR.string.health_issues))
        state.snapshot?.issues?.filter { domain == null || it.domain == domain }?.forEach { issue ->
            issue.checkId?.let { checkId ->
                SecureXNavRow(
                    SecureXIcons.Alert,
                    stringResource(checkId.titleRes),
                    supporting = stringResource(HealthR.string.health_retained),
                    onClick = {
                        onIssue(issue.id)
                    }
                )
            }
        }
    }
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

/** App-wired inline projection for Device. Uses the same repository and policy as the focused view. */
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
    state.snapshot?.checks?.filter {
        it.id.domain != SecurityDomain.NETWORK &&
            it.id != com.securex.core.model.health.HealthCheckId.ANDROID_VERSION &&
            it.id != com.securex.core.model.health.HealthCheckId.PATCH_AGE &&
            it.id != com.securex.core.model.health.HealthCheckId.APP_INSTALL_SOURCE
    }?.forEach { check ->
        val issue = state.snapshot?.issues?.firstOrNull { it.checkId == check.id }
        com.securex.core.ui.health.HealthObservationRow(
            check,
            busy = state.busy,
            onIssue = issue?.let { { onIssue(it.id) } }
        )
    }
    // Retained findings stay actionable even if the latest read is missing or unknown.
    state.snapshot?.issues?.filter { it.domain != SecurityDomain.NETWORK }?.forEach { issue ->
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
fun DeviceRefreshControl(onDetails: () -> Unit, onAssessment: () -> Unit) {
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
        onProgress = onAssessment
    )
}

@Composable
fun DevicePermissionCaption() {
    val viewModel: SecurityHealthViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val observed = state.reviewCount(SecurityDomain.PRIVACY) > 0 ||
        state.reviewCount(SecurityDomain.APPLICATION_TRUST) > 0
    Text(
        stringResource(
            if (observed) {
                R.string.device_access_review_short
            } else {
                R.string.device_permission_examples
            }
        ),
        style = MaterialTheme.typography.bodySmall,
        color = SecureXTheme.colors.muted
    )
}

private val basicDeviceChecks = setOf(
    HealthCheckId.SECURE_LOCK,
    HealthCheckId.DEVELOPER_OPTIONS,
    HealthCheckId.USB_DEBUGGING
)

@Composable
internal fun DeviceAssessmentCard(
    state: HealthUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onDetails: (() -> Unit)? = null,
    onProgress: (() -> Unit)? = null
) {
    val colors = SecureXTheme.colors
    val snapshot = state.snapshot
    val review = state.reviewCount(SecurityDomain.DEVICE_PROTECTION) > 0
    val completed = snapshot != null && snapshot.policyVersion == state.summary?.policyVersion &&
        snapshot.checks.filter {
            it.outcome == CheckOutcome.PASS
        }.map { it.id }.containsAll(basicDeviceChecks)
    val displayResult = snapshot != null && !state.loading && !state.busy && !state.failed
    val screenLockMissing = snapshot?.checks.orEmpty().any {
        it.id == HealthCheckId.SECURE_LOCK && it.outcome == CheckOutcome.FAIL
    }
    val usbEnabled = snapshot?.checks.orEmpty().any {
        it.id == HealthCheckId.USB_DEBUGGING && it.outcome == CheckOutcome.WARNING
    }
    val cardColor = when {
        !displayResult -> colors.paper
        review -> colors.amberSoft
        completed -> colors.mint
        else -> colors.paper
    }
    SecureXCard(containerColor = cardColor, contentPadding = 12.dp) {
        if (state.busy || state.loading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = colors.blueText
                )
                Text(
                    stringResource(
                        if (state.busy) {
                            R.string.device_assessment_running
                        } else {
                            HealthR.string.health_visual_loading
                        }
                    ),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            if (state.busy && onProgress != null) {
                SecureXSecondaryButton(stringResource(R.string.gallery_device_scan), onProgress)
            }
            return@SecureXCard
        }
        if (displayResult) {
            val accent = when {
                review -> colors.amberText
                completed -> colors.mint
                else -> colors.blueText
            }
            val container = when {
                review -> colors.amberSoft
                completed -> colors.greenText
                else -> colors.sky
            }
            Box(
                Modifier.align(Alignment.CenterHorizontally).size(58.dp)
                    .background(container, CircleShape)
                    .then(if (review) Modifier.border(1.dp, accent, CircleShape) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(
                        when {
                            review -> SecureXIcons.Alert
                            completed -> SecureXIcons.Check
                            else -> SecureXIcons.Info
                        }
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = accent
                )
            }
            Text(
                stringResource(
                    when {
                        review && screenLockMissing -> R.string.device_assessment_lock_missing
                        review && usbEnabled -> R.string.device_assessment_usb_enabled
                        review -> R.string.device_assessment_review
                        completed -> R.string.device_assessment_clear
                        else -> R.string.device_assessment_partial
                    }
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = colors.ink
            )
            if ((completed && !review) || (review && (screenLockMissing || usbEnabled))) {
                Text(
                    stringResource(
                        when {
                            review && screenLockMissing -> R.string.device_assessment_lock_advice
                            review && usbEnabled -> R.string.device_usb_advice
                            else -> R.string.device_assessment_clear_scope
                        }
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    color = colors.muted
                )
            }
            Text(
                stringResource(
                    HealthR.string.health_checked_at,
                    "\u2066${secureXDateTime(
                        checkNotNull(snapshot).checkedAtMillis,
                        short = true
                    )}\u2069"
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        } else if (state.failed && snapshot == null) {
            SecureXNote(SecureXIcons.Alert, stringResource(state.failureMessageRes))
        } else {
            if (snapshot == null && !state.failed) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 96.dp)
                        .background(colors.amberSoft, SecureXShapes.control).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.gallery_device_scan),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Icon(
                            painterResource(SecureXIcons.DevicePhone),
                            null,
                            Modifier.size(58.dp),
                            tint = colors.ink
                        )
                        Icon(
                            painterResource(SecureXIcons.Scan),
                            null,
                            Modifier.size(
                                28.dp
                            ).background(colors.gold, SecureXShapes.control).padding(5.dp),
                            tint = colors.onGold
                        )
                    }
                }
            }
            HealthCoverageStrip(state, SecurityDomain.DEVICE_PROTECTION)
        }
        if (snapshot == null && !state.failed) {
            SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.device_assessment_scope))
        }
        if (state.failed) {
            SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
        } else if (displayResult && review && onDetails != null) {
            SecureXPrimaryButton(
                stringResource(
                    if (usbEnabled && !screenLockMissing) {
                        R.string.device_assessment_usb_action
                    } else {
                        R.string.device_assessment_details
                    }
                ),
                onDetails
            )
            TextButton(
                onClick = onRefresh,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.device_assessment_repeat))
            }
        } else if (displayResult) {
            SecureXSecondaryButton(stringResource(R.string.device_assessment_repeat), onRefresh)
        } else {
            SecureXPrimaryButton(stringResource(HealthR.string.health_refresh), onRefresh)
        }
        if (snapshot != null && onDetails != null && !(displayResult && review)) {
            TextButton(
                onClick = onDetails,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.device_assessment_details))
            }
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
    state.snapshot?.checks?.filter {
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
