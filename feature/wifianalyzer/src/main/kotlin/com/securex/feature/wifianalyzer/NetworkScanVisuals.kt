package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkCheckup
import com.securex.core.ui.health.assessmentFor
import com.securex.core.ui.health.failureMessageRes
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
    when {
        state.loading && !session.busy && !state.busy ->
            SecureXWorkIndicator(stringResource(R.string.network_scan_loading))

        working -> NetworkWorkPanel(state, session)

        state.failed -> SecureXDevicePanel(
            title = stringResource(R.string.network_scan_failed),
            description = stringResource(state.failureMessageRes),
            badge = state.snapshot?.checkedAtMillis?.let { savedTime(it) },
            symbol = SecureXIcons.Alert,
            tint = ToolTint.PACKAGE
        )

        state.snapshot == null -> {
            val label = stringResource(R.string.network_scan_start)
            SecureXDevicePanel(
                title = stringResource(R.string.network_action_ready),
                artwork = Art.drawable.sx_art_router,
                description = stringResource(session.optionsLabel)
            ) {
                NetworkGoldAction(
                    label,
                    onScan,
                    modifier = Modifier.semantics { contentDescription = label },
                    enabled = canScan
                )
            }
        }

        else -> NetworkOutcome(state, session, onSettings, onRouterAdvice)
    }
}

@Composable
private fun NetworkWorkPanel(state: HealthUiState, session: NetworkTestSession) {
    val multiple = session.busy && (session.routerAuthorized || session.consented)
    val title = when {
        state.progress?.saving == true -> R.string.network_scan_saving
        session.work == NetworkWork.ROUTER -> R.string.network_checking_router
        session.work == NetworkWork.HTTPS -> R.string.network_checking_https
        else -> R.string.network_scan_working
    }
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        SecureXDevicePanel(
            title = stringResource(title),
            artwork = Art.drawable.sx_art_router
        ) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = illustrationColors.highlight,
                trackColor = illustrationColors.outline
            )
        }
    }
    if (multiple) {
        SecureXCard(contentPadding = 12.dp, itemSpacing = 0.dp) {
            NetworkActionProgress(state, session)
        }
    }
}

@Composable
private fun savedTime(time: Long) = stringResource(R.string.network_saved_heading) +
    " · \u2066${secureXDateTime(time, short = true)}\u2069"

@Composable
private fun NetworkOutcome(
    state: HealthUiState,
    session: NetworkTestSession,
    onSettings: () -> Unit,
    onRouterAdvice: (() -> Unit)?
) {
    val rows = networkTestRows(state, session)
    val review = rows.filter { it.status == TestStatus.REVIEW }
    val first = review.firstOrNull()
    val basic = state.networkMessage()
    val basicComplete = state.networkCheckup() == NetworkCheckup.OK && first == null
    val optionalUnknown = rows.any {
        it.status == TestStatus.UNKNOWN && it.title != R.string.network_scan_encryption &&
            it.title != R.string.network_scan_proxy_step
    }
    val partial = basicComplete && optionalUnknown
    val clear = basicComplete && !optionalUnknown
    val warning = first != null || basic.tone == Tone.CAUTION
    val title = when (first?.detail) {
        R.string.network_action_tls_rejected -> R.string.network_https_review
        R.string.network_action_open -> R.string.network_ref_open
        R.string.network_action_wep -> R.string.network_ref_wep
        null -> if (partial) R.string.network_basic_only else basic.title
        else -> first.title
    }
    val body = when (first?.detail) {
        R.string.network_action_open -> R.string.network_scan_open

        R.string.network_action_wep -> R.string.network_scan_wep

        null -> if (partial) {
            R.string.network_optional_unknown
        } else {
            basic.body
        }

        else -> first.detail
    }
    val symbol = when {
        warning -> SecureXIcons.Alert
        clear -> Art.drawable.sx_solar_done
        else -> Art.drawable.sx_solar_info
    }
    val time = when {
        first == null || first.title == R.string.network_scan_encryption ->
            state.snapshot?.checkedAtMillis?.let { savedTime(it) }

        first.isRouterReview -> session.routerCheckedAtMillis?.let {
            stringResource(R.string.network_action_router_time, secureXDateTime(it, short = true))
        }

        else -> session.checkedAtMillis?.let {
            stringResource(R.string.network_action_tls_time, secureXDateTime(it, short = true))
        }
    }
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        SecureXDevicePanel(
            title = stringResource(title),
            description = stringResource(body),
            badge = time ?: stringResource(R.string.network_session_result),
            badgeIcon = symbol,
            artwork = when {
                warning -> Art.drawable.sx_art_error
                clear -> Art.drawable.sx_art_router
                basic.body == R.string.network_strength_advice -> Art.drawable.sx_art_router
                else -> Art.drawable.sx_art_unknown
            },
            tint = when {
                warning -> ToolTint.PACKAGE
                clear -> ToolTint.CONFIRMED
                else -> ToolTint.INCONCLUSIVE
            }
        ) {
            when {
                first?.isRouterReview == true && onRouterAdvice != null ->
                    NetworkGoldAction(
                        stringResource(R.string.network_router_services_action),
                        onRouterAdvice
                    )

                first != null ->
                    NetworkGoldAction(
                        stringResource(R.string.network_ref_choose_connection),
                        onSettings
                    )

                !basicComplete -> NetworkGoldAction(
                    stringResource(R.string.network_action_connection),
                    onSettings
                )
            }
        }
    }
    if (first != null && first.title != R.string.network_scan_encryption) {
        state.snapshot?.checkedAtMillis?.let {
            val summary = if (basic.tone == Tone.POSITIVE) {
                R.string.network_basic_complete
            } else {
                basic.title
            }
            SecureXNote(SecureXIcons.Clock, savedTime(it) + " · " + stringResource(summary))
        }
    }
    review.drop(1).forEach { row ->
        SecureXCard {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecureXSymbol(SecureXIcons.Alert, Tone.CAUTION)
                Text(stringResource(row.title), style = MaterialTheme.typography.titleMedium)
            }
            Text(stringResource(row.detail), style = MaterialTheme.typography.bodyMedium)
            if (row.isRouterReview && onRouterAdvice != null) {
                SecureXSecondaryButton(
                    stringResource(R.string.network_router_services_action),
                    onRouterAdvice
                )
            } else {
                SecureXSecondaryButton(
                    stringResource(R.string.network_action_change_network),
                    onSettings
                )
            }
        }
    }
    if (optionalUnknown && !basicComplete) {
        SecureXNote(SecureXIcons.Question, stringResource(R.string.network_optional_unknown))
    }
    if (state.assessmentFor(SecurityDomain.NETWORK)?.previous?.isNotEmpty() == true) {
        SecureXNote(SecureXIcons.History, stringResource(R.string.network_previous_advice))
    }
    if (rows.any { it.detail == R.string.network_action_proxy_present }) {
        SecureXNote(Art.drawable.sx_solar_info, stringResource(R.string.network_proxy_advice))
    }
}

@Composable
private fun NetworkGoldAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = SecureXTheme.colors
    SecureXPrimaryButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = colors.gold,
        contentColor = colors.onGold
    )
}

@Composable
internal fun NetworkRescanButton(onScan: () -> Unit, enabled: Boolean = true) {
    SecureXSecondaryButton(
        stringResource(R.string.network_scan_again),
        onScan,
        enabled,
        SecureXIcons.Retry
    )
}
