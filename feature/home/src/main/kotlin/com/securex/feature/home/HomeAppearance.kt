package com.securex.feature.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXColors

// The Home reference uses narrower gutters and warmer surfaces than the feature roots.
internal val HomeGutter = 14.dp

internal val SecureXColors.homeCanvas: Color
    get() = if (isDark) canvas else Color(0xFFFAF7F3)

internal val SecureXColors.homeSummary: Color
    get() = if (isDark) lerp(canvas, paper, 0.62f) else Color(0xFFFBF4E9)

internal val SecureXColors.homeReading: Color
    get() = if (isDark) paper else Color(0xFFFEFCFA)

internal val SecureXColors.homeUtility: Color
    get() = if (isDark) lerp(paper, line, 0.12f) else Color(0xFFFEFEFD)

internal val SecureXColors.homeIconTile: Color
    get() = if (isDark) lerp(paper, line, 0.34f) else Color(0xFFF6F0E6)

internal val SecureXColors.homeAction: Color
    get() = if (isDark) gold else Color(0xFFFEBF35)

internal val SecureXColors.homeGlyphAccent: Color
    get() = if (isDark) amber else Color(0xFFFCB220)

internal val SecureXColors.homeActionOutline: Color
    get() = lerp(line, muted, 0.53f)
