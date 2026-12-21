package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryHighlight
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScanScope
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.icon
import kotlinx.serialization.Serializable

@Serializable data object DeviceAssessmentDestination

fun NavGraphBuilder.deviceAssessmentScreen(
    assessmentOwner: () -> ViewModelStoreOwner,
    onBack: () -> Unit,
    onIssue: (String) -> Unit,
    onProtection: () -> Unit
) {
    composable<DeviceAssessmentDestination> {
        val model: SecurityHealthViewModel = hiltViewModel(assessmentOwner())
        val state by model.state.collectAsStateWithLifecycle()
        DeviceAssessmentScreen(state, onBack, model::refresh, model::reload, onIssue, onProtection)
    }
}

private enum class ScanRead(
    val title: Int,
    val description: Int,
    val icon: Int,
    vararg domains: SecurityDomain
) {
    SETTINGS(
        R.string.gallery_device_settings,
        R.string.gallery_scan_device_scope,
        SecureXIcons.DevicePhone,
        SecurityDomain.DEVICE_PROTECTION
    ),
    CONNECTION(
        R.string.gallery_device_connection,
        R.string.gallery_scan_connection_scope,
        SecureXIcons.Wifi,
        SecurityDomain.NETWORK
    ),
    APPS(
        R.string.gallery_device_apps,
        R.string.gallery_scan_apps_scope,
        SecureXIcons.Apps,
        SecurityDomain.PRIVACY,
        SecurityDomain.APPLICATION_TRUST
    );

    val ids = HealthCheckId.entries.filter { it.domain in domains }.toSet()
}

@Composable
internal fun DeviceAssessmentScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit,
    onProtection: () -> Unit,
    animateScan: Boolean = true
) {
    val snapshot = state.snapshot
    when {
        state.busy -> DeviceScanProgress(state, onBack, animateScan)

        state.loading || state.failed || snapshot == null -> {
            ResultPage(
                stringResource(R.string.gallery_device_scan),
                onBack
            ) {
                when {
                    state.loading -> SecureXWorkIndicator(
                        stringResource(HealthR.string.health_visual_loading),
                        SecureXIcons.Clock
                    )

                    state.failed -> {
                        ResultNotice(
                            Art.drawable.sx_art_error,
                            stringResource(state.failureMessageRes)
                        )
                        if (state.writeFailed) HealthScanScope()
                        snapshot?.let { SavedTime(it) }
                        SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
                    }

                    else -> {
                        SecureXScopeCaption(
                            SecureXIcons.Info,
                            stringResource(HealthR.string.verify_scope)
                        )
                        SecureXPrimaryButton(
                            stringResource(R.string.gallery_device_scan),
                            onRefresh
                        )
                    }
                }
            }
        }

        else -> DeviceScanResult(
            state.assessment ?: ProjectHealthActions()(snapshot),
            onBack,
            onIssue,
            onProtection
        )
    }
}

@Composable
private fun DeviceScanProgress(state: HealthUiState, onBack: () -> Unit, animateScan: Boolean) {
    val progress = state.progress
    val reads = ScanRead.entries
    val active = reads.indexOfFirst { group ->
        progress?.activeChecks.orEmpty().any {
            it in
                group.ids
        }
    }
    val completedChecks = progress?.completed.orEmpty()
    val finished = reads.filter { group -> completedChecks.map { it.id }.containsAll(group.ids) }
    val activeRead = reads.getOrNull(active)
    val saving = progress?.saving == true
    val glyph = when (activeRead) {
        ScanRead.SETTINGS -> Art.drawable.sx_solar_tuning
        ScanRead.CONNECTION -> Art.drawable.sx_solar_network_selected
        ScanRead.APPS -> SecureXIcons.Apps
        null -> if (saving) SecureXIcons.Database else SecureXIcons.Scan
    }
    ResultPage(stringResource(R.string.gallery_device_scan), onBack) {
        val colors = SecureXTheme.colors
        Column(
            Modifier.fillMaxWidth().padding(top = 14.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DeviceScanDial(
                active,
                finished.map { it.ordinal }.toSet(),
                glyph,
                moving = !saving && animateScan
            )
            Text(
                stringResource(
                    when {
                        saving -> R.string.gallery_scan_saving
                        activeRead != null -> activeRead.title
                        else -> R.string.gallery_scan_preparing
                    }
                ),
                modifier = Modifier.padding(top = 2.dp).progressSemantics(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    lineHeight = 30.sp
                ),
                textAlign = TextAlign.Center
            )
            if (active >= 0 && !saving) {
                Text(
                    stringResource(
                        R.string.gallery_scan_stage,
                        (active + 1).toString(),
                        reads.size.toString()
                    ),
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = colors.muted
                )
            }
        }
        Column(Modifier.padding(start = 3.dp, end = 3.dp, top = 19.dp)) {
            for (read in reads) {
                if (read.ordinal > 0) HorizontalDivider(color = colors.line)
                val busy = read == activeRead
                val tone = when {
                    busy -> R.string.gallery_scan_reading
                    read in finished -> readOutcome(completedChecks.filter { it.id in read.ids })
                    else -> R.string.gallery_scan_waiting
                }
                ScanReadRow(read, tone, highlighted = busy)
            }
        }
        Row(
            Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(SecureXIcons.Database),
                null,
                Modifier.size(21.dp),
                tint = colors.muted
            )
            Text(
                stringResource(R.string.gallery_scan_save_note),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.muted
            )
        }
    }
}

