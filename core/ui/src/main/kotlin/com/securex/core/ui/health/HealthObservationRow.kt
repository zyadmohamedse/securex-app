package com.securex.core.ui.health

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.ui.R

val HealthCheckId.icon: Int get() = when (this) {
    HealthCheckId.SECURE_LOCK, HealthCheckId.STORAGE_ENCRYPTION -> SecureXIcons.Lock
    HealthCheckId.WIFI_SECURITY -> SecureXIcons.Wifi
    HealthCheckId.VPN_STATE -> SecureXIcons.Shield
    HealthCheckId.PRIVATE_DNS -> SecureXIcons.Eye
    HealthCheckId.NETWORK_PROXY -> SecureXIcons.Link
    HealthCheckId.CAPTIVE_PORTAL -> SecureXIcons.Link
    HealthCheckId.VALIDATED_CONNECTIVITY -> SecureXIcons.Globe
    HealthCheckId.APP_PERMISSION_GRANTS -> SecureXIcons.Camera
    HealthCheckId.APP_SPECIAL_CAPABILITIES -> SecureXIcons.Apps
    HealthCheckId.APP_INSTALL_SOURCE -> SecureXIcons.Database
    HealthCheckId.DEVELOPER_OPTIONS, HealthCheckId.USB_DEBUGGING -> SecureXIcons.Settings
    else -> SecureXIcons.DevicePhone
}

/** Compact observed fact. Explanations expand in place; unavailable is never shown as passing. */
@Composable
fun HealthObservationRow(
    check: HealthCheck,
    busy: Boolean = false,
    onIssue: (() -> Unit)? = null,
    compact: Boolean = false,
    icon: Int = check.id.icon
) {
    var expanded by remember(check.id) { mutableStateOf(false) }
    val tone = (
        if (check.id == HealthCheckId.CAPTIVE_PORTAL ||
            check.id == HealthCheckId.VALIDATED_CONNECTIVITY
        ) {
            Tone.INFO
        } else if (compact && check.id == HealthCheckId.DEVELOPER_OPTIONS &&
            check.outcome == CheckOutcome.PASS
        ) {
            Tone.NEUTRAL
        } else {
            check.outcome.tone
        }
        ).colors()
    val status = checkStatus(check)
    val description =
        stringResource(if (expanded) R.string.redesign_expanded else R.string.redesign_collapsed)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().semantics { stateDescription = description }
                .clickable(role = Role.Button) { expanded = !expanded }
                .heightIn(min = if (compact) 65.dp else 0.dp)
                .padding(
                    horizontal = if (compact) 12.dp else 0.dp,
                    vertical = if (compact) 7.dp else 10.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(
                    if (compact) 36.dp else 40.dp
                ).background(tone.container, SecureXShapes.control),
                Alignment.Center
            ) {
                if (busy) {
                    SecureXScanSweep(
                        Modifier.size(24.dp).progressSemantics(),
                        tone.accent
                    )
                } else {
                    Icon(
                        painterResource(icon),
                        null,
                        Modifier.size(22.dp),
                        tint = tone.accent
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(check.id.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = SecureXTheme.colors.ink
                )
                Text(
                    stringResource(
                        if (busy) R.string.health_reading else R.string.health_status_value,
                        status
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (busy || compact) SecureXTheme.colors.muted else tone.accent
                )
            }
            when {
                !compact || expanded -> Icon(
                    painterResource(
                        if (expanded) SecureXIcons.Info else SecureXIcons.ChevronForward
                    ),
                    null,
                    Modifier.size(18.dp),
                    tint = SecureXTheme.colors.muted
                )

                check.outcome == CheckOutcome.WARNING || check.outcome == CheckOutcome.FAIL -> Text(
                    stringResource(R.string.health_review),
                    Modifier.background(
                        tone.container,
                        SecureXShapes.control
                    ).padding(horizontal = 9.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = tone.accent
                )

                check.id == HealthCheckId.SECURE_LOCK && check.outcome == CheckOutcome.PASS -> Icon(
                    painterResource(SecureXIcons.Check),
                    null,
                    Modifier.size(16.dp),
                    tint = tone.accent
                )
            }
        }
        if (expanded) {
            Text(
                stringResource(check.id.bodyRes),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
            if (onIssue !=
                null
            ) {
                SecureXSecondaryButton(stringResource(R.string.health_issue_detail), onIssue)
            }
        }
    }
}
