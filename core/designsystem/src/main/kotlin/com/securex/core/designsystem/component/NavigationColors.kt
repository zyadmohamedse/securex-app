package com.securex.core.designsystem.component

import androidx.compose.ui.graphics.Color
import com.securex.core.designsystem.theme.SecureXColors

internal data class NavigationColors(val text: Color, val surface: Color)

internal fun toolbarColors(palette: SecureXColors): NavigationColors =
    NavigationColors(text = palette.onDeep, surface = palette.deep)

/** Actual component wiring shared with contrast tests; selection is never conveyed by color alone. */
internal fun navigationColors(
    palette: SecureXColors,
    selected: Boolean,
    rail: Boolean
): NavigationColors = when {
    rail && selected -> NavigationColors(text = palette.garnetText, surface = palette.garnetSoft)
    selected -> NavigationColors(text = palette.ink, surface = palette.paper)
    else -> NavigationColors(text = palette.faint, surface = palette.paper)
}
