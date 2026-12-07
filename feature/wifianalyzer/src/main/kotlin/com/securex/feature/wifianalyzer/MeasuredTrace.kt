package com.securex.feature.wifianalyzer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Each measured run owns its outline and fill. Missing values break the trace. */
internal fun DrawScope.drawMeasuredTrace(
    points: List<Offset?>,
    color: Color,
    fillColor: Color? = null,
    selected: Int? = null,
    pointBackground: Color = Color.Transparent,
    strokeWidth: Dp = 2.5.dp,
    smooth: Boolean = false
) {
    var start = 0
    while (start < points.size) {
        val first = points[start]
        if (first == null) {
            start++
            continue
        }
        val path = Path().apply { moveTo(first.x, first.y) }
        var end = start + 1
        var last: Offset = first
        while (end < points.size) {
            val point = points[end] ?: break
            if (smooth) {
                path.curveBetween(points.getOrNull(end - 2), last, point, points.getOrNull(end + 1))
            } else {
                path.lineTo(point.x, point.y)
            }
            last = point
            end++
        }
        if (end == start + 1) {
            drawCircle(color, 2.4.dp.toPx(), first)
        } else {
            if (fillColor != null) {
                val area = Path().apply {
                    addPath(path)
                    lineTo(last.x, size.height)
                    lineTo(first.x, size.height)
                    close()
                }
                drawPath(
                    area,
                    Brush.verticalGradient(
                        listOf(fillColor.copy(alpha = 0.23f), fillColor.copy(alpha = 0.035f))
                    )
                )
            }
            drawPath(
                path,
                color,
                style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        start = end
    }
    selected?.let { points.getOrNull(it) }?.let { point ->
        drawCircle(pointBackground, 5.dp.toPx(), point)
        drawCircle(color, 3.2.dp.toPx(), point)
    }
}

/** The tangent flattens at a turn and keeps the curve between the measured endpoints. */
private fun Path.curveBetween(previous: Offset?, from: Offset, to: Offset, next: Offset?) {
    val width = to.x - from.x
    val slope = (to.y - from.y) / width
    val onset = previous?.let { tangent((from.y - it.y) / (from.x - it.x), slope) } ?: slope
    val exit = next?.let { tangent(slope, (it.y - to.y) / (it.x - to.x)) } ?: slope
    val third = width / 3f
    cubicTo(from.x + third, from.y + onset * third, to.x - third, to.y - exit * third, to.x, to.y)
}

private fun tangent(before: Float, after: Float): Float =
    if (before * after > 0f) 2f * before * after / (before + after) else 0f
