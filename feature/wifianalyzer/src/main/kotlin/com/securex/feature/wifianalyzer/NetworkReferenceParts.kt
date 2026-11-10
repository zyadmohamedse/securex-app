package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun NetworkBadge(text: String, modifier: Modifier = Modifier) {
    val c = SecureXTheme.colors
    Text(
        text,
        modifier.clip(SecureXShapes.control).border(1.dp, c.goldText, SecureXShapes.control)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        color = c.goldText,
        style = MaterialTheme.typography.labelMedium
    )
}

@Composable
internal fun NetworkMasterRule(
    active: Boolean,
    enabled: Boolean,
    title: String,
    supporting: String,
    localVpnChip: Boolean = false,
    onChange: (Boolean) -> Unit
) {
    val c = SecureXTheme.colors
    Row(
        Modifier.clip(SecureXShapes.control).background(c.paper)
            .border(1.dp, c.line, SecureXShapes.control)
            .toggleable(active, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 72.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (localVpnChip) {
            Row(
                Modifier.clip(SecureXShapes.control).background(c.mint).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    painterResource(SecureXIcons.Shield),
                    null,
                    Modifier.size(18.dp),
                    tint = c.greenText
                )
                Text(supporting, style = MaterialTheme.typography.labelSmall, color = c.greenText)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
            if (!localVpnChip) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
        if (!localVpnChip) {
            Text(
                stringResource(
                    if (active) R.string.network_ref_enabled else R.string.network_ref_disabled
                ),
                style = MaterialTheme.typography.labelMedium,
                color = c.ink
            )
        }
        Switch(
            checked = active,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = c.gold, checkedThumbColor = c.paper,
                uncheckedTrackColor = c.line, uncheckedThumbColor = c.paper,
                uncheckedBorderColor = c.muted,
                disabledCheckedTrackColor = c.gold, disabledCheckedThumbColor = c.paper,
                disabledUncheckedTrackColor = c.line, disabledUncheckedThumbColor = c.paper,
                disabledUncheckedBorderColor = c.muted
            )
        )
    }
}
