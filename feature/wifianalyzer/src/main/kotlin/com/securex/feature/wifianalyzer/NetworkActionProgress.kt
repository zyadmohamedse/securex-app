package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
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
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.RouterService
import com.securex.core.ui.health.HealthUiState

/** These are real work stages, not one delayed animation per cheaply read Android flag. */
@Composable
internal fun NetworkActionProgress(state: HealthUiState, session: NetworkTestSession) {
    val online = session.busy && session.consented
    val router = session.busy && session.routerAuthorized
    SecureXCard {
        val localDone = session.work == NetworkWork.HTTPS || session.work == NetworkWork.ROUTER
        WorkRow(R.string.network_action_local_stage, active = !localDone, completed = localDone)
        if (router) {
            WorkRow(
                R.string.network_ref_router_services,
                active = session.work == NetworkWork.ROUTER,
                completed = session.work == NetworkWork.HTTPS,
                detail = if (session.work ==
                    NetworkWork.ROUTER
                ) {
                    session.routerActive?.title
                } else {
                    null
                }
            )
        }
        if (online) {
            WorkRow(
                R.string.network_action_https,
                active =
                    session.work == NetworkWork.HTTPS,
                completed = false
            )
        }
        if (state.progress?.saving == true) {
            Text(
                stringResource(R.string.network_scan_saving),
                color = SecureXTheme.colors.muted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun WorkRow(title: Int, active: Boolean, completed: Boolean, detail: Int? = null) {
    Row(
        Modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (active) {
            CircularProgressIndicator(
                Modifier.size(24.dp),
                color = SecureXTheme.colors.goldText,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                painterResource(if (completed) SecureXIcons.Check else SecureXIcons.Clock),
                null,
                Modifier.size(24.dp),
                // Read completion is not a successful security test.
                tint = SecureXTheme.colors.muted
            )
        }
        Column {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleSmall,
                color = SecureXTheme.colors.ink
            )
            Text(
                stringResource(
                    detail ?: when {
                        active -> R.string.network_scan_reading
                        completed -> R.string.network_action_read_done
                        else -> R.string.network_scan_waiting
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
    }
}
