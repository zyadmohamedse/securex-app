package com.securex.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme

internal enum class QuickMark { LINK, QR, MESSAGE }

private fun boardPath(data: String) = PathParser().parsePathString(data).toPath()

// The dimensions and shapes come from quickMark() on the approved first-use board.
private val qrFrame = boardPath("M5 13V6h7m17 0h7v7m0 16v7h-7m-17 0H5v-7")
private val qrCells = boardPath("M11 12h6v6h-6zm12 0h6v6h-6zM11 24h6v6h-6z")
private val qrAccent = boardPath("M22 23h8v8h-8z")
private val messageAccent = boardPath("M12 15h22q4 0 4 4v11l-6-3H12z")
private val messageFace = boardPath("M6 8h22q3 0 3 4v10q0 3-4 3H15l-8 6v-6H6q-3 0-3-3V12q0-4 3-4z")
private val messageLines = boardPath("M9 14h15m-15 5h10")

@Composable
internal fun HomeQuickMark(mark: QuickMark) {
    val colors = SecureXTheme.colors
    Canvas(Modifier.size(32.dp)) {
        val unit = size.width / 42f
        val outline = Stroke(2.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(unit, unit, pivot = Offset.Zero) {
            when (mark) {
                QuickMark.LINK -> rotate(-32f, pivot = Offset(21f, 21f)) {
                    val pill = Size(21f, 13f)
                    val corners = CornerRadius(6.5f)
                    drawRoundRect(colors.gold, Offset(3f, 14f), pill, corners)
                    drawRoundRect(colors.ink, Offset(3f, 14f), pill, corners, style = outline)
                    drawRoundRect(colors.paper, Offset(18f, 14f), pill, corners)
                    drawRoundRect(colors.ink, Offset(18f, 14f), pill, corners, style = outline)
                    drawLine(
                        colors.ink,
                        Offset(14f, 20.5f),
                        Offset(28f, 20.5f),
                        outline.width,
                        StrokeCap.Round
                    )
                }

                QuickMark.QR -> {
                    drawPath(qrFrame, colors.ink, style = outline)
                    drawPath(qrCells, colors.paper)
                    drawPath(qrCells, colors.ink, style = outline)
                    drawPath(qrAccent, colors.gold)
                    drawPath(qrAccent, colors.ink, style = outline)
                }

                QuickMark.MESSAGE -> {
                    drawPath(messageAccent, colors.gold)
                    drawPath(messageAccent, colors.ink, style = outline)
                    drawPath(messageFace, colors.paper)
                    drawPath(messageFace, colors.ink, style = outline)
                    drawPath(messageLines, colors.ink, style = outline)
                }
            }
        }
    }
}
