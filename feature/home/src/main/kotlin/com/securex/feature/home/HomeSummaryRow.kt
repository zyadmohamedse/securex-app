package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthActionItem
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthObservation
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.titleRes

@Composable
internal fun HomeSummaryRow(
    state: HealthUiState,
    overview: OverviewProjection,
    finding: HealthActionItem?,
    title: Int,
    artwork: QuickMark,
    openLabel: Int,
    noFindings: Int,
    onOpen: () -> Unit,
    onOpenFinding: (String) -> Unit
) {
    val colors = SecureXTheme.colors
    val checkId = finding?.issue?.checkId
    val check = state.snapshot?.checks?.firstOrNull { it.id == checkId }
        ?.takeIf { finding?.reconfirmed == true }
    val observation = check?.observation
    val result = when (overview.status) {
        OverviewStatus.REVIEW -> when (observation) {
            HealthObservation.WIFI_OPEN -> stringResource(R.string.home_summary_open_wifi)

            HealthObservation.WIFI_WEP -> stringResource(R.string.home_summary_wep)

            HealthObservation.ENABLED, HealthObservation.DISABLED -> stringResource(
                R.string.home_summary_toggle,
                stringResource(checkId?.titleRes ?: R.string.home_visual_attention),
                stringResource(
                    if (observation == HealthObservation.ENABLED) {
                        UiR.string.health_enabled
                    } else {
                        UiR.string.health_disabled
                    }
                )
            )

            else -> stringResource(checkId?.titleRes ?: R.string.home_visual_attention)
        }

        OverviewStatus.COMPLETE_PASS -> stringResource(noFindings)

        OverviewStatus.PARTIAL -> stringResource(R.string.home_gallery_partial)

        OverviewStatus.UNASSESSED -> stringResource(
            if (state.snapshot == null && !state.loading && !state.busy && !state.failed) {
                R.string.home_not_checked
            } else {
                R.string.home_visual_not_checked
            }
        )
    }
    val accent = when (overview.status) {
        OverviewStatus.REVIEW -> if (finding.isUrgent()) colors.coralText else colors.amberText
        OverviewStatus.COMPLETE_PASS -> colors.greenText
        else -> colors.muted
    }
    val icon = when (overview.status) {
        OverviewStatus.COMPLETE_PASS -> SecureXIcons.Check
        OverviewStatus.REVIEW -> SecureXIcons.Alert
        OverviewStatus.PARTIAL -> SecureXIcons.Info
        OverviewStatus.UNASSESSED -> null
    }
    val actionLabel = if (finding == null) {
        stringResource(openLabel)
    } else {
        stringResource(R.string.home_summary_review_context, result)
    }

    Row(
        Modifier.fillMaxWidth().heightIn(min = MinTouchTarget).clickable(
            enabled = !state.loading && !state.busy,
            role = Role.Button,
            onClickLabel = actionLabel,
            onClick = { if (finding == null) onOpen() else onOpenFinding(finding.issue.id) }
        ).padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(37.dp).background(colors.homeIconTile, SecureXShapes.control),
            contentAlignment = Alignment.Center
        ) {
            HomeQuickMark(artwork, iconSize = 28.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon !=
                    null
                ) {
                    Icon(painterResource(icon), null, Modifier.size(15.dp), tint = accent)
                }
                Text(result, style = MaterialTheme.typography.bodyMedium, color = accent)
            }
            if (finding?.reconfirmed == false) {
                Text(
                    stringResource(
                        R.string.home_gallery_earlier,
                        homeDate(finding.issue.observedAtMillis)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }
        if (finding != null) {
            Text(
                stringResource(R.string.home_gallery_review),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Icon(
            painterResource(SecureXIcons.ChevronForward),
            contentDescription = null,
            modifier = Modifier.size(17.dp),
            tint = colors.muted
        )
    }
}

internal fun HealthActionItem?.isUrgent(): Boolean = when (this?.issue?.severity) {
    Severity.HIGH, Severity.CRITICAL -> true
    else -> false
}
