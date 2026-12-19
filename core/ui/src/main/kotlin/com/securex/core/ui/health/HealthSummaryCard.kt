package com.securex.core.ui.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXLeadCard
import com.securex.core.designsystem.component.SecureXMetric
import com.securex.core.designsystem.component.SecureXMetrics
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R
import java.text.DateFormat
import java.util.Date
@Composable
fun HealthSummaryCard(
    state: HealthUiState,
    domain: SecurityDomain? = null,
    limitations: String = stringResource(R.string.health_limits),
    framed: Boolean = true,
    brief: Boolean = false
) {
    var details by rememberSaveable { mutableStateOf(false) }
    val summary = state.summary
    val cardContent: @Composable ColumnScope.() -> Unit = {
        HealthCoverageStrip(state, domain)
        if (!brief) {
            SecureXDisclosure(
                stringResource(R.string.redesign_coverage_details),
                details,
                {
                    details = !details
                },
                stringResource(
                    if (details) R.string.redesign_expanded else R.string.redesign_collapsed
                )
            ) {
                Text(
                    limitations,
                    color = SecureXTheme.colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
                summary?.let {
                    Text(
                        stringResource(R.string.health_policy, it.policyVersion),
                        color = SecureXTheme.colors.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                state.snapshot?.takeIf { it.policyVersion != summary?.policyVersion }?.let {
                    Text(
                        stringResource(R.string.health_recorded_policy, it.policyVersion),
                        color = SecureXTheme.colors.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
    if (framed) {
        SecureXCard(content = cardContent)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm), content = cardContent)
    }
}

@Composable
fun HealthCheckList(
    state: HealthUiState,
    onIssue: (String) -> Unit,
    domain: SecurityDomain? = null
) {
    if (state.snapshot == null) return
    var expanded by rememberSaveable { mutableStateOf(false) }
    SecureXDisclosure(
        stringResource(R.string.redesign_observations),
        expanded,
        {
            expanded = !expanded
        },
        stringResource(if (expanded) R.string.redesign_expanded else R.string.redesign_collapsed)
    ) {
        state.assessment?.readings.orEmpty().filter {
            domain == null || it.id.domain == domain
        }.sortedBy { it.id.ordinal }.forEach { check ->
            val issue = state.assessment?.visible?.firstOrNull {
                it.issue.checkId == check.id
            }?.issue
            HealthObservationRow(
                check,
                busy = state.busy,
                onIssue = issue?.let {
                    { onIssue(it.id) }
                }
            )
        }
    }
}
