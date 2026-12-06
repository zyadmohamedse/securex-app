package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthActionItem
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.checkStatus
import com.securex.core.ui.health.titleRes

@Composable
internal fun HomeSummaryRow(
    state: HealthUiState,
    overview: OverviewProjection,
    finding: HealthActionItem?,
    featured: Boolean,
    title: Int,
    icon: Int,
    openLabel: Int,
    detailsLabel: Int,
    noFindings: Int,
    onOpen: () -> Unit,
    onOpenAssessment: () -> Unit,
    onOpenFinding: (String) -> Unit
) {
    val colors = SecureXTheme.colors
    val enabled = !state.loading && !state.busy
    val checkId = finding?.issue?.checkId
    val check = state.snapshot?.checks?.firstOrNull { it.id == checkId }
        ?.takeIf { finding?.reconfirmed == true }
    val earlier = finding?.reconfirmed == false
    val status = when (overview.status) {
        OverviewStatus.REVIEW -> checkId?.titleRes ?: R.string.home_visual_attention

        OverviewStatus.COMPLETE_PASS -> noFindings

        OverviewStatus.PARTIAL -> R.string.home_gallery_partial

        OverviewStatus.UNASSESSED -> if (state.snapshot == null && enabled && !state.failed) {
            R.string.home_not_checked
        } else {
            R.string.home_visual_not_checked
        }
    }
    val statusText = stringResource(status)
    val toggle = when (check?.observation) {
        HealthObservation.ENABLED -> UiR.string.health_enabled
        HealthObservation.DISABLED -> UiR.string.health_disabled
        else -> null
    }
    val shortReading = when (check?.observation) {
        HealthObservation.WIFI_OPEN -> R.string.home_summary_open_wifi
        HealthObservation.WIFI_WEP -> R.string.home_summary_wep
        else -> null
    }
    val resultText = when {
        toggle != null -> stringResource(
            R.string.home_summary_toggle,
            statusText,
            stringResource(toggle)
        )

        shortReading != null -> stringResource(shortReading)

        else -> statusText
    }
    val accent = when (overview.status) {
        OverviewStatus.REVIEW -> colors.ink
        OverviewStatus.COMPLETE_PASS -> colors.greenText
        else -> colors.muted
    }
    val identity: @Composable (Modifier) -> Unit = { modifier ->
        Row(
            modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeSummaryIcon(icon)
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink
            )
        }
    }
    val hasDetails = state.snapshot != null
    val onDetails = if (finding == null) onOpenAssessment else onOpen
    val detailsAction = stringResource(
        if (finding == null) R.string.home_gallery_assessment else detailsLabel
    )
    val result: @Composable (Modifier) -> Unit = { modifier ->
        val detailsModifier = if (hasDetails) {
            Modifier.heightIn(min = MinTouchTarget).clip(SecureXShapes.small).clickable(
                role = Role.Button,
                enabled = enabled,
                onClickLabel = detailsAction,
                onClick = onDetails
            )
        } else {
            Modifier
        }
        Column(
            modifier.then(detailsModifier),
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (overview.status == OverviewStatus.UNASSESSED) {
                    Box(Modifier.size(3.5.dp).background(colors.muted, SecureXShapes.pill))
                }
                Text(
                    resultText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = accent
                )
            }
            if (check != null && toggle == null && shortReading == null) {
                Text(
                    checkStatus(check),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            } else if (earlier && finding != null) {
                Text(
                    stringResource(
                        R.string.home_gallery_earlier,
                        homeDate(finding.issue.observedAtMillis)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.amberText
                )
            }
            if (hasDetails) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(SecureXIcons.List),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = colors.ink
                    )
                    Text(
                        stringResource(R.string.home_summary_details),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        ),
                        color = colors.muted
                    )
                }
            }
        }
    }
    val action: @Composable (Modifier) -> Unit = { modifier ->
        val label = stringResource(R.string.home_summary_review_context, statusText)
        val visibleLabel = when {
            finding == null -> openLabel

            toggle != null && checkId?.domain == SecurityDomain.DEVICE_PROTECTION ->
                R.string.home_summary_review_setting

            else -> R.string.home_gallery_review
        }
        HomeSummaryAction(
            text = stringResource(visibleLabel),
            onClick = if (finding == null) onOpen else ({ onOpenFinding(finding.issue.id) }),
            icon = SecureXIcons.ChevronForward,
            filled = featured,
            enabled = enabled,
            compact = true,
            modifier = modifier,
            onClickLabel = label.takeIf { finding != null }
        )
    }
    val largeText = LocalDensity.current.fontScale > 1.3f
    val identityWidth = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 82.dp else 93.dp
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 11.dp)) {
        val actionWidth = minOf(134.dp, maxWidth * 0.324f)
        if (largeText || maxWidth < 291.dp || earlier) {
            Column(
                Modifier.padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                identity(Modifier.fillMaxWidth())
                result(Modifier.fillMaxWidth())
                action(Modifier.align(Alignment.End))
            }
        } else {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 79.dp).padding(top = 4.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                identity(Modifier.width(identityWidth))
                VerticalDivider(Modifier.height(46.dp), color = colors.line)
                result(Modifier.weight(1f))
                action(Modifier.width(actionWidth))
            }
        }
    }
}
