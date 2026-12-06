package com.securex.feature.wifianalyzer

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkFacts

@Composable
internal fun NetworkScanDetails(state: HealthUiState) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    SecureXDisclosure(
        title = stringResource(R.string.network_connection_facts),
        expanded = expanded,
        onToggle = { expanded = !expanded },
        stateLabel = stringResource(
            if (expanded) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
        )
    ) {
        NetworkFacts(state.copy(snapshot = state.snapshot?.copy(checks = state.networkChecks())))
        val coverage = state.summary?.domains?.firstOrNull { it.domain == SecurityDomain.NETWORK }
        if (coverage != null) {
            Text(
                stringResource(R.string.network_scan_coverage, coverage.assessed, coverage.total),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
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
}
