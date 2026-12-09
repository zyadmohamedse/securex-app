package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXTheme

/** Brand and title occupy fixed physical sides while text keeps its locale direction. */
@Composable
fun SecureXRootMasthead(title: String, canvas: Color = SecureXTheme.colors.canvas) {
    val colors = SecureXTheme.colors
    val wash = lerp(canvas, colors.amberSoft, 0.38f)
    val direction = LocalLayoutDirection.current
    val largeText = LocalDensity.current.fontScale > 1.3f
    val wordmark: @Composable () -> Unit = {
        SecureXWordmark(Modifier.size(width = 92.dp, height = 28.dp))
    }
    val heading: @Composable (Modifier) -> Unit = { modifier ->
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Text(
                title,
                modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 19.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink,
                textAlign = TextAlign.Right
            )
        }
    }
    BoxWithConstraints(
        Modifier.fillMaxWidth()
            .drawBehind {
                val slope = minOf(size.width * 0.56f, 240.dp.toPx())
                val washHeight = size.height - 9.dp.toPx()
                drawPath(
                    Path().apply {
                        moveTo(0f, 0f)
                        lineTo(slope, 0f)
                        cubicTo(
                            slope * 0.78f,
                            washHeight * 0.46f,
                            slope * 0.79f,
                            washHeight,
                            slope * 0.62f,
                            washHeight
                        )
                        lineTo(0f, washHeight)
                        close()
                    },
                    wash
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .absolutePadding(left = 18.dp, right = 18.dp, top = 5.dp, bottom = 17.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            if (maxWidth < 266.dp || largeText) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    wordmark()
                    heading(Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    wordmark()
                    heading(Modifier.weight(1f))
                }
            }
        }
    }
}
