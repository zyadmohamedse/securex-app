package com.securex.feature.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.DarkSecureXColors
import com.securex.core.designsystem.theme.LightSecureXColors
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.ThemeMode

@Composable
internal fun ThemeSegments(state: SettingsUiState, onTheme: (ThemeMode) -> Unit) {
    val modes = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)
    val known = !state.loading && state.error != SettingsError.READ_FAILED
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val stacked = LocalDensity.current.fontScale > 1.3f || maxWidth < 264.dp
        val option: @Composable (ThemeMode, Modifier) -> Unit = { mode, modifier ->
            val selected = known && mode == state.themeMode
            val choice = modifier.clip(SecureXShapes.control).selectable(
                selected = selected,
                enabled = state.canChange,
                role = Role.RadioButton,
                onClick = { onTheme(mode) }
            )
            val label: @Composable () -> Unit = {
                Text(
                    stringResource(mode.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.canChange) {
                        SecureXTheme.colors.ink
                    } else {
                        SecureXTheme.colors.muted
                    },
                    textAlign = TextAlign.Center
                )
            }
            if (stacked) {
                Row(
                    choice.heightIn(min = 60.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemePreview(mode, selected, Modifier.size(72.dp, 54.dp))
                    label()
                }
            } else {
                Column(
                    choice,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ThemePreview(mode, selected, Modifier.fillMaxWidth().height(90.dp))
                    label()
                }
            }
        }
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                modes.forEach { option(it, Modifier.fillMaxWidth()) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                modes.forEach { option(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ThemePreview(mode: ThemeMode, selected: Boolean, modifier: Modifier) {
    val colors = SecureXTheme.colors
    val light = LightSecureXColors.paper
    val dark = DarkSecureXColors.sky
    Box(
        modifier.clip(SecureXShapes.control).border(
            if (selected) 2.dp else 1.dp,
            if (selected) colors.gold else colors.line,
            SecureXShapes.control
        )
    ) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(if (mode == ThemeMode.DARK) dark else light)
            if (mode == ThemeMode.SYSTEM) {
                drawPath(
                    Path().apply {
                        moveTo(w * .72f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h)
                        lineTo(w * .28f, h)
                        close()
                    },
                    dark
                )
            }
            drawRoundRect(
                colors.gold,
                Offset(w * .11f, h * .14f),
                Size(w * .78f, h * .26f),
                CornerRadius(h * .08f)
            )
            repeat(3) { index ->
                drawRoundRect(
                    LightSecureXColors.muted,
                    Offset(w * .13f, h * (.54f + index * .14f)),
                    Size(w * .74f, h * .065f),
                    CornerRadius(h * .04f)
                )
            }
        }
        if (selected) {
            Box(
                Modifier.align(Alignment.BottomEnd).padding(6.dp)
                    .size(20.dp).background(colors.gold, SecureXShapes.pill),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(SecureXIcons.Check),
                    null,
                    Modifier.size(14.dp),
                    tint = colors.onGold
                )
            }
        }
    }
}
