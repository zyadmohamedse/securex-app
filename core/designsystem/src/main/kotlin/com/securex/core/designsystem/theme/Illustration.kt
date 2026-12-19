package com.securex.core.designsystem.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.securex.core.designsystem.R

/** One surface family for the Home illustration, tool panels, and result sheets. */
@Immutable
data class IllustrationPalette(
    val background: Color,
    val title: Color,
    val supporting: Color,
    val metadata: Color,
    val secondary: Color,
    val inset: Color,
    val outline: Color,
    val glyph: Color,
    val highlight: Color,
    val badge: Color,
    @DrawableRes val orbit: Int
) {
    // The button gradient stays gold. Accent text needs different ink on light surfaces.
    val actionHighlight = Color(0xFFFFDA67)
}

private val night = IllustrationPalette(
    background = Color(0xFF111C39),
    title = Color.White,
    supporting = Color(0xFFDEEBFF),
    metadata = Color(0xFFC4CFEA),
    secondary = Color(0xFF1D2945),
    inset = Color(0xFF111C39),
    outline = Color(0xFF53607B),
    glyph = Color(0xFF71D9F4),
    highlight = Color(0xFFFFDA67),
    badge = Color.White.copy(alpha = .10f),
    orbit = R.drawable.sx_art_orbit
)

private val daylight = IllustrationPalette(
    background = Color(0xFFE6F0FF),
    title = Color(0xFF102346),
    supporting = Color(0xFF2D4263),
    metadata = Color(0xFF415572),
    secondary = Color.White,
    inset = Color.White,
    outline = Color(0xFF94ADD4),
    glyph = Color(0xFF005587),
    highlight = Color(0xFF204BA2),
    badge = Color.White.copy(alpha = .68f),
    orbit = R.drawable.sx_art_orbit_light
)

val SecureXColors.illustration: IllustrationPalette
    get() = if (isDark) night else daylight

val illustrationColors: IllustrationPalette
    @Composable @ReadOnlyComposable
    get() = SecureXTheme.colors.illustration

enum class ToolTint(private val light: Color, private val dark: Color) {
    LINK(Color(0xFFBCD8FF), Color(0xFF213E78)),
    QR(Color(0xFFB8E7F6), Color(0xFF414960)),
    MESSAGE(Color(0xFFDBCEFF), Color(0xFF493384)),
    PACKAGE(Color(0xFFFFDCA6), Color(0xFF61402C)),
    CONCERN(Color(0xFFFFCDDA), Color(0xFF702D46)),
    CONFIRMED(Color(0xFFACECD9), Color(0xFF105450)),
    INCONCLUSIVE(Color(0xFFD4D7F2), Color(0xFF393E62));

    fun startFor(palette: SecureXColors): Color = if (palette.isDark) dark else light

    val start: Color
        @Composable @ReadOnlyComposable
        get() = startFor(SecureXTheme.colors)
}

val SecureXColors.toolBase: Color
    get() = if (isDark) Color(0xFF172039) else Color(0xFFF1F6FF)