@Composable
private fun ScanReadRow(
    read: ScanRead,
    status: Int,
    highlighted: Boolean = false,
    inResult: Boolean = false
) {
    val colors = SecureXTheme.colors
    val pending = status == R.string.gallery_scan_waiting
    val limited =
        status == R.string.gallery_scan_partial || status == R.string.gallery_scan_unassessed
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = (if (inResult) 65 else 70).dp
        ).padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconColor = if (highlighted) {
            colors.amberText
        } else if (pending) {
            colors.muted
        } else {
            colors.ink
        }
        if (inResult) {
            Box(
                Modifier.size(
                    36.dp
                ).background(colors.line.copy(alpha = .5f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(read.icon), null, Modifier.size(22.dp), tint = iconColor)
            }
        } else {
            Icon(painterResource(read.icon), null, Modifier.size(22.dp), tint = iconColor)
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(if (inResult) 3.dp else 2.dp)
        ) {
            Text(
                stringResource(read.title),
                style = MaterialTheme.typography.titleSmall.copy(lineHeight = 22.sp),
                color = if (pending) colors.muted else colors.ink
            )
            val description = when {
                !inResult -> read.description
                read == ScanRead.SETTINGS -> R.string.gallery_result_settings_scope
                read == ScanRead.APPS -> R.string.gallery_result_apps_scope
                limited -> R.string.gallery_result_limited_scope
                else -> read.description
            }
            Text(
                stringResource(description),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.muted
            )
        }
        Text(
            stringResource(status),
            modifier = if (highlighted || inResult) {
                val background = when {
                    highlighted -> colors.galleryHighlight
                    limited -> colors.amberSoft
                    else -> colors.sky
                }
                Modifier.background(background, RoundedCornerShape(7.dp))
                    .padding(horizontal = 8.dp, vertical = if (highlighted) 6.dp else 5.dp)
            } else {
                Modifier
            },
            color = when {
                highlighted -> colors.ink
                inResult && limited -> colors.amberText
                inResult -> colors.blueText
                else -> colors.muted
            },
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (inResult) 11.sp else 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

private fun readOutcome(checks: List<HealthCheck>): Int = when {
    checks.isEmpty() -> R.string.gallery_scan_unassessed

    checks.any {
        it.availability != CapabilityAvailability.AVAILABLE ||
            it.observation == HealthObservation.UNKNOWN ||
            it.observation == HealthObservation.READ_ERROR
    } ->
        R.string.gallery_scan_partial

    else -> R.string.gallery_scan_read
}

@Composable
private fun DeviceScanResult(
    actions: HealthActions,
    onBack: () -> Unit,
    onIssue: (String) -> Unit,
    onProtection: () -> Unit
) {
    ResultPage(stringResource(R.string.gallery_scan_result), onBack) {
        DecisionOverview(actions, onIssue, scan = true)
        ResultReadings(actions)
        ResultFold(stringResource(R.string.gallery_scan_scope), SecureXIcons.Scan) {
            ScanRead.entries.forEach { read ->
                val status = when {
                    actions.readings.none { it.id in read.ids } -> R.string.gallery_scan_unassessed
                    read.ids.any { it in actions.unanswered } -> R.string.gallery_scan_partial
                    else -> R.string.gallery_scan_read
                }
                ScanReadRow(read, status, inResult = true)
            }
        }
        SecureXSecondaryButton(
            stringResource(R.string.gallery_device_protection),
            onProtection,
            icon = Art.drawable.sx_solar_device_selected
        )
    }
}

@Composable
internal fun DeviceProtectionGallery(
    state: HealthUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit
) {
    SavedResults(state, onBack, onRefresh, onRetry, onIssue, SecurityDomain.DEVICE_PROTECTION)
}

@Composable
private fun SavedTime(snapshot: HealthSnapshot) {
    Text(
        stringResource(
            HealthR.string.health_checked_at,
            "\u2066${secureXDateTime(snapshot.checkedAtMillis, short = true)}\u2069"
        ),
        style = MaterialTheme.typography.bodySmall,
        color = SecureXTheme.colors.muted
    )
}
