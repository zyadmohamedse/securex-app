package com.securex.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme

/** Indeterminate motion represents real work only. Label can reflow outside the fixed circle. */
@Composable
fun SecureXScanOrb(
    label: String,
    icon: Int,
    enabled: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    segments: List<Tone> = emptyList()
) {
    val colors = SecureXTheme.colors
    val segmentColors = segments.map { it.colors().accent }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(152.dp), contentAlignment = Alignment.Center) {
            if (!busy && segmentColors.isNotEmpty()) {
                Canvas(Modifier.size(148.dp)) {
                    val inset = 4.dp.toPx()
                    val sweep = 360f / segmentColors.size
                    segmentColors.forEachIndexed { index, color ->
                        drawArc(
                            color = color,
                            startAngle = -90f + index * sweep + 3f,
                            sweepAngle = sweep - 6f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2, size.height - inset * 2),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
            if (busy) {
                CircularProgressIndicator(
                    Modifier.size(150.dp),
                    color = colors.gold,
                    strokeWidth = 3.dp
                )
            }
            Surface(
                onClick = onClick,
                enabled = enabled && !busy,
                modifier = Modifier.size(128.dp).semantics {
                    contentDescription = label
                    role = Role.Button
                },
                shape = CircleShape,
                color = colors.gold,
                contentColor = colors.onGold,
                border = BorderStroke(6.dp, colors.paper)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(icon), null, Modifier.size(48.dp))
                }
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
    }
}
