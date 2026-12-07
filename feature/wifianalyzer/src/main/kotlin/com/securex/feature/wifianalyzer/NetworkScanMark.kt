package com.securex.feature.wifianalyzer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

/** One reference ring for hub, scanning and results. Motion signals work, never a fake percentage. */
@Composable
internal fun NetworkScanMark(
    size: Dp,
    working: Boolean,
    warning: Boolean = false,
    overview: Boolean = false
) {
    val c = SecureXTheme.colors
    val angle = if (working) {
        val transition = rememberInfiniteTransition(label = "network-ring")
        val rotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                tween(1600, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "work-rotation"
        )
        rotation
    } else {
        0f
    }
    Box(
        Modifier.size(size).background(
            Brush.radialGradient(listOf(c.amberSoft.copy(alpha = .65f), c.paper)),
            CircleShape
        ),
        Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val width = 7.dp.toPx()
            val inset = width / 2
            if (!overview) {
                drawCircle(
                    c.canvas,
                    radius = this.size.minDimension / 2 - inset,
                    style = Stroke(width)
                )
            }
            drawArc(
                color = if (warning) c.amber else c.gold,
                startAngle = if (overview && !working) 155f else -90f + angle,
                sweepAngle = when {
                    working -> 235f
                    overview -> 230f
                    warning -> 275f
                    else -> 360f
                },
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - width, this.size.height - width),
                style = Stroke(width, cap = StrokeCap.Round)
            )
        }
        Icon(
            painterResource(R.drawable.network_ic_scan_wifi),
            null,
            Modifier.size(size * .48f),
            tint = c.goldText
        )
        if (warning) {
            Icon(
                painterResource(SecureXIcons.Alert),
                null,
                Modifier.align(AbsoluteAlignment.BottomRight).size(size * .29f)
                    .background(c.amberSoft, CircleShape),
                tint = c.amberText
            )
        }
    }
}
