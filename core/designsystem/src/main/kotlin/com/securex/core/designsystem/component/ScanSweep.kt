package com.securex.core.designsystem.component

import android.animation.ValueAnimator
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme

/**
 * Decorative viewfinder over the subject being checked. The caller owns the accessible
 * stage label and any measured progress. The beam has no relationship to completion.
 */
@Composable
fun SecureXScanSweep(
    modifier: Modifier,
    color: Color = SecureXTheme.colors.goldText,
    animate: Boolean = true
) {
    val position = if (animate && ValueAnimator.areAnimatorsEnabled()) {
        rememberInfiniteTransition(label = "Scan").animateFloat(
            initialValue = -.31f,
            targetValue = .31f,
            animationSpec = infiniteRepeatable(tween(1_550), RepeatMode.Reverse),
            label = "Viewfinder beam"
        )
    } else {
        null
    }
    val edge = SecureXTheme.colors.onGold
    Spacer(
        modifier.drawWithCache {
            val side = size.minDimension
            val width = (side * .02f).coerceIn(1.5.dp.toPx(), 2.5.dp.toPx())
            val corner = side * .43f
            val arm = side * .12f
            val spread = side * .115f
            val light = Brush.verticalGradient(
                listOf(color.copy(alpha = 0f), color.copy(alpha = .32f), color.copy(alpha = 0f)),
                startY = -spread,
                endY = spread
            )
            onDrawBehind {
                repeat(4) { index ->
                    rotate(index * 90f) {
                        val start = center - Offset(corner, corner)
                        drawLine(color, start, start + Offset(arm, 0f), width, StrokeCap.Round)
                        drawLine(color, start, start + Offset(0f, arm), width, StrokeCap.Round)
                    }
                }
                // Read animation state during drawing only. The illustration and text stay still.
                translate(center.x, center.y + side * (position?.value ?: 0f)) {
                    val end = side * .46f
                    val left = Offset(-end, 0f)
                    val right = Offset(end, 0f)
                    drawRect(light, Offset(-end, -spread), Size(end * 2, spread * 2))
                    drawLine(edge.copy(alpha = .54f), left, right, width * 1.8f, StrokeCap.Round)
                    drawLine(color, left, right, width, StrokeCap.Round)
                    drawCircle(color, width * 1.35f, left)
                    drawCircle(color, width * 1.35f, right)
                }
            }
        }
    )
}
