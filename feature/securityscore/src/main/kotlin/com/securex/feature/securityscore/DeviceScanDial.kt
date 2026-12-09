package com.securex.feature.securityscore

import android.animation.ValueAnimator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXColors
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryGoldLine
import com.securex.core.designsystem.theme.galleryHighlight
import com.securex.core.designsystem.theme.gallerySubtle

/** The board's sweep and needle are decorative. Only provider progress advances the read. */
@Composable
internal fun DeviceScanDial(stage: Int, completed: Set<Int>, icon: Int, moving: Boolean) {
    val colors = SecureXTheme.colors
    val glyph = painterResource(icon)
    val motion = if (moving && ValueAnimator.areAnimatorsEnabled()) {
        rememberInfiniteTransition(label = "Device scan")
    } else {
        null
    }
    val sweep = motion?.animateFloat(
        initialValue = -28f,
        targetValue = 23f,
        animationSpec = infiniteRepeatable(tween(2_450), RepeatMode.Reverse),
        label = "Phone sweep"
    )
    val needle = motion?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4_000, easing = LinearEasing)),
        label = "Dial needle"
    )
    Canvas(Modifier.size(216.dp)) {
        val factor = size.minDimension / 200f
        val origin = Offset(100f, 100f)
        scale(factor, factor, pivot = Offset.Zero) {
            repeat(60) { tick ->
                val major = tick % 5 == 0
                rotate(tick * 6f, origin) {
                    drawLine(
                        colors.ink.copy(alpha = if (major) .8f else .35f),
                        Offset(100f, 9f),
                        Offset(100f, if (major) 16f else 12f)
                    )
                }
            }
            drawCircle(colors.ink.copy(alpha = .16f), 78f, center = origin, style = Stroke(1f))
            repeat(3) { index ->
                val color = when {
                    index == stage -> colors.gold
                    index in completed -> colors.muted
                    else -> colors.line
                }
                drawArc(
                    color,
                    index * 120f - 90f,
                    112f,
                    false,
                    Offset(17f, 17f),
                    Size(166f, 166f),
                    style = Stroke(5f, cap = StrokeCap.Round)
                )
            }
            rotate(needle?.value ?: 0f, origin) {
                drawCircle(colors.ink, 5.25f, Offset(100f, 17f))
                drawCircle(colors.galleryHighlight, 3.75f, Offset(100f, 17f))
            }
            translate(28f, 40.8f) {
                scale(.8f, .8f, pivot = Offset.Zero) {
                    drawHandset(colors, glyph, sweep?.value ?: 0f)
                }
            }
        }
    }
}

internal fun DrawScope.drawHandset(colors: SecureXColors, glyph: Painter, sweep: Float) {
    rotate(-9f, Offset(90f, 75f)) {
        drawRoundRect(colors.galleryHighlight, Offset(55f, 14f), Size(71f, 119f), CornerRadius(13f))
        drawRoundRect(
            colors.galleryGoldLine,
            Offset(55f, 14f),
            Size(71f, 119f),
            CornerRadius(13f),
            style = Stroke(1.8f)
        )
        drawRoundRect(colors.paper, Offset(48f, 8f), Size(71f, 119f), CornerRadius(13f))
        drawRoundRect(
            colors.ink,
            Offset(48f, 8f),
            Size(71f, 119f),
            CornerRadius(13f),
            style = Stroke(2.6f)
        )
        drawLine(colors.ink, Offset(74f, 15f), Offset(93f, 15f), 2.6f, StrokeCap.Round)
        drawLine(colors.ink, Offset(77f, 119f), Offset(90f, 119f), 2.6f, StrokeCap.Round)
        drawRoundRect(colors.gallerySubtle, Offset(55f, 24f), Size(57f, 81f), CornerRadius(7f))
        translate(66f, 33f) {
            with(glyph) { draw(Size(34.08f, 34.08f), colorFilter = ColorFilter.tint(colors.ink)) }
        }
        listOf(40f, 26f, 32f).forEachIndexed { index, length ->
            val y = 78f + index * 9f
            drawLine(colors.muted, Offset(62f, y), Offset(62f + length, y), 2.4f, StrokeCap.Round)
        }
        drawRoundRect(
            colors.gold.copy(alpha = .35f),
            Offset(38f, 65f + sweep),
            Size(91f, 10f),
            CornerRadius(3f)
        )
        val y = 75f + sweep
        drawLine(colors.goldText, Offset(36f, y), Offset(131f, y), 2.5f, StrokeCap.Round)
        drawCircle(colors.ink, 3.5f, Offset(131f, y))
        drawCircle(colors.gold, 2.5f, Offset(131f, y))
    }
    drawLine(colors.muted, Offset(32f, 38f), Offset(32f, 30f), 1.5f)
    drawLine(colors.muted, Offset(32f, 30f), Offset(40f, 30f), 1.5f)
    drawLine(colors.muted, Offset(135f, 102f), Offset(135f, 110f), 1.5f)
    drawLine(colors.muted, Offset(135f, 110f), Offset(127f, 110f), 1.5f)
}
