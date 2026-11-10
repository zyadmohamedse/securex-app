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
    val coverage = summary?.domains?.firstOrNull { it.domain == domain }
    val assessed = if (domain == null) summary?.assessed ?: 0 else coverage?.assessed ?: 0
    val total = if (domain == null) summary?.total ?: 0 else coverage?.total ?: 0
    val review = state.reviewCount(domain)
    val partial = assessed < total
    val tone = when {
        review > 0 -> Tone.CAUTION
        assessed == 0 -> Tone.NEUTRAL
        partial -> Tone.INFO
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
                        partial -> SecureXIcons.Info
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
