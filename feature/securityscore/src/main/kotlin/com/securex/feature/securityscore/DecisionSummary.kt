package com.securex.feature.securityscore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.HealthActionItem
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.titleRes

/** Each decision ID occupies one slot. Retained findings never create additional slots. */
internal data class DecisionGroup(val label: Int, val tone: Tone, val ids: List<HealthCheckId>)

/** The security decision is still unanswered even when the Wi-Fi type was observed. */
internal val HealthActions.wifiTypeOnly: Boolean
    get() = HealthCheckId.WIFI_SECURITY in decisionGaps && when (
        readings.firstOrNull { it.id == HealthCheckId.WIFI_SECURITY }?.observation
    ) {
        HealthObservation.WIFI_PERSONAL, HealthObservation.WIFI_ENTERPRISE -> true
        else -> false
    }

internal fun HealthActions.decisionGroups(): List<DecisionGroup> {
    val active = findings.mapNotNull { it.issue.checkId }
    val optional = reviews.filter { it.reconfirmed }.mapNotNull { it.issue.checkId }
    return listOf(
        DecisionGroup(R.string.result_action_count, Tone.REVIEW, active),
        DecisionGroup(
            if (wifiTypeOnly && decisionGaps.size == 1) {
                R.string.result_partial_count
            } else {
                R.string.result_gap_count
            },
            Tone.CAUTION,
            decisionGaps
        ),
        DecisionGroup(R.string.result_optional_count, Tone.INFO, optional),
        DecisionGroup(
            R.string.result_done_count,
            Tone.POSITIVE,
            assessed - active - optional
        )
    ).filter { it.ids.isNotEmpty() }
}

@Composable
internal fun DecisionOverview(
    actions: HealthActions,
    onIssue: (String) -> Unit,
    scan: Boolean = false
) {
    val prioritiesFirst = LocalDensity.current.fontScale >= 1.4f
    ResultDate(actions.source.checkedAtMillis)
    if (!prioritiesFirst) DecisionSummary(actions)
    ResultPriorities(actions, onIssue, scan)
    if (prioritiesFirst) DecisionSummary(actions)
}

