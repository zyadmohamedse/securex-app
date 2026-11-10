package com.securex.core.designsystem.component

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.securex.core.designsystem.theme.SecureXColors
import com.securex.core.designsystem.theme.SecureXTheme

internal data class SwitchIndicatorColors(
    val checkedThumb: Color,
    val checkedTrack: Color,
    val uncheckedThumb: Color,
    val uncheckedTrack: Color,
    val uncheckedBorder: Color
)

internal fun switchIndicatorColors(palette: SecureXColors) = SwitchIndicatorColors(
    checkedThumb = palette.onBrand,
    checkedTrack = palette.brand,
    uncheckedThumb = palette.ink,
    uncheckedTrack = palette.paper,
    uncheckedBorder = palette.muted
)

/** Passive illustration: the enclosing labeled toggleable row owns interaction and semantics. */
@Composable
fun SecureXSwitchIndicator(checked: Boolean, enabled: Boolean) {
    val colors = switchIndicatorColors(SecureXTheme.colors)
    Switch(
        checked = checked,
        onCheckedChange = null,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.checkedThumb,
            checkedTrackColor = colors.checkedTrack,
            checkedBorderColor = colors.checkedTrack,
            uncheckedThumbColor = colors.uncheckedThumb,
            uncheckedTrackColor = colors.uncheckedTrack,
            uncheckedBorderColor = colors.uncheckedBorder
        )
    )
}
