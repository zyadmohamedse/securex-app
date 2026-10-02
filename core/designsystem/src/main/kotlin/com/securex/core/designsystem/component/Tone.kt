package com.securex.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.securex.core.designsystem.theme.SecureXTheme

/** Semantic color pairs. Every tone is always shown together with text, never color alone. */
enum class Tone { POSITIVE, CAUTION, REVIEW, INFO, NEUTRAL, BRAND }

data class ToneColors(val container: Color, val accent: Color)

@Composable
fun Tone.colors(): ToneColors {
    val c = SecureXTheme.colors
    return when (this) {
        Tone.POSITIVE -> ToneColors(c.mint, c.green)
        Tone.CAUTION -> ToneColors(c.amberSoft, Color(0xFFB7791F))
        Tone.REVIEW -> ToneColors(c.coralSoft, Color(0xFFC4513F))
        Tone.INFO -> ToneColors(c.cobaltSoft, c.cobalt)
        Tone.NEUTRAL -> ToneColors(c.canvas, c.muted)
        Tone.BRAND -> ToneColors(c.mint, c.brand)
    }
}
