package com.securex.core.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.securex.core.designsystem.theme.DarkSecureXColors
import com.securex.core.designsystem.theme.LightSecureXColors
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustration
import com.securex.core.designsystem.theme.toolBase
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class ToneContrastTest {
    @Test fun devicePanelTextAndBadgesRemainLegibleAcrossTheGradient() {
        listOf(LightSecureXColors, DarkSecureXColors).forEach { palette ->
            val panel = palette.illustration
            val stops = ToolTint.entries.map { it.startFor(palette) } +
                listOf(panel.background, palette.toolBase, panel.inset, panel.secondary)
            stops.forEach { stop ->
                assertContrast("panel title", panel.title, stop)
                assertContrast("panel body", panel.supporting, stop)
                assertContrast("panel metadata", panel.metadata, stop)
                assertContrast("panel glyph", panel.glyph, stop)
                assertContrast("panel highlight", panel.highlight, stop)
                val chip = panel.badge.compositeOver(stop)
                assertContrast("panel badge", panel.title, chip)
                assertContrast("badge glyph", panel.supporting, chip)
            }
        }
    }

    @Test fun `all semantic accents support normal text in both themes`() {
        listOf(LightSecureXColors, DarkSecureXColors).forEach { palette ->
            Tone.entries.forEach { tone ->
                val pair = tone.colors(palette)
                assertContrast("$tone dark=${palette.isDark}", pair.accent, pair.container)
            }
            assertContrast("finding", palette.ink, palette.coralSoft)
            assertContrast("steps", palette.ink, palette.amberSoft)
            assertContrast("optional", palette.ink, palette.sky)
            assertContrast("saved reading", palette.ink, palette.mint)
            assertContrast("completed", palette.greenText, palette.canvas)
            assertContrast("primary", palette.onBrand, palette.brand)
            assertContrast("lead", palette.onGold, palette.gold)
            assertContrast("header", palette.onDeepMuted, palette.deep)
            assertContrast("supporting", palette.muted, palette.paper)
            assertContrast("gold highlight", palette.onGold, palette.illustration.actionHighlight)
            assertContrast("timeline", palette.muted, palette.sky)
            assertContrast("earlier", palette.muted, palette.amberSoft)
            assertContrast("date", palette.illustration.metadata, palette.illustration.background)
            assertContrast("body", palette.illustration.supporting, palette.illustration.background)
            assertContrast("results", palette.illustration.title, palette.illustration.secondary)
            val switch = switchIndicatorColors(palette)
            assertContrast("switch ON thumb", switch.checkedThumb, switch.checkedTrack)
            assertContrast("switch OFF thumb", switch.uncheckedThumb, switch.uncheckedTrack)
            assertContrast("switch OFF outline", switch.uncheckedBorder, switch.uncheckedTrack)
            for (selected in listOf(false, true)) {
                for (rail in listOf(false, true)) {
                    val pair = navigationColors(palette, selected, rail)
                    assertContrast(
                        "navigation selected=$selected rail=$rail",
                        pair.text,
                        pair.surface
                    )
                }
            }
            val toolbar = toolbarColors(palette)
            assertContrast("settings toolbar", toolbar.text, toolbar.surface)
        }
    }

    private fun assertContrast(name: String, foreground: Color, background: Color) {
        val a = luminance(foreground)
        val b = luminance(background)
        val ratio = (max(a, b) + 0.05) / (min(a, b) + 0.05)
        assertTrue("$name contrast=$ratio", ratio >= 4.5)
    }

    private fun luminance(color: Color): Double {
        fun linear(channel: Float): Double = channel.toDouble().let {
            if (it <= 0.04045) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }
}
