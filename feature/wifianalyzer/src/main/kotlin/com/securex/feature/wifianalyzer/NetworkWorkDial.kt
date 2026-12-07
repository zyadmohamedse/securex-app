package com.securex.feature.wifianalyzer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme

/** Dial geometry follows the 200-unit gallery face. Only the active work changes the sector. */
@Composable
internal fun NetworkWorkDial(stage: Int, count: Int, dns: Boolean = false) {
    val motion = rememberInfiniteTransition(label = "network work")
    val phase by motion.animateFloat(
        0f,
        1f,
        infiniteRepeatable(tween(3600, easing = LinearEasing)),
        label = "tracer"
    )
    NetworkDialFace(stage, count, dns) { phase }
}

@Composable
internal fun NetworkDialFace(stage: Int, count: Int, dns: Boolean, angleFraction: () -> Float) {
    val c = SecureXTheme.colors
    Canvas(Modifier.size(216.dp)) {
        val phase = angleFraction()
        scale(size.width / 200f, pivot = Offset.Zero) {
            val center = Offset(100f, 100f)
            repeat(60) { tick ->
                rotate(tick * 6f, center) {
                    drawLine(
                        c.muted,
                        Offset(100f, 9f),
                        Offset(
                            100f,
                            if (tick % 5 ==
                                0
                            ) {
                                16f
                            } else {
                                12f
                            }
                        )
                    )
                }
            }
            repeat(count) { index ->
                val color = when {
                    index < stage -> c.muted
                    index == stage -> c.gold
                    else -> c.line
                }
                drawArc(
                    color,
                    -90f + index * 360f / count,
                    360f / count - 8f,
                    false,
                    Offset(17f, 17f),
                    Size(166f, 166f),
                    style = Stroke(5f, cap = StrokeCap.Round)
                )
            }
            rotate(phase * 360f, center) {
                drawCircle(c.ink, 5f, Offset(100f, 17f))
                drawCircle(c.gold, 3.5f, Offset(100f, 17f))
            }
            drawCircle(c.line.copy(alpha = .42f), 53f, center)
            if (dns) {
                drawCircle(c.line, 79f, center, style = Stroke(1f))
                drawGlobe(c.ink, Offset(71f, 94f), 20f, 2.4f)
                for (y in listOf(73f, 96f)) {
                    drawRoundRect(c.paper, Offset(115f, y), Size(34f, 16f), CornerRadius(4f))
                    drawRoundRect(
                        c.ink,
                        Offset(115f, y),
                        Size(34f, 16f),
                        CornerRadius(4f),
                        style = Stroke(2.3f)
                    )
                    drawLine(
                        c.muted,
                        Offset(122f, y + 8f),
                        Offset(126f, y + 8f),
                        2.2f,
                        StrokeCap.Round
                    )
                }
                val cable = androidx.compose.ui.graphics.Path().apply {
                    moveTo(72f, 119f)
                    lineTo(72f, 128f)
                    lineTo(130f, 128f)
                    lineTo(130f, 116f)
                }
                drawPath(
                    cable,
                    c.muted,
                    style = Stroke(
                        2f,
                        cap = StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )
                drawLine(c.muted, Offset(91f, 94f), Offset(110f, 94f), 2f, StrokeCap.Round)
                val packet = Offset(92f + phase * 16f, 94f)
                drawCircle(c.ink, 4.6f, packet)
                drawCircle(c.gold, 3f, packet)
            } else {
                val body = Offset(59f, 112f)
                drawRoundRect(c.paper, body, Size(82f, 21f), CornerRadius(5f))
                drawRoundRect(c.ink, body, Size(82f, 21f), CornerRadius(5f), style = Stroke(2.5f))
                for (x in listOf(
                    66f,
                    134f
                )) {
                    drawLine(c.ink, Offset(x, 112f), Offset(x, 97f), 4f, StrokeCap.Round)
                }
                drawLine(c.muted, Offset(69f, 122f), Offset(86f, 122f), 2f)
                drawCircle(c.gold, 3f, Offset(129f, 122f))
                repeat(3) { i ->
                    val radius = 16f + i * 13f
                    val opacity =
                        .55f +
                            .45f *
                            kotlin.math.abs(
                                kotlin.math.sin((phase * 2 * Math.PI - i * .65).toFloat())
                            )
                    drawArc(
                        c.ink.copy(alpha = opacity),
                        225f,
                        90f,
                        false,
                        Offset(100f - radius, 103f - radius),
                        Size(radius * 2, radius * 2),
                        style = Stroke(5f, cap = StrokeCap.Round)
                    )
                }
                drawCircle(c.gold, 3.5f, Offset(100f, 103f))
            }
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlobe(
    color: androidx.compose.ui.graphics.Color,
    center: Offset,
    radius: Float,
    stroke: Float
) {
    drawCircle(color, radius, center, style = Stroke(stroke))
    drawOval(
        color,
        Offset(center.x - radius * .44f, center.y - radius),
        Size(radius * .88f, radius * 2),
        style = Stroke(stroke)
    )
    drawLine(
        color,
        Offset(center.x - radius, center.y),
        Offset(center.x + radius, center.y),
        stroke
    )
}
