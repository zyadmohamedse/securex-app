package com.securex.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.securex.core.designsystem.theme.SecureXColors
import com.securex.core.designsystem.theme.SecureXTheme

/** Semantic color pairs. Every tone is always shown together with text, never color alone. */
enum class Tone { POSITIVE, CAUTION, REVIEW, INFO, NEUTRAL, BRAND }

/** [accent] is used for icons and text on [container], so it always meets WCAG contrast (≥ 4.5:1). */
data class ToneColors(val container: Color, val accent: Color)

@Composable
fun Tone.colors(): ToneColors = colors(SecureXTheme.colors)

/** Pure mapping also used by contrast regression tests. */
internal fun Tone.colors(c: SecureXColors): ToneColors = when (this) {
    Tone.POSITIVE -> ToneColors(c.mint, c.greenText)
    Tone.CAUTION -> ToneColors(c.amberSoft, c.amberText)
    Tone.REVIEW -> ToneColors(c.coralSoft, c.coralText)
    Tone.INFO -> ToneColors(c.sky, c.blueText)
    Tone.NEUTRAL -> ToneColors(c.canvas, c.muted)
    Tone.BRAND -> ToneColors(c.garnetSoft, c.garnetText)
}
