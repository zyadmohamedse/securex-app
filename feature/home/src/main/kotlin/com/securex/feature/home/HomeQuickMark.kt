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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme

internal enum class QuickMark {
    LINK,
    QR,
    MESSAGE,
    SHIELD,
    DEVICE,
    NETWORK,
    GUIDE,
    APPS,
    ASSESSMENT
}

private fun boardPath(data: String) = PathParser().parsePathString(data).toPath()

// The dimensions and shapes come from quickMark() on the approved first-use board.
private val qrFrame = boardPath("M5 13V6h7m17 0h7v7m0 16v7h-7m-17 0H5v-7")
private val qrCells = boardPath("M11 12h6v6h-6zm12 0h6v6h-6zM11 24h6v6h-6z")
private val qrAccent = boardPath("M22 23h8v8h-8z")
private val messageAccent = boardPath("M12 15h22q4 0 4 4v11l-6-3H12z")
private val messageFace = boardPath("M6 8h22q3 0 3 4v10q0 3-4 3H15l-8 6v-6H6q-3 0-3-3V12q0-4 3-4z")
private val messageLines = boardPath("M9 14h15m-15 5h10")
private val shield =
    boardPath("M21 5c4 3 8 4 13 5v10c0 8-4 13-13 17C12 33 8 28 8 20V10c5-1 9-2 13-5z")
private val shieldPanel = boardPath("M21 11c3 2 5 3 8 3v6c0 5-2 8-8 11z")
private val phoneFace = boardPath("M16 10h10m-8 23h6")
private val wifiArcs = boardPath("M4 15c9-8 25-8 34 0m-29 6c7-6 17-6 24 0m-19 6c4-4 10-4 14 0")
private val bookLeft = boardPath("M21 10c-5-4-11-4-17-2v24c6-2 12-2 17 2z")
private val bookRight = boardPath("M21 10c5-4 11-4 17-2v24c-6-2-12-2-17 2z")
private val bookLines = boardPath("M9 16c2-0.5 4-0.5 7 1m-7 5c2-0.5 4-0.5 7 1")
private val appCells = boardPath("M6 6h12v12H6zm18 0h12v12H24zM6 24h12v12H6z")
private val appAccent = boardPath("M24 24h12v12H24z")
private val chart = boardPath("M7 34V23h6v11zm11 0V12h6v22zm11 0V7h6v27z")
private val chartAccent = boardPath("M29 34V7h6v27z")

@Composable
internal fun HomeQuickMark(mark: QuickMark, iconSize: Dp = 32.dp) {
    val colors = SecureXTheme.colors
    Canvas(Modifier.size(iconSize)) {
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

                QuickMark.SHIELD -> {
                    drawPath(shield, colors.paper)
                    drawPath(shieldPanel, colors.gold)
                    drawPath(shield, colors.ink, style = outline)
                }

                QuickMark.DEVICE -> {
                    val phone = Size(20f, 32f)
                    val corners = CornerRadius(5f)
                    drawRoundRect(colors.gold, Offset(13f, 6f), phone, corners)
                    drawRoundRect(colors.ink, Offset(13f, 6f), phone, corners, style = outline)
                    drawRoundRect(colors.paper, Offset(10f, 4f), phone, corners)
                    drawRoundRect(colors.ink, Offset(10f, 4f), phone, corners, style = outline)
                    drawPath(phoneFace, colors.ink, style = outline)
                }

                QuickMark.NETWORK -> {
                    drawPath(wifiArcs, colors.ink, style = outline)
                    drawCircle(colors.gold, 3.5f, Offset(21f, 33f))
                    drawCircle(colors.ink, 3.5f, Offset(21f, 33f), style = outline)
                }

                QuickMark.GUIDE -> {
                    drawPath(bookLeft, colors.paper)
                    drawPath(bookRight, colors.gold)
                    drawPath(bookLeft, colors.ink, style = outline)
                    drawPath(bookRight, colors.ink, style = outline)
                    drawPath(bookLines, colors.ink, style = outline)
                }

                QuickMark.APPS -> {
                    drawPath(appCells, colors.paper)
                    drawPath(appAccent, colors.gold)
                    drawPath(appCells, colors.ink, style = outline)
                    drawPath(appAccent, colors.ink, style = outline)
                }

                QuickMark.ASSESSMENT -> {
                    drawPath(chart, colors.paper)
                    drawPath(chartAccent, colors.gold)
                    drawPath(chart, colors.ink, style = outline)
                }
            }
        }
    }
}
