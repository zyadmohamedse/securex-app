package com.securex.feature.wifianalyzer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkCheckup
import com.securex.core.ui.health.networkCheckup

@Composable
internal fun NetworkScanVisuals(
    state: HealthUiState,
    session: NetworkTestSession,
    working: Boolean,
    onScan: () -> Unit,
    onSettings: () -> Unit,
    canScan: Boolean = true,
    onRouterAdvice: (() -> Unit)? = null
) {
    val c = SecureXTheme.colors
    if (state.loading && !session.busy && !state.busy) {
        SecureXWorkIndicator(stringResource(R.string.network_scan_loading))
        return
    }
    if (working || state.snapshot == null || state.failed) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val steps = buildList {
                add(NetworkWork.LOCAL to R.string.network_action_local_stage)
                if (session.busy &&
                    session.routerAuthorized
                ) {
                    add(NetworkWork.ROUTER to R.string.network_ref_router_services)
                }
                if (session.busy &&
                    session.consented
                ) {
                    add(NetworkWork.HTTPS to R.string.network_action_https)
                }
            }
            val stage = steps.indexOfFirst { it.first == session.work }.coerceAtLeast(0)
            if (working) {
                NetworkWorkDial(
                    stage,
                    steps.size
                )
            } else {
                NetworkScanEmblem(false, onScan, canScan)
            }
            Text(
                stringResource(
                    if (working) steps[stage].second else R.string.network_action_ready
                ),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = c.ink,
                textAlign = TextAlign.Center
            )
            if (working) {
                Text(
                    stringResource(
                        R.string.gallery_step,
                        (stage + 1).toString(),
                        steps.size.toString()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted,
                    textAlign = TextAlign.Center
                )
            }
        }
        if (working) {
            NetworkActionProgress(state, session)
        }
        return
    }
    val review = networkReviewRows(state, session)
    val checkup = state.networkCheckup()
    val clear = checkup == NetworkCheckup.OK && review.isEmpty()
    val first = review.firstOrNull()
    val title = when (first?.detail) {
        R.string.network_action_tls_rejected -> R.string.network_https_review

        R.string.network_action_open -> R.string.network_ref_open

        R.string.network_action_wep -> R.string.network_ref_wep

        null -> when (checkup) {
            NetworkCheckup.OK -> R.string.network_checks_complete
            NetworkCheckup.REVIEW -> R.string.network_scan_review
            else -> HealthR.string.network_checkup_incomplete
        }

        else -> first?.title ?: R.string.network_ref_completed
    }
    Column(
        Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (clear) {
            Box(Modifier.size(72.dp).background(c.green, CircleShape), Alignment.Center) {
                Icon(
                    painterResource(SecureXIcons.Check),
                    null,
                    Modifier.size(40.dp),
                    tint = c.paper
                )
            }
        } else {
            NetworkScanMark(
                112.dp,
                working = false,
                warning =
                    first != null || checkup == NetworkCheckup.REVIEW
            )
        }
        Text(
            stringResource(title),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = c.ink
        )
        if (!clear) {
            Text(
                stringResource(
                    when (first?.detail) {
                        R.string.network_action_open, R.string.network_action_wep -> {
                            R.string.network_ref_choose_hint
                        }

                        null -> when (checkup) {
                            NetworkCheckup.OK -> HealthR.string.network_checkup_basic_scope

                            NetworkCheckup.REVIEW -> R.string.network_scan_review_body

                            else -> if (state.networkChecks().any {
                                    it.id == HealthCheckId.VPN_STATE &&
                                        it.observation == HealthObservation.ENABLED
                                }
                            ) {
                                R.string.network_checkup_vpn_scope
                            } else {
                                R.string.network_checkup_missing_readings
                            }
                        }

                        else -> first.detail
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = c.muted,
                textAlign = TextAlign.Center
            )
        }
        if (first != null) {
            val routerFinding = first.isRouterReview
            SecureXPrimaryButton(
                stringResource(
                    if (routerFinding && onRouterAdvice != null) {
                        R.string.network_router_services_action
                    } else {
                        R.string.network_ref_choose_connection
                    }
                ),
                if (routerFinding && onRouterAdvice != null) onRouterAdvice else onSettings
            )
        }
        state.snapshot?.checkedAtMillis?.let { checked ->
            Text(
                stringResource(
                    HealthR.string.health_checked_at,
                    "\u2066${secureXDateTime(checked, short = true)}\u2069"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = c.muted
            )
        }
    }
    // Additional current findings stay visible; their technical explanation remains optional.
    review.drop(1).forEach { row ->
        SecureXCard {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(SecureXIcons.Alert),
                    null,
                    Modifier.size(24.dp),
                    tint = c.amberText
                )
                Text(
                    stringResource(row.title),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
            }
        }
    }
}

@Composable
internal fun NetworkRescanButton(onScan: () -> Unit, enabled: Boolean = true) {
    val c = SecureXTheme.colors
    OutlinedButton(
        onClick = onScan,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = SecureXShapes.control,
        border = BorderStroke(1.dp, c.goldText),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.goldText)
    ) {
        Text(
            stringResource(R.string.network_scan_again),
            Modifier.padding(vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun NetworkScanEmblem(working: Boolean, onScan: () -> Unit, canScan: Boolean) {
    val c = SecureXTheme.colors
    val label =
        stringResource(
            if (working) R.string.network_action_working else R.string.network_scan_start
        )
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), Alignment.Center) {
        Surface(
            onClick = onScan,
            enabled = !working && canScan,
            shape = CircleShape,
            color = c.paper,
            modifier = Modifier.size(196.dp).semantics {
                contentDescription = label
            }
        ) {
            Box(
                Modifier.background(
                    Brush.radialGradient(listOf(c.gold.copy(alpha = .14f), c.paper))
                ),
                Alignment.Center
            ) {
                NetworkScanMark(184.dp, working = working)
            }
        }
    }
}
