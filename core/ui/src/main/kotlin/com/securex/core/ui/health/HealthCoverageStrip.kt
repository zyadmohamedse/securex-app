package com.securex.core.ui.health

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R

/** Coverage is availability, never a score. Timestamp remains visible after refresh. */
@Composable
fun HealthCoverageStrip(state: HealthUiState, domain: SecurityDomain? = null) {
    val summary = state.summary
    val coverage = summary?.domains?.firstOrNull { it.domain == domain }
    Column(
        Modifier.fillMaxWidth().animateContentSize().semantics {
            liveRegion = LiveRegionMode.Polite
        },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when {
            state.busy -> HealthScanStages(state.progress)
            state.loading -> SecureXWorkIndicator(stringResource(R.string.health_visual_loading))
            else -> HealthResultStatus(state, domain)
        }
        if (summary != null && !state.busy && !state.loading) {
            var details by rememberSaveable { mutableStateOf(false) }
            val description = stringResource(
                if (details) R.string.redesign_expanded else R.string.redesign_collapsed
            )
            TextButton(
                onClick = { details = !details },
                modifier = Modifier.semantics { stateDescription = description }
            ) {
                Text(
                    stringResource(R.string.health_visual_details),
                    color = SecureXTheme.colors.blueText
                )
            }
            if (details) {
                Text(
                    stringResource(
                        R.string.health_visual_counts,
                        coverage?.assessed ?: summary.assessed,
                        coverage?.let { it.total - it.assessed } ?: summary.unassessed
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted
                )
            }
        }
        if (state.busy && state.progress?.completed?.isNotEmpty() == true) {
            Text(
                stringResource(R.string.health_provisional),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.blueText
            )
        }
        val retained = state.retainedReviewCount(domain)
        if (!state.busy && retained > 0) {
            Text(
                stringResource(R.string.health_retained_count, retained),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.amberText
            )
        }
        state.snapshot?.checkedAtMillis?.let {
            Text(
                stringResource(
                    R.string.health_checked_at,
                    "\u2066${secureXDateTime(it)}\u2069"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
        if (state.failed) {
            Text(
                stringResource(state.failureMessageRes),
                color = SecureXTheme.colors.coralText
            )
        }
        if (state.snapshot != null && state.snapshot.policyVersion != summary?.policyVersion) {
            Text(
                stringResource(R.string.redesign_policy_changed),
                color = SecureXTheme.colors.muted
            )
        }
    }
}