@Composable
internal fun DecisionSummary(actions: HealthActions) {
    val groups = actions.decisionGroups()
    val colors = SecureXTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            groups.forEach { group ->
                val fill = when (group.tone) {
                    Tone.REVIEW -> colors.coral
                    Tone.CAUTION -> colors.amber
                    Tone.POSITIVE -> colors.greenText
                    else -> colors.blueText
                }
                group.ids.forEach { id ->
                    Canvas(
                        Modifier.weight(1f).height(12.dp).clip(CircleShape)
                            .testTag("segment-${id.name}")
                    ) {
                        drawRect(fill)
                        if (group.tone == Tone.CAUTION) {
                            var x = 0f
                            while (x < size.width + size.height) {
                                drawLine(
                                    colors.paper.copy(alpha = .7f),
                                    Offset(x, 0f),
                                    Offset(x - size.height, size.height),
                                    strokeWidth = 2.dp.toPx()
                                )
                                x += 8.dp.toPx()
                            }
                        }
                    }
                }
            }
        }
        if (groups.isNotEmpty()) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val minCell = 88.dp * LocalDensity.current.fontScale
                val capacity = (maxWidth / minCell).toInt().coerceIn(1, groups.size)
                val columns = if (capacity == 3 && groups.size == 4) 2 else capacity
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    groups.chunked(columns).forEach { line ->
                        Row(
                            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            line.forEach { group ->
                                DecisionCell(group, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DecisionCell(group: DecisionGroup, modifier: Modifier) {
    val pair = group.tone.colors()
    val (symbol, label) = when (group.label) {
        R.string.result_action_count ->
            Art.drawable.sx_solar_warning to
                if (group.ids.size == 1) R.string.summary_action else R.string.summary_actions

        R.string.result_partial_count -> Art.drawable.sx_solar_network to R.string.summary_partial

        R.string.result_gap_count -> Art.drawable.sx_solar_question to R.string.summary_gap

        R.string.result_help_count -> Art.drawable.sx_solar_network to R.string.summary_help

        R.string.result_optional_count -> Art.drawable.sx_solar_eye to R.string.summary_optional

        else -> Art.drawable.sx_solar_done to R.string.summary_done
    }
    val count = secureXNumber(group.ids.size)
    val spoken = if (group.label == R.string.result_action_count && group.ids.size == 1) {
        stringResource(R.string.result_single_action)
    } else {
        stringResource(group.label, count)
    }
    Column(
        modifier.background(pair.container, SecureXShapes.control)
            .clearAndSetSemantics { contentDescription = spoken }
            .padding(horizontal = 3.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(painterResource(symbol), null, Modifier.size(17.dp), tint = pair.accent)
            Text(count, color = pair.accent, style = MaterialTheme.typography.titleMedium)
        }
        Text(
            stringResource(label),
            color = pair.accent,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
internal fun FindingLine(
    item: HealthActionItem,
    onIssue: (String) -> Unit,
    label: Int,
    detailed: Boolean = false,
    observation: String? = null
) {
    val colors = SecureXTheme.colors
    val issue = item.issue
    val id = requireNotNull(issue.checkId)
    val network = id.domain == SecurityDomain.NETWORK
    val previous = !item.reconfirmed
    val tone = when {
        previous -> Tone.CAUTION
        label == R.string.gallery_review_finding -> Tone.REVIEW
        else -> Tone.INFO
    }
    Column {
        HorizontalDivider(color = colors.line)
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button) { onIssue(issue.id) }
                .heightIn(min = 60.dp).padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ResultIcon(if (previous) SecureXIcons.History else id.resultIcon, tone)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(id.titleRes), style = MaterialTheme.typography.titleSmall)
                ResultCaption(
                    if (previous) {
                        stringResource(R.string.actions_previous)
                    } else {
                        observation
                            ?: stringResource(label)
                    },
                    tone.colors().accent
                )
                ResultCaption(deviceReviewWhen(issue.observedAtMillis))
                if (detailed) {
                    ResultCaption(
                        stringResource(
                            R.string.actions_severity,
                            stringResource(issue.severity.actionLabel)
                        )
                    )
                }
                if (network) {
                    ResultCaption(
                        stringResource(
                            if (detailed) {
                                R.string.actions_network_history
                            } else {
                                R.string.result_wifi_saved
                            }
                        )
                    )
                }
            }
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(18.dp),
                tint = colors.muted
            )
        }
    }
}

@Composable
internal fun ResultPriorities(
    actions: HealthActions,
    onIssue: (String) -> Unit,
    scan: Boolean = false,
    dated: Boolean = false
) {
    actions.lead?.let { FindingLead(it, onIssue, scan) }
    Column {
        actions.findings.drop(1).forEach {
            val observation = if (it.issue.checkId == HealthCheckId.WIFI_SECURITY &&
                it.reconfirmed
            ) {
                readingLabel(
                    actions.readings.firstOrNull { check ->
                        check.id ==
                            HealthCheckId.WIFI_SECURITY
                    }
                )
            } else {
                null
            }
            FindingLine(it, onIssue, R.string.gallery_review_finding, observation = observation)
        }
        actions.visible.filterNot { it.reconfirmed }.forEach {
            FindingLine(it, onIssue, HealthR.string.health_previous)
        }
        if (actions.decisionGaps.isNotEmpty()) {
            if (actions.decisionGaps.size > 1) {
                SecureXSectionTitle(stringResource(R.string.result_unanswered))
            }
            actions.decisionGaps.forEach { id ->
                key(id) { ObservationLine(actions, id, dated) }
            }
        }
        actions.connectionHelp.filter { it.reconfirmed }.forEach {
            FindingLine(it, onIssue, HealthR.string.health_help)
        }
        actions.reviews.filter { it.reconfirmed }.forEach {
            FindingLine(it, onIssue, HealthR.string.health_optional)
        }
    }
}

@Composable
internal fun ResultReadings(
    actions: HealthActions,
    dated: Boolean = false,
    includeContext: Boolean = true
) {
    val done = actions.decisionGroups().firstOrNull { it.tone == Tone.POSITIVE }?.ids.orEmpty()
    if (done.isNotEmpty()) {
        SecureXSectionTitle(stringResource(R.string.result_completed))
        Column {
            done.forEach { id -> key(id) { ObservationLine(actions, id, dated) } }
        }
    }
    if (includeContext) ResultContext(actions, dated)
}

@Composable
internal fun ResultContext(actions: HealthActions, dated: Boolean) {
    val gaps = actions.unanswered - actions.decisionGaps.toSet()
    if (gaps.isNotEmpty()) {
        SecureXSectionTitle(stringResource(R.string.result_other_gaps))
        Column {
            gaps.forEach { id -> key(id) { ObservationLine(actions, id, dated) } }
        }
    }
    val sections = actions.informational.groupBy { id ->
        when (id.domain) {
            SecurityDomain.DEVICE_PROTECTION -> R.string.report_system
            SecurityDomain.NETWORK -> R.string.report_connection
            SecurityDomain.APPLICATION_TRUST, SecurityDomain.PRIVACY -> R.string.report_apps
        }
    }
    sections.forEach { (title, ids) ->
        SecureXSectionTitle(stringResource(title))
        Column {
            ids.forEach { id -> key(id) { ObservationLine(actions, id, dated) } }
        }
    }
}
