package com.securex.feature.wifianalyzer

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as HealthR

/** Optional manual instructions: no completion tracking and no contribution to scan results. */
@Composable
internal fun NetworkCodeAdditional() {
    SecureXNote(SecureXIcons.Shield, stringResource(R.string.code_network_manual))
    var encryptionOpen by rememberSaveable { mutableStateOf(true) }
    SecureXDisclosure(
        title = stringResource(R.string.code_network_encryption),
        icon = SecureXIcons.Wifi,
        expanded = encryptionOpen,
        onToggle = { encryptionOpen = !encryptionOpen },
        stateLabel = stringResource(
            if (encryptionOpen) {
                HealthR.string.redesign_expanded
            } else {
                HealthR.string.redesign_collapsed
            }
        )
    ) {
        listOf(
            R.string.code_network_step_one,
            R.string.code_network_step_two,
            R.string.code_network_step_three
        ).forEach {
            Text(
                stringResource(it),
                style = MaterialTheme.typography.bodyMedium,
                color = SecureXTheme.colors.ink
            )
        }
        CodeNetworkText(R.string.code_network_fallback)
    }
    listOf(
        R.string.network_router_updates to R.string.network_router_updates_body,
        R.string.network_router_admin to R.string.network_router_admin_body
    ).forEach { (title, body) ->
        var open by rememberSaveable(title) { mutableStateOf(false) }
        SecureXDisclosure(
            title = stringResource(title),
            expanded = open,
            onToggle = { open = !open },
            stateLabel = stringResource(
                if (open) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
            )
        ) { CodeNetworkText(body) }
    }
    SecureXCard { CodeNetworkText(R.string.code_network_manual_scope) }
}
