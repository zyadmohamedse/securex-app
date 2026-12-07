package com.securex.feature.wifianalyzer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.health.HealthUiState

/** These are real work stages, not one delayed animation per cheaply read Android flag. */
@Composable
internal fun NetworkActionProgress(state: HealthUiState, session: NetworkTestSession) {
    val online = session.busy && session.consented
    val router = session.busy && session.routerAuthorized
    Column(Modifier.fillMaxWidth()) {
        val localDone = session.work == NetworkWork.HTTPS || session.work == NetworkWork.ROUTER
        NetworkWorkRow(
            R.string.network_action_local_stage,
            active = !localDone,
            completed = localDone
        )
        if (router) {
            HorizontalDivider(color = SecureXTheme.colors.line)
            NetworkWorkRow(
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
            HorizontalDivider(color = SecureXTheme.colors.line)
            NetworkWorkRow(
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
internal fun NetworkWorkRow(
    title: Int,
    active: Boolean,
    completed: Boolean,
    detail: Int? = null,
    icon: Int? = null
) {
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = 59.dp
        ).padding(vertical = 9.dp).semantics(mergeDescendants = true) {
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val c = SecureXTheme.colors
        val symbol = icon ?: when (title) {
            R.string.network_action_https -> SecureXIcons.Lock
            R.string.network_ref_router_services -> SecureXIcons.Settings
            else -> SecureXIcons.Wifi
        }
        Icon(
            painterResource(symbol),
            null,
            Modifier.size(24.dp),
            tint = if (active) c.goldText else c.muted
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp),
                color = SecureXTheme.colors.ink
            )
            Text(
                stringResource(
                    detail ?: when (title) {
                        R.string.network_action_https -> R.string.network_scan_short_https
                        R.string.network_ref_router_services -> R.string.network_scan_short_router
                        else -> R.string.network_scan_short_local
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
        val status = when {
            active -> R.string.network_ref_scanning
            completed -> R.string.network_action_read_done
            else -> R.string.network_scan_waiting
        }
        Text(
            stringResource(status),
            modifier = if (active) {
                Modifier
                    .background(c.amberSoft, SecureXShapes.control)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            } else {
                Modifier
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (active) c.amberText else c.muted
        )
    }
}

@Composable
internal fun NetworkCancelButton(label: String, onCancel: () -> Unit) {
    val c = SecureXTheme.colors
    OutlinedButton(
        onClick = onCancel,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = SecureXShapes.control,
        border = BorderStroke(1.dp, c.line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.network_ic_stop), null, Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
