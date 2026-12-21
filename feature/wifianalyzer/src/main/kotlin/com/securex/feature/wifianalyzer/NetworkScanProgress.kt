package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.normalizedForAssessment
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.ui.health.HealthUiState

/** The provider reads network facts together. Never invent sequential probe completion. */
@Composable
internal fun NetworkScanProgress(state: HealthUiState) {
    val groups = listOf(
        R.string.network_scan_encryption to setOf(HealthCheckId.WIFI_SECURITY),
        R.string.network_scan_connection to setOf(
            HealthCheckId.CAPTIVE_PORTAL,
            HealthCheckId.VALIDATED_CONNECTIVITY
        ),
        R.string.network_scan_optional to setOf(HealthCheckId.VPN_STATE, HealthCheckId.PRIVATE_DNS),
        R.string.network_scan_proxy_step to setOf(HealthCheckId.NETWORK_PROXY)
    )
    SecureXCard {
        groups.forEach { (title, ids) ->
            val completed = state.progress?.completed.orEmpty().filter { it.id in ids }
                .map { it.normalizedForAssessment() }
            val active = state.progress?.activeChecks?.any { it in ids } == true
            val finished = completed.map { it.id }.toSet().containsAll(ids)
            val review = completed.any {
                it.outcome == CheckOutcome.WARNING || it.outcome == CheckOutcome.FAIL
            }
            val passed = finished && HealthCheckId.WIFI_SECURITY in ids &&
                completed.all { it.outcome == CheckOutcome.PASS }
            val tone = when {
                active -> Tone.INFO
                review -> Tone.CAUTION
                passed -> Tone.POSITIVE
                else -> Tone.NEUTRAL
            }.colors()
            Row(
                Modifier.semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (active) {
                    SecureXScanSweep(
                        Modifier.size(24.dp).progressSemantics(),
                        tone.accent
                    )
                } else {
                    Icon(
                        painterResource(
                            when {
                                review -> SecureXIcons.Alert
                                passed -> SecureXIcons.Check
                                finished -> SecureXIcons.Info
                                else -> SecureXIcons.Clock
                            }
                        ),
                        null,
                        Modifier.size(24.dp),
                        tint = tone.accent
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(title),
                        style = MaterialTheme.typography.titleSmall,
                        color = SecureXTheme.colors.ink
                    )
                    Text(
                        stringResource(
                            when {
                                active -> R.string.network_scan_reading
                                review -> R.string.network_scan_needs_action
                                passed -> R.string.network_scan_passed
                                finished -> R.string.network_scan_observed
                                else -> R.string.network_scan_waiting
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = tone.accent
                    )
                }
            }
        }
        Text(
            stringResource(
                if (state.progress?.saving == true) {
                    R.string.network_scan_saving
                } else {
                    R.string.network_scan_finishing
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
    }
}
