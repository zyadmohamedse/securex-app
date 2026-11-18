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
import com.securex.core.designsystem.component.SecureXMetric
import com.securex.core.designsystem.component.SecureXMetrics
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold

@Composable
internal fun InternetActivityScreen(
    firewall: FirewallState,
    onBack: () -> Unit,
    onStop: (() -> Unit)? = null,
    onApps: () -> Unit
) {
    var details by rememberSaveable { mutableStateOf(false) }
    HealthScaffold(title = stringResource(R.string.firewall_activity), onBack = onBack) {
        Text(
            stringResource(
                if (firewall.status == FirewallStatus.ACTIVE ||
                    firewall.status == FirewallStatus.UPDATING
                ) {
                    R.string.firewall_active
                } else {
                    R.string.firewall_inactive
                }
            ),
            style = MaterialTheme.typography.headlineSmall,
            color = SecureXTheme.colors.ink
        )
        SecureXMetrics(
            listOf(
                SecureXMetric(
                    compactPacketCount(firewall.discardedPackets),
                    stringResource(R.string.firewall_packets),
                    Tone.INFO
                ),
                SecureXMetric(
                    firewall.selectedPackages.size.toString(),
                    stringResource(
                        if (firewall.mode ==
                            FirewallMode.BLOCK_SELECTED
                        ) {
                            R.string.network_ref_blocked
                        } else {
                            R.string.firewall_allowed
                        }
                    )
                )
            )
        )
        if (firewall.discardedPackets > 0) {
            Text(
                stringResource(R.string.firewall_activity_observed),
                color = SecureXTheme.colors.ink
            )
        }
        Text(stringResource(R.string.firewall_activity_brief), color = SecureXTheme.colors.muted)
        if (firewall.status == FirewallStatus.ACTIVE && onStop != null) {
            SecureXSecondaryButton(stringResource(R.string.firewall_stop), onStop)
        }
        SecureXPrimaryButton(stringResource(R.string.firewall_manage), onApps)
        SecureXDisclosure(
            title = stringResource(R.string.firewall_count_scope),
            expanded = details,
            onToggle = { details = !details },
            stateLabel = stringResource(
                if (details) {
                    HealthR.string.redesign_expanded
                } else {
                    HealthR.string.redesign_collapsed
                }
            )
        ) {
            Text(
                stringResource(
                    R.string.network_repair_exact_packets,
                    firewall.discardedPackets.toString()
                ),
                color = SecureXTheme.colors.ink
            )
            Text(
                stringResource(R.string.firewall_activity_scope),
                color = SecureXTheme.colors.muted
            )
        }
    }
}
