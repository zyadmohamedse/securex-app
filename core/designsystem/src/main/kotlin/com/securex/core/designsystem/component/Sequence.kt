package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme

/** A linear two-step task. Logical start follows the reading direction. */
@Composable
fun SecureXStepPair(label: String, second: Boolean) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = colors.ink)
        repeat(2) { index ->
            Box(
                Modifier.weight(1f).height(6.dp).background(
                    when {
                        index == 0 && second -> colors.blueText
                        index == 1 && !second -> colors.line
                        else -> colors.gold
                    },
                    CircleShape
                )
            )
        }
    }
}

/** Link dated observations with a continuous axis even when their text wraps. */
@Composable
fun SecureXObservation(
    icon: Int,
    tone: Tone,
    first: Boolean,
    last: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = SecureXTheme.colors
    val pair = tone.colors()
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.drawBehind {
            val inset = 19.dp.toPx()
            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - inset else inset
            val middle = 31.dp.toPx()
            drawLine(
                colors.line,
                Offset(x, if (first) middle else 0f),
                Offset(x, if (last) middle else size.height),
                2.dp.toPx()
            )
        }.padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(38.dp).background(pair.container, CircleShape), Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(23.dp), tint = pair.accent)
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            content = content
        )
    }
}
