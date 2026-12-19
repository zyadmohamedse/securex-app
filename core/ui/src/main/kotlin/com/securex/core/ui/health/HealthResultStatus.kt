package com.securex.core.ui.health

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R

/** Plain-language result first. Coverage is not a success rate or an overall safety score. */
@Composable
internal fun HealthResultStatus(state: HealthUiState, domain: SecurityDomain?) {
    val summary = state.summary
    val section = state.assessmentFor(domain)
    val assessed = section?.assessed?.size ?: 0
    val review = state.reviewCount(domain)
    val partial = section?.unanswered?.isNotEmpty() == true
    val limited = partial || state.failed || section?.visible?.isNotEmpty() == true
    val tone = when {
        review > 0 -> Tone.CAUTION
        assessed == 0 -> Tone.NEUTRAL
        limited -> Tone.INFO
        else -> Tone.POSITIVE
    }.colors()
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(50.dp).background(tone.container, CircleShape), Alignment.Center) {
            Icon(
                painterResource(
                    when {
                        review > 0 -> SecureXIcons.Alert
                        assessed == 0 -> SecureXIcons.Clock
                        limited -> SecureXIcons.Info
                        else -> SecureXIcons.Check
                    }
                ),
                null,
                Modifier.size(26.dp),
                tint = tone.accent
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (review > 0) {
                    pluralStringResource(R.plurals.health_visual_reviews, review, review)
                } else {
                    stringResource(
                        when {
                            state.snapshot == null -> R.string.health_visual_not_checked

                            section?.previous?.isNotEmpty() == true -> R.string.health_previous

                            section?.decisionGaps?.isNotEmpty() == true && assessed > 0 ->
                                R.string.health_incomplete

                            section?.connectionHelp?.isNotEmpty() == true -> R.string.health_help

                            section?.reviews?.isNotEmpty() == true -> R.string.health_optional

                            section?.informational?.isNotEmpty() == true && assessed == 0 &&
                                section.decisionGaps.isEmpty() -> R.string.health_context

                            assessed == 0 -> R.string.health_visual_no_assessment

                            else -> R.string.health_visual_no_findings
                        }
                    )
                },
                style = MaterialTheme.typography.titleMedium,
                color = tone.accent
            )
            if (summary != null) {
                Text(
                    stringResource(
                        if (partial ||
                            assessed == 0
                        ) {
                            R.string.health_visual_limited_scope
                        } else {
                            R.string.health_visual_checked_scope
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = tone.accent
                )
            }
        }
    }
}
