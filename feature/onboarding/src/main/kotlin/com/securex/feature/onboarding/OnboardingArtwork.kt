package com.securex.feature.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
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
import com.securex.core.designsystem.theme.galleryHighlight

private fun shape(data: String) = PathParser().parsePathString(data).toPath()
private fun outline(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

// Board 02's welcomeMap uses a 320×230 viewport.
private val connections =
    shape("M36 125h31q10 0 10-10V81q0-10 11-10h51m46 85h38q10 0 10-10v-23q0-10 10-10h33")
private val shield = shape("m155 59 23 8v17q0 17-23 32-23-15-23-32V67z")
private val handsetDetails = shape("M146 36h19m-15 134h13")
private val handsetLines = shape("M131 135h48m-48 9h31")
private val linkBubble = shape("M247 93q0-7 8-7h39q7 0 7 7v32q0 8-8 8h-23l-14 12v-12h-1q-8 0-8-8z")
private val wifiMark = shape("M33 119q15-13 30 0m-25 6q10-8 20 0m-15 6q5-4 10 0")
private val linkMark =
    shape("M265 113l-2 2a5 5 0 0 0 7 7l5-5a5 5 0 0 0 0-7m-3 4a5 5 0 0 1 0-7l5-5a5 5 0 0 1 7 7l-2 2")

@Composable
internal fun WelcomeArtwork() {
    val colors = SecureXTheme.colors
    Canvas(Modifier.widthIn(max = 342.dp).aspectRatio(320f / 230f)) {
        val unit = size.width / 320f
        val line = outline(2.5f)
        scale(unit, unit, pivot = Offset.Zero) {
            drawOval(colors.galleryHighlight, Offset(56f, 47f), Size(214f, 154f))
            drawPath(connections, colors.goldText.copy(alpha = 0.52f), style = outline(4f))
            rotate(-7f, pivot = Offset(159f, 119f)) {
                val phone = Size(85f, 153f)
                val corners = CornerRadius(16f)
                drawRoundRect(colors.gold, Offset(118f, 32f), phone, corners)
                drawRoundRect(colors.ink, Offset(118f, 32f), phone, corners, style = line)
                drawRoundRect(colors.paper, Offset(113f, 27f), phone, corners)
                drawRoundRect(colors.ink, Offset(113f, 27f), phone, corners, style = outline(3f))
                drawPath(handsetDetails, colors.ink, style = outline(3f))
                drawPath(shield, colors.gold)
                drawPath(shield, colors.ink, style = line)
                drawPath(handsetLines, colors.muted, style = line)
            }
            drawCircle(colors.paper, 28f, Offset(48f, 125f))
            drawCircle(colors.line, 28f, Offset(48f, 125f), style = line)
            drawPath(wifiMark, colors.ink, style = outline(3f))
            drawCircle(colors.ink, 1.8f, Offset(48f, 137f))
            drawPath(linkBubble, colors.paper)
            drawPath(linkBubble, colors.ink, style = line)
            drawPath(linkMark, colors.ink, style = line)
        }
    }
}
