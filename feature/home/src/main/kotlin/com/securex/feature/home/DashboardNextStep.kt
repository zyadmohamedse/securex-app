package com.securex.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.titleRes

/** Formats the first retained observation without assigning a new priority or resolving it. */
@Composable
internal fun DashboardNextStep(
    state: HealthUiState,
    onDevice: () -> Unit,
    onNetwork: () -> Unit,
    onAppAccess: () -> Unit = onDevice
) {
    val issue = state.snapshot?.issues?.firstOrNull { it.status == IssueStatus.OPEN } ?: return
    val check = issue.checkId ?: return
    val network = issue.domain == SecurityDomain.NETWORK
    val appAccess = issue.domain in setOf(SecurityDomain.PRIVACY, SecurityDomain.APPLICATION_TRUST)
    val tone = Tone.REVIEW.colors()
    Surface(
        onClick = when {
            network -> onNetwork
            appAccess -> onAppAccess
            else -> onDevice
        },
        color = tone.container,
        shape = RoundedCornerShape(13.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(
                    when {
                        network -> SecureXIcons.Wifi
                        appAccess -> SecureXIcons.Apps
                        else -> SecureXIcons.Lock
                    }
                ),
                null,
                Modifier.size(20.dp),
                tint = tone.accent
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(check.titleRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = tone.accent
                )
                Text(
                    stringResource(
                        when {
                            network -> R.string.home_fidelity_review_network
                            appAccess -> R.string.home_review_app_access
                            else -> R.string.home_fidelity_review_device
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = tone.accent
                )
                Text(
                    stringResource(
                        R.string.home_finding_observed,
                        "\u2066${secureXDateTime(issue.observedAtMillis)}\u2069"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = tone.accent
                )
            }
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(20.dp),
                tint = tone.accent
            )
        }
    }
}
