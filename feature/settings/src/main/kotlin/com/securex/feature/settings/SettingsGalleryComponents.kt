package com.securex.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun SettingsSectionTitle(title: String, onOpen: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth()
            .then(
                if (onOpen == null) {
                    Modifier
                } else {
                    Modifier.heightIn(min = MinTouchTarget)
                        .clickable(role = Role.Button, onClick = onOpen)
                }
            )
            .padding(top = 5.dp, bottom = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            color = SecureXTheme.colors.ink
        )
        if (onOpen != null) SettingsEndIcon(SecureXIcons.ChevronForward)
    }
}

@Composable
internal fun SettingsRow(
    icon: Int,
    title: String,
    supporting: String? = null,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.titleSmall.copy(lineHeight = 1.5.em),
    tone: Tone = Tone.INFO,
    inset: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = SecureXTheme.colors
    val action = if (onClick != null) {
        Modifier.clickable(role = Role.Button, enabled = enabled, onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier.fillMaxWidth().heightIn(min = 60.dp).then(action)
            .padding(horizontal = if (inset) 12.dp else 0.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val palette = tone.colors()
        Box(
            Modifier.size(42.dp).background(palette.container, SecureXShapes.control),
            Alignment.Center
        ) {
            Icon(painterResource(icon), null, Modifier.size(23.dp), tint = palette.accent)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = titleStyle, color = if (enabled) colors.ink else colors.muted)
            if (supporting != null) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 1.63.em),
                    color = colors.muted
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            SettingsEndIcon(SecureXIcons.ChevronForward)
        }
    }
}

@Composable
internal fun SettingsEndIcon(icon: Int) {
    Icon(painterResource(icon), null, Modifier.size(16.dp), tint = SecureXTheme.colors.muted)
}

@Composable
internal fun SettingsExpansionIcon(expanded: Boolean) {
    Icon(
        painterResource(SecureXIcons.ChevronDown),
        null,
        Modifier.size(18.dp).rotate(if (expanded) 180f else 0f),
        tint = SecureXTheme.colors.muted
    )
}

@Composable
internal fun SettingsDivider() {
    HorizontalDivider(color = SecureXTheme.colors.line)
}

@Composable
internal fun SettingsChoiceRow(
    icon: Int,
    title: String,
    supporting: String?,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit
) {
    val colors = SecureXTheme.colors
    SettingsRow(
        icon,
        title,
        supporting,
        modifier = Modifier.selectable(
            selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onSelect
        ),
        enabled = enabled,
        trailing = {
            val shape = SecureXShapes.pill
            Box(
                Modifier.size(21.dp)
                    .background(if (selected) colors.gold else colors.canvas, shape)
                    .border(1.5.dp, if (selected) colors.goldText else colors.muted, shape),
                Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        painterResource(SecureXIcons.Check),
                        null,
                        Modifier.size(13.dp),
                        tint = colors.onGold
                    )
                }
            }
        }
    )
}

@Composable
internal fun SettingsSegments(
    labels: List<String>,
    selected: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit
) {
    val colors = SecureXTheme.colors
    val largeText = LocalDensity.current.fontScale > 1.3f
    val option: @Composable (Int, Modifier) -> Unit = { index, modifier ->
        val active = selected == index
        Box(
            modifier.heightIn(min = MinTouchTarget).clip(SecureXShapes.small)
                .selectable(active, enabled = enabled, role = Role.RadioButton) { onSelect(index) }
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 40.dp)
                    .background(if (active) colors.line else Color.Transparent, SecureXShapes.small)
                    .padding(horizontal = 5.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (active) {
                        Icon(
                            painterResource(SecureXIcons.Check),
                            null,
                            Modifier.size(16.dp),
                            tint = colors.ink
                        )
                    }
                    Text(
                        labels[index],
                        style = MaterialTheme.typography.labelLarge.copy(lineHeight = 1.3.em),
                        color = if (active) colors.ink else colors.muted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
    val panel = Modifier.fillMaxWidth().background(colors.paper, SecureXShapes.control)
        .selectableGroup().padding(horizontal = 4.dp)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (largeText || maxWidth < 264.dp) {
            Column(panel) {
                labels.indices.forEach { option(it, Modifier.fillMaxWidth()) }
            }
        } else {
            Row(
                panel,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                labels.indices.forEach { option(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun SettingsNote(
    icon: Int,
    text: String,
    background: Color = Color.Transparent,
    foreground: Color = SecureXTheme.colors.muted
) {
    val colored = background != Color.Transparent
    Row(
        Modifier.fillMaxWidth().background(background, SecureXShapes.control)
            .padding(horizontal = if (colored) 12.dp else 1.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            painterResource(icon),
            null,
            Modifier.padding(top = 1.dp).size(18.dp),
            tint = foreground
        )
        Text(
            text,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 1.62.em),
            color = foreground
        )
    }
}
