package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.HealthCheckId
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.titleRes

@Composable
internal fun HomeEvidence(
    state: HealthUiState,
    assessment: HomeAssessment,
    onOpenFinding: (String) -> Unit,
    onResults: () -> Unit
) {
    val saved = state.snapshot ?: return
    val colors = SecureXTheme.colors
    val working = state.busy || state.loading
    if (working || state.failed) {
        val date = stringResource(R.string.home_previous_check, homeDate(saved.checkedAtMillis))
        if (working) {
            Text(date, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            return
        }
        HomeSummaryRow(
            SecureXIcons.Clock,
            stringResource(R.string.home_previous_result),
            onResults,
            date
        )
    }
    val section = state.assessment ?: return
    section.findings.filterNot { it == assessment.finding }.forEach { item ->
        if (state.failed) {
            HomeSummaryRow(
                SecureXIcons.History,
                stringResource(
                    R.string.home_saved_alert,
                    stringResource(requireNotNull(item.issue.checkId).titleRes)
                ),
                { onOpenFinding(item.issue.id) },
                homeDate(item.issue.observedAtMillis),
                accent = colors.amberText,
                surface = colors.amberSoft
            )
            return@forEach
        }
        val label = when {
            item.issue.checkId == HealthCheckId.SECURE_LOCK -> R.string.home_lock_off
            item.issue.checkId != HealthCheckId.WIFI_SECURITY -> R.string.home_summary_needs_review
            assessment.wep -> R.string.home_wep
            else -> R.string.home_open_wifi
        }
        HomeSummaryRow(
            SecureXIcons.Alert,
            stringResource(label),
            { onOpenFinding(item.issue.id) },
            accent = colors.coralText,
            surface = colors.coralSoft
        )
    }
    section.previous.forEach { item ->
        HomeSummaryRow(
            SecureXIcons.History,
            stringResource(requireNotNull(item.issue.checkId).titleRes),
            { onOpenFinding(item.issue.id) },
            stringResource(R.string.home_gallery_earlier, homeDate(item.issue.observedAtMillis)),
            accent = colors.amberText,
            surface = colors.amberSoft
        )
    }
    if (state.failed) return
    if (assessment.gaps.size > 1) {
        UnansweredChecks(assessment.gaps, onResults)
    } else if (assessment.showWifiStrength) {
        HomeSummaryRow(
            SecureXIcons.Wifi,
            stringResource(R.string.home_wifi_guidance),
            onResults,
            accent = colors.amberText,
            surface = colors.amberSoft,
            compact = true
        )
    } else if (assessment.gaps.isNotEmpty()) {
        HomeSummaryRow(
            SecureXIcons.Question,
            stringResource(
                R.string.home_unknown,
                stringResource(assessment.gaps.single().titleRes)
            ),
            onResults,
            accent = colors.amberText,
            surface = colors.amberSoft,
            compact = true
        )
    }
    val followUps = section.connectionHelp + section.reviews
    followUps.forEach { item ->
        val id = requireNotNull(item.issue.checkId)
        val connection = item in section.connectionHelp
        HomeSummaryRow(
            when {
                !item.reconfirmed -> SecureXIcons.History
                connection -> Art.drawable.sx_solar_network
                id == HealthCheckId.USB_DEBUGGING -> Art.drawable.sx_solar_device
                else -> Art.drawable.sx_solar_tuning
            },
            stringResource(id.titleRes),
            { onOpenFinding(item.issue.id) },
            when {
                !item.reconfirmed -> stringResource(
                    R.string.home_gallery_earlier,
                    homeDate(item.issue.observedAtMillis)
                )

                connection -> stringResource(com.securex.core.ui.R.string.health_help)

                else -> stringResource(com.securex.core.ui.R.string.health_optional)
            },
            compact = true
        )
    }
    if (section.unanswered.any { it !in section.decisionGaps }) {
        HomeSummaryRow(
            SecureXIcons.Info,
            stringResource(R.string.home_context_gap),
            onResults,
            compact = true
        )
    }
}

@Composable
internal fun HomeChanges(onClick: () -> Unit) {
    HomeSummaryRow(
        SecureXIcons.History,
        stringResource(R.string.home_changes),
        onClick,
        stringResource(R.string.home_changes_caption)
    )
}

@Composable
private fun HomeSummaryRow(
    icon: Int,
    title: String,
    onClick: () -> Unit,
    supporting: String? = null,
    accent: Color = SecureXTheme.colors.blueText,
    surface: Color = SecureXTheme.colors.sky,
    compact: Boolean = false
) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 52.dp else 66.dp)
            .clip(SecureXShapes.card).background(surface)
            .border(1.dp, accent.copy(alpha = 0.16f), SecureXShapes.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            if (compact) {
                Modifier
            } else {
                Modifier.size(39.dp)
                    .background(accent.copy(alpha = 0.12f), SecureXShapes.control)
            },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icon),
                null,
                Modifier.size(if (compact) 22.dp else 24.dp),
                tint = accent
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = if (compact) {
                    MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                } else {
                    MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                },
                color = if (compact) accent else colors.ink
            )
            if (supporting != null) {
                Text(supporting, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            }
        }
        Icon(
            painterResource(SecureXIcons.ChevronForward),
            null,
            Modifier.size(17.dp),
            tint = accent
        )
    }
}

/** Keep every missing decision visible and open the saved evidence with one action. */
@Composable
private fun UnansweredChecks(gaps: List<HealthCheckId>, onResults: () -> Unit) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().clip(SecureXShapes.card).background(colors.amberSoft)
            .clickable(role = Role.Button, onClick = onResults).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.home_missing_checks, secureXNumber(gaps.size)),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = colors.amberText
            )
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(20.dp),
                tint = colors.amberText
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val paired = maxWidth / LocalDensity.current.fontScale >= 276.dp
            val width = if (paired) .5f else 1f
            FlowRow(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                gaps.forEach { id ->
                    val icon = when (id) {
                        HealthCheckId.SECURE_LOCK -> Art.drawable.sx_solar_lock
                        HealthCheckId.WIFI_SECURITY -> Art.drawable.sx_solar_network
                        HealthCheckId.CAPTIVE_PORTAL -> Art.drawable.sx_solar_key
                        HealthCheckId.VALIDATED_CONNECTIVITY -> Art.drawable.sx_solar_globe
                        HealthCheckId.DEVELOPER_OPTIONS -> Art.drawable.sx_solar_tuning
                        HealthCheckId.USB_DEBUGGING -> Art.drawable.sx_solar_device
                        else -> Art.drawable.sx_solar_question
                    }
                    Row(
                        Modifier.fillMaxWidth(width).padding(end = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(icon),
                            null,
                            Modifier.size(19.dp),
                            tint = colors.amberText
                        )
                        Text(
                            stringResource(id.titleRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.amberText
                        )
                    }
                }
            }
        }
    }
}
