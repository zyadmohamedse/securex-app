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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryGoldLine
import com.securex.core.designsystem.theme.galleryHighlight
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthObservationRow
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.icon
import com.securex.core.ui.health.titleRes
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
            SecureXGalleryPage(
                stringResource(R.string.gallery_device_scan),
                onBack,
                separateBackRow = true
            ) {
                when {
                    state.loading -> SecureXScopeCaption(
                        SecureXIcons.Clock,
                        stringResource(HealthR.string.health_visual_loading)
                    )

                    state.failed -> {
                        SecureXNote(SecureXIcons.Alert, stringResource(state.failureMessageRes))
                        snapshot?.let { SavedTime(it) }
                        SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
                    }

                    else -> {
                        SecureXScopeCaption(
                            SecureXIcons.Info,
                            stringResource(HealthR.string.health_not_assessed)
                        )
                        SecureXPrimaryButton(
                            stringResource(R.string.gallery_device_scan),
                            onRefresh
                        )
                    }
                }
            }
        }

        else -> DeviceScanResult(snapshot, onBack, onIssue, onProtection)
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
        ScanRead.SETTINGS -> SecureXIcons.SettingsGear
        ScanRead.CONNECTION -> SecureXIcons.Wifi
        ScanRead.APPS -> SecureXIcons.Apps
        null -> if (saving) SecureXIcons.Database else SecureXIcons.Scan
    }
    SecureXGalleryPage(
        stringResource(R.string.gallery_device_scan),
        onBack,
        separateBackRow = true
    ) {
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
                moving =
                    !saving && animateScan
            )
            Text(
                stringResource(
                    when {
                        saving -> R.string.gallery_scan_saving
                        activeRead != null -> activeRead.title
                        else -> R.string.gallery_scan_preparing
                    }
                ),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.headlineMedium.copy(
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
    snapshot: HealthSnapshot,
    onBack: () -> Unit,
    onIssue: (String) -> Unit,
    onProtection: () -> Unit
) {
    val openFindings = snapshot.issues.filter { it.status == IssueStatus.OPEN }
    val finding = openFindings
        .sortedWith(
            compareByDescending<com.securex.core.model.health.SecurityIssue> {
                it.severity.ordinal
            }
                .thenByDescending { it.observedAtMillis }
        ).firstOrNull()
    val partial = ScanRead.entries.any { group ->
        val available = snapshot.checks.filter { it.id in group.ids }
        !available.map { it.id }.containsAll(group.ids) ||
            readOutcome(available) != R.string.gallery_scan_read
    }
    val needsReview = finding != null
    SecureXGalleryPage(
        stringResource(R.string.gallery_scan_result),
        onBack,
        separateBackRow = true,
        footer = {
            val colors = SecureXTheme.colors
            Column(Modifier.padding(horizontal = 18.dp, vertical = 11.dp)) {
                SecureXPrimaryButton(
                    stringResource(
                        if (needsReview) {
                            R.string.gallery_review_finding
                        } else {
                            R.string.gallery_device_protection
                        }
                    ),
                    { if (finding != null) onIssue(finding.id) else onProtection() },
                    containerColor = colors.gold,
                    contentColor = colors.onGold,
                    icon = SecureXIcons.ChevronForward
                )
            }
        }
    ) {
        val colors = SecureXTheme.colors
        Column(
            Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(74.dp).background(
                    if (needsReview) {
                        colors.amberSoft
                    } else if (partial) {
                        colors.sky
                    } else {
                        colors.mint
                    },
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(
                        if (needsReview) {
                            SecureXIcons.Alert
                        } else if (partial) {
                            SecureXIcons.Info
                        } else {
                            SecureXIcons.Check
                        }
                    ),
                    null,
                    Modifier.size(36.dp),
                    tint = if (needsReview) {
                        colors.amberText
                    } else if (partial) {
                        colors.blueText
                    } else {
                        colors.greenText
                    }
                )
            }
            Text(
                stringResource(
                    if (openFindings.size == 1) {
                        R.string.gallery_one_finding
                    } else if (needsReview) {
                        R.string.device_assessment_review
                    } else if (partial) {
                        R.string.device_assessment_partial
                    } else {
                        R.string.gallery_scan_no_findings
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            SavedTime(snapshot)
        }
        finding?.checkId?.let { id ->
            val usbEnabled = id == HealthCheckId.USB_DEBUGGING &&
                snapshot.checks.any { it.id == id && it.observation == HealthObservation.ENABLED }
            SecureXNavRow(
                if (id == HealthCheckId.USB_DEBUGGING) R.drawable.device_ic_usb else id.icon,
                stringResource(if (usbEnabled) R.string.gallery_usb_enabled else id.titleRes),
                supporting = stringResource(id.domain.titleRes),
                tone = if (finding.severity <= Severity.LOW) Tone.CAUTION else Tone.REVIEW,
                onClick = { onIssue(finding.id) }
            )
        }
        Box(Modifier.padding(top = 11.dp)) {
            SecureXSectionTitle(stringResource(R.string.gallery_scan_scope))
        }
        SecureXCard(contentPadding = 0.dp) {
            Column(Modifier.padding(horizontal = 12.dp)) {
                listOf(ScanRead.SETTINGS, ScanRead.APPS, ScanRead.CONNECTION).forEachIndexed {
                        index,
                        read
                    ->
                    if (index > 0) HorizontalDivider(color = colors.line)
                    val checks = snapshot.checks.filter { it.id in read.ids }
                    val status = if (!checks.map { it.id }.containsAll(read.ids) &&
                        checks.isNotEmpty()
                    ) {
                        R.string.gallery_scan_partial
                    } else {
                        readOutcome(checks)
                    }
                    ScanReadRow(read, status, inResult = true)
                }
            }
        }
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
    val snapshot = state.snapshot
    val finding = snapshot?.issues?.firstOrNull {
        it.domain == SecurityDomain.DEVICE_PROTECTION && it.status == IssueStatus.OPEN
    }
    SecureXGalleryPage(
        stringResource(R.string.gallery_device_protection),
        onBack,
        separateBackRow = true,
        footer = if (finding != null && !state.busy) {
            {
                val colors = SecureXTheme.colors
                Column(Modifier.padding(horizontal = 18.dp, vertical = 11.dp)) {
                    SecureXPrimaryButton(
                        stringResource(
                            if (finding.checkId ==
                                HealthCheckId.USB_DEBUGGING
                            ) {
                                R.string.gallery_usb_review
                            } else {
                                R.string.gallery_review_finding
                            }
                        ),
                        { onIssue(finding.id) },
                        containerColor = colors.gold,
                        contentColor = colors.onGold,
                        icon = SecureXIcons.ChevronForward
                    )
                }
            }
        } else {
            null
        }
    ) {
        val colors = SecureXTheme.colors
        SecureXCard(
            modifier = Modifier.padding(top = 8.dp).border(
                1.dp,
                colors.galleryGoldLine,
                SecureXShapes.card
            ),
            containerColor = colors.galleryHighlight
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 96.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        stringResource(R.string.gallery_device_settings),
                        style = MaterialTheme.typography.titleLarge
                    )
                    snapshot?.let { SavedTime(it) }
                }
                Box(
                    Modifier.size(101.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(79.dp).background(colors.gold.copy(alpha = .30f), CircleShape)
                    )
                    Box(
                        Modifier.size(
                            42.dp,
                            76.dp
                        ).border(2.dp, colors.ink, RoundedCornerShape(8.dp))
                            .background(colors.paper, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier.align(Alignment.TopCenter).padding(top = 7.dp)
                                .size(14.dp, 1.dp).background(colors.muted, CircleShape)
                        )
                        Icon(
                            painterResource(SecureXIcons.Scan),
                            null,
                            Modifier.size(22.dp),
                            tint = colors.ink
                        )
                        Box(
                            Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp)
                                .size(8.dp, 1.dp).background(colors.muted, CircleShape)
                        )
                    }
                    Box(
                        Modifier.align(
                            Alignment.BottomCenter
                        ).padding(end = 48.dp, bottom = 10.dp).size(32.dp)
                            .border(2.dp, colors.ink, RoundedCornerShape(8.dp))
                            .background(colors.gold, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(SecureXIcons.Scan),
                            null,
                            Modifier.size(18.dp),
                            tint = colors.onGold
                        )
                    }
                }
            }
        }
        if (state.failed) {
            SecureXNote(SecureXIcons.Alert, stringResource(state.failureMessageRes))
            SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
        }
        val checks = snapshot?.checks.orEmpty().filter {
            it.id.domain ==
                SecurityDomain.DEVICE_PROTECTION
        }
        if (checks.isEmpty()) {
            SecureXScopeCaption(
                SecureXIcons.Info,
                stringResource(
                    if (state.loading) {
                        HealthR.string.health_visual_loading
                    } else {
                        HealthR.string.health_not_assessed
                    }
                )
            )
            if (!state.failed) {
                SecureXPrimaryButton(
                    stringResource(R.string.gallery_device_scan),
                    onRefresh,
                    enabled =
                        !state.loading && !state.busy
                )
            }
        } else {
            val system = setOf(HealthCheckId.ANDROID_VERSION, HealthCheckId.PATCH_AGE)
            Box(Modifier.padding(top = 7.dp)) {
                SecureXSectionTitle(stringResource(R.string.gallery_scan_observed))
            }
            SecureXCard(contentPadding = 0.dp, itemSpacing = 0.dp) {
                val readings = listOf(
                    HealthCheckId.SECURE_LOCK,
                    HealthCheckId.USB_DEBUGGING,
                    HealthCheckId.DEVELOPER_OPTIONS
                )
                readings.mapNotNull { id ->
                    checks.find { it.id == id }
                }.forEachIndexed { index, check ->
                    if (index > 0) HorizontalDivider(color = colors.line)
                    val issue = snapshot?.issues?.firstOrNull { it.checkId == check.id }
                    val icon = when (check.id) {
                        HealthCheckId.USB_DEBUGGING -> R.drawable.device_ic_usb
                        HealthCheckId.DEVELOPER_OPTIONS -> SecureXIcons.SettingsGear
                        else -> check.id.icon
                    }
                    HealthObservationRow(
                        check,
                        busy = state.busy,
                        onIssue = issue?.let { { onIssue(it.id) } },
                        compact = true,
                        icon = icon
                    )
                }
            }
            if (checks.any { it.id in system }) {
                Box(Modifier.padding(top = 6.dp)) {
                    SecureXSectionTitle(stringResource(R.string.gallery_system_information))
                }
                SecureXCard(contentPadding = 0.dp, itemSpacing = 0.dp) {
                    checks.filter { it.id in system }.forEachIndexed { index, check ->
                        if (index > 0) HorizontalDivider(color = colors.line)
                        HealthObservationRow(
                            check,
                            busy = state.busy,
                            compact = true,
                            icon = if (check.id ==
                                HealthCheckId.PATCH_AGE
                            ) {
                                SecureXIcons.Calendar
                            } else {
                                check.id.icon
                            }
                        )
                    }
                }
            }
        }
    }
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
