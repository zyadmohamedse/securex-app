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
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as HealthR

/** Manual advice only. Disclosure state is not a security assessment or a completion record. */
@Composable
internal fun RouterSecurityGuide() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    SecureXDisclosure(
        title = stringResource(R.string.network_router_title),
        supporting = stringResource(R.string.network_router_subtitle),
        icon = SecureXIcons.Shield,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        stateLabel = disclosureState(expanded)
    ) {
        Text(
            stringResource(R.string.network_router_manual),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
        val advice = listOf(
            Triple(
                R.string.network_router_encryption,
                R.string.network_router_encryption_body,
                SecureXIcons.Wifi
            ),
            Triple(
                R.string.network_router_admin,
                R.string.network_router_admin_body,
                SecureXIcons.Lock
            ),
            Triple(
                R.string.network_router_updates,
                R.string.network_router_updates_body,
                SecureXIcons.Clock
            ),
            Triple(
                R.string.network_router_wps,
                R.string.network_router_wps_body,
                SecureXIcons.Shield
            ),
            Triple(
                R.string.network_router_remote,
                R.string.network_router_remote_body,
                SecureXIcons.Globe
            ),
            Triple(
                R.string.network_router_devices,
                R.string.network_router_devices_body,
                SecureXIcons.DevicePhone
            )
        )
        advice.forEach { (title, body, icon) ->
            var open by rememberSaveable(title) { mutableStateOf(false) }
            SecureXDisclosure(
                title = stringResource(title),
                expanded = open,
                onToggle = { open = !open },
                stateLabel = disclosureState(open),
                icon = icon
            ) {
                Text(
                    stringResource(body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecureXTheme.colors.ink
                )
            }
        }
    }
}

@Composable
private fun disclosureState(expanded: Boolean): String = stringResource(
    if (expanded) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
)
