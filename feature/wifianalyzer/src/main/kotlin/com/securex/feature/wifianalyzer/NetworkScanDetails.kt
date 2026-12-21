package com.securex.feature.wifianalyzer

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkFacts
import com.securex.core.ui.health.assessmentFor

@Composable
internal fun NetworkScanDetails(state: HealthUiState) {
    Text(
        stringResource(R.string.network_connection_facts),
        style = MaterialTheme.typography.titleMedium,
        color = SecureXTheme.colors.ink
    )
    state.assessmentFor(SecurityDomain.NETWORK)?.let {
        Text(
            stringResource(
                HealthR.string.health_section_counts,
                it.assessed.size,
                it.informational.size,
                it.unanswered.size
            ),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
    }
    NetworkFacts(state)
    Text(
        stringResource(R.string.network_scan_limits),
        style = MaterialTheme.typography.bodySmall,
        color = SecureXTheme.colors.muted
    )
    if (state.snapshot?.policyVersion != state.summary?.policyVersion) {
        Text(
            stringResource(HealthR.string.redesign_policy_changed),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
    }
}
