package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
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
    mirrorActiveThumb: Boolean = false,
    icon: Int = SecureXIcons.Shield,
    scanOption: Boolean = false,
    onChange: (Boolean) -> Unit
) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth()
            .toggleable(active, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!localVpnChip) {
            Icon(painterResource(icon), null, Modifier.size(24.dp), tint = c.ink)
        }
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
        val layout = LocalLayoutDirection.current
        CompositionLocalProvider(
            LocalLayoutDirection provides
                if (mirrorActiveThumb &&
                    layout == LayoutDirection.Rtl
                ) {
                    LayoutDirection.Ltr
                } else {
                    layout
                }
        ) {
            Switch(
                checked = active,
                onCheckedChange = null,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = if (scanOption) c.green else c.gold,
                    checkedThumbColor = c.paper,
                    uncheckedTrackColor = c.line, uncheckedThumbColor = c.paper,
                    uncheckedBorderColor = c.muted,
                    disabledCheckedTrackColor = c.gold, disabledCheckedThumbColor = c.paper,
                    disabledUncheckedTrackColor = c.line, disabledUncheckedThumbColor = c.paper,
                    disabledUncheckedBorderColor = c.muted
                )
            )
        }
    }
}

@Composable
internal fun GalleryToolRow(
    icon: Int,
    title: Int,
    supporting: Int? = null,
    manual: Boolean = false,
    onClick: () -> Unit
) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().clickable(
            role = Role.Button,
            onClick = onClick
        ).heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Icon(painterResource(icon), null, Modifier.size(23.dp), tint = c.ink)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall, color = c.ink)
            if (supporting != null) {
                Text(
                    stringResource(supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
        if (manual) {
            Text(
                stringResource(R.string.tools_manual),
                Modifier.background(
                    c.amberSoft,
                    SecureXShapes.control
                ).padding(horizontal = 7.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelMedium,
                color = c.amberText
            )
        }
        Icon(painterResource(SecureXIcons.ChevronForward), null, Modifier.size(16.dp), tint = c.ink)
    }
}
