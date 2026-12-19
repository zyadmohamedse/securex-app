package com.securex.core.ui.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain

@Composable
fun NetworkFacts(state: HealthUiState) {
    val checks = HealthCheckId.entries.filter { it.domain == SecurityDomain.NETWORK }.map { id ->
        state.progress?.completed?.firstOrNull { it.id == id }
            ?: state.assessment?.readings?.firstOrNull { it.id == id } ?: HealthCheck(
            id = id,
            availability = CapabilityAvailability.UNAVAILABLE,
            outcome = CheckOutcome.NOT_ASSESSED,
            observation = HealthObservation.UNKNOWN
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        checks.forEachIndexed { index, check ->
            if (index > 0) HorizontalDivider(color = SecureXTheme.colors.line)
            HealthObservationRow(
                check,
                busy =
                    state.progress?.activeChecks?.contains(check.id)
                        ?: (state.busy || state.loading)
            )
        }
    }
}
