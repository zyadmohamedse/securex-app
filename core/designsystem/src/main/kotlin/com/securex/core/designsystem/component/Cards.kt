package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
/** The gold "lead card": the one current priority on a screen. */
@Composable
fun SecureXLeadCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(SecureXShapes.hero)
            .background(SecureXTheme.colors.gold)
            .padding(SecureXSpacing.page),
        verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xs),
        content = content
    )
}

private val LocalRowGroupFrame = staticCompositionLocalOf<Boolean?> { null }

/** One enclosing surface; grouped rows do not draw repeated card borders. */
@Composable
fun SecureXListGroup(
    modifier: Modifier = Modifier,
    framed: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val frame = if (framed) {
        Modifier.clip(SecureXShapes.card)
            .background(SecureXTheme.colors.paper)
            .border(1.dp, SecureXTheme.colors.line, SecureXShapes.card)
    } else {
        Modifier
    }
    Column(modifier.fillMaxWidth().then(frame)) {
        CompositionLocalProvider(LocalRowGroupFrame provides framed) { content() }
    }
}

@Composable
fun SecureXListDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(
            horizontal = if (LocalRowGroupFrame.current ==
                false
            ) {
                0.dp
            } else {
                SecureXSpacing.md
            }
        ),
        color = SecureXTheme.colors.line
    )
}

/**
 * A full-width row: tinted icon chip, title, optional supporting text, and a forward chevron
 * when it is clickable. In Arabic the whole row mirrors automatically.
 */
@Composable
fun SecureXNavRow(
    icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    tone: Tone = Tone.NEUTRAL,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
    plainIcon: Boolean = false,
    endIcon: Int = SecureXIcons.ChevronForward,
    trailing: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null
) {
    val tones = tone.colors()
    val groupFrame = LocalRowGroupFrame.current
    val frame = if (groupFrame != null) {
        Modifier
    } else {
        Modifier.clip(SecureXShapes.card).background(SecureXTheme.colors.paper)
            .border(1.dp, SecureXTheme.colors.line, SecureXShapes.card)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 56.dp else 72.dp)
            .then(frame)
            .then(
                if (onClick !=
                    null
                ) {
                    Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(
                horizontal = if (groupFrame == false) 2.dp else SecureXSpacing.md,
                vertical = SecureXSpacing.sm
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)
    ) {
        if (leading != null) {
            leading()
        } else if (plainIcon) {
            Icon(painterResource(icon), null, Modifier.size(22.dp), tint = SecureXTheme.colors.ink)
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(SecureXShapes.control)
                    .background(tones.container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = tones.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = SecureXTheme.colors.ink
            )
            if (supporting != null) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted
                )
            }
        }
        trailing?.invoke()
        if (onClick != null) {
            Icon(
                painterResource(endIcon),
                contentDescription = null,
                tint = SecureXTheme.colors.faint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** A tinted information note: coverage limits, uncertainty, privacy explanations. */
@Composable
fun SecureXNote(
    icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    tone: Tone = Tone.INFO
) {
    val tones = tone.colors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SecureXShapes.card)
            .background(tones.container)
            .padding(SecureXSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(SecureXShapes.control)
                .background(SecureXTheme.colors.paper),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = tones.accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = tones.accent)
            if (body != null) {
                Text(body, style = MaterialTheme.typography.bodySmall, color = tones.accent)
            }
        }
    }
}

/** Expose the start of a new group to heading navigation. */
@Composable
fun SecureXSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = SecureXTheme.colors.ink,
        modifier = modifier.semantics { heading() }
    )
}

/**
 * One option in a single-choice list (Language, Appearance). The selected card gets a colored
 * border and a check mark; screen readers announce it as a selected radio button.
 */
@Composable
fun SecureXChoiceCard(
    icon: Int,
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    tone: Tone = Tone.NEUTRAL,
    enabled: Boolean = true
) {
    val colors = SecureXTheme.colors
    val tones = tone.colors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SecureXShapes.card)
            .background(colors.paper)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.greenText else colors.line,
                shape = SecureXShapes.card
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                onClick = onSelect,
                role = Role.RadioButton
            )
            .heightIn(min = MinTouchTarget)
            .padding(SecureXSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(SecureXShapes.control)
                .background(tones.container),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = tones.accent,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = colors.ink)
            if (supporting != null) {
                Text(supporting, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            }
        }
        if (selected) {
            Icon(
                painterResource(SecureXIcons.Check),
                contentDescription = null,
                tint = colors.greenText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
