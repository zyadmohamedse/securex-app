package com.securex.feature.wifianalyzer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors

/** The orbital lines are decorative. No device count or location is encoded in the art. */
@Composable
internal fun DiscoveryShortcut(onClick: () -> Unit) {
    val ink = illustrationColors
    Row(
        Modifier.fillMaxWidth().clip(SecureXShapes.card)
            .background(Brush.linearGradient(listOf(ToolTint.LINK.start, ink.background)))
            .clickable(role = Role.Button, onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (LocalDensity.current.fontScale <= 1.3f) {
            Box(Modifier.size(108.dp, 88.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    repeat(3) { i ->
                        drawCircle(
                            ink.glyph.copy(alpha = .5f - i * .14f),
                            size.height * (.33f + i * .08f),
                            style = Stroke(1.dp.toPx())
                        )
                    }
                    drawCircle(ink.highlight, 3.dp.toPx(), center + Offset(0f, -size.height * .41f))
                }
                Image(painterResource(Art.drawable.sx_art_router), null, Modifier.size(80.dp))
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.discovery_title),
                style = MaterialTheme.typography.titleMedium,
                color = ink.title
            )
            Text(
                stringResource(R.string.tools_visible_devices),
                style = MaterialTheme.typography.bodyMedium,
                color = ink.supporting
            )
        }
        Icon(
            painterResource(SecureXIcons.ChevronForward),
            null,
            Modifier.size(20.dp),
            ink.highlight
        )
    }
}

/** A globe for egress and motion lines for transfer. No implied benchmark or progress scale. */
@Composable
internal fun DiagnosticArt(speed: Boolean) {
    val ink = illustrationColors
    val link = ToolTint.LINK.start
    Canvas(Modifier.fillMaxWidth().height(96.dp)) {
        val radius = size.height * .38f
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(
            Brush.radialGradient(
                listOf(ink.glyph.copy(alpha = .35f), ink.glyph.copy(alpha = 0f)),
                center,
                radius * 2f
            ),
            radius * 2f
        )
        if (speed) {
            rotate(-24f) {
                for (i in -3..3) {
                    val extent = radius * (2.35f - kotlin.math.abs(i) * .36f)
                    val y = center.y + i * radius * .25f
                    drawLine(
                        if (i % 2 == 0) ink.glyph else ink.supporting.copy(alpha = .55f),
                        Offset(center.x - extent, y),
                        Offset(center.x + radius * .35f, y),
                        if (i == 0) 3.dp.toPx() else 1.4.dp.toPx(),
                        StrokeCap.Round
                    )
                }
                for (i in 0..2) {
                    val tip = center + Offset(radius * (1.85f - .56f * i), 0f)
                    val tail = tip.x - radius * .5f
                    for (side in listOf(-1, 1)) {
                        drawLine(
                            if (i == 0) ink.highlight else ink.title.copy(alpha = .75f - .2f * i),
                            Offset(tail, tip.y + side * .68f * radius),
                            tip,
                            5.dp.toPx(),
                            StrokeCap.Round
                        )
                    }
                }
            }
        } else {
            drawCircle(link, radius)
            drawCircle(ink.glyph, radius, style = stroke)
            rotate(18f) {
                for (i in 1..2) {
                    val dx = radius * .33f * i
                    drawOval(
                        ink.glyph.copy(alpha = .8f),
                        center - Offset(dx, radius),
                        Size(dx * 2, radius * 2),
                        style = stroke
                    )
                }
                for (i in -1..1) {
                    val dy = radius * .46f * i
                    val dx = if (i == 0) radius else radius * .88f
                    drawLine(ink.glyph, center + Offset(-dx, dy), center + Offset(dx, dy))
                }
            }
            rotate(-18f) {
                drawArc(
                    ink.highlight,
                    -50f,
                    280f,
                    false,
                    center - Offset(2f * radius, .38f * radius),
                    Size(4f * radius, .76f * radius),
                    style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(ink.highlight, 4.dp.toPx(), center + Offset(radius * 2, 0f))
            }
        }
    }
}
