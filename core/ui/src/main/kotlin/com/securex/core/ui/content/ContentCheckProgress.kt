package com.securex.core.ui.content

import android.animation.ValueAnimator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentHighlight
import com.securex.core.ui.R
import kotlin.math.cos
import kotlin.math.sin

data class ContentCheckStep(val icon: Int, val title: String, val description: String)

/** A dial highlights the current operation. Only its ornament moves between real stage reports. */
@Composable
fun ContentCheckProgress(
    art: ContentArt,
    subject: String?,
    subjectIcon: Int,
    steps: List<ContentCheckStep>,
    activeIndex: Int,
    saving: Boolean = false,
    animate: Boolean = true
) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ContentCheckDial(art, steps.size, activeIndex, animate && !saving)
        Column(
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                if (saving) stringResource(R.string.content_saving) else steps[activeIndex].title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = colors.ink
            )
            Text(
                stringResource(
                    R.string.content_stage_number,
                    (activeIndex + 1).toString(),
                    steps.size.toString()
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        subject?.let {
            Row(
                Modifier.padding(top = 9.dp, bottom = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(subjectIcon), null, Modifier.size(17.dp), tint = colors.muted)
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDirection = TextDirection.Content
                    ),
                    color = colors.muted
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 3.dp)) {
            steps.forEachIndexed { index, step ->
                if (index > 0) ContentDivider()
                ContentCheckRow(
                    step,
                    active = index == activeIndex && !saving,
                    complete =
                        index < activeIndex ||
                            (saving && index == activeIndex)
                )
            }
        }
    }
}

@Composable
private fun ContentCheckRow(step: ContentCheckStep, active: Boolean, complete: Boolean) {
    val colors = SecureXTheme.colors
    val status = stringResource(
        when {
            active -> R.string.content_stage_working
            complete -> R.string.content_stage_complete
            else -> R.string.content_stage_waiting
        }
    )
    val tag = @Composable {
        Text(
            status,
            modifier = if (active) {
                Modifier.background(colors.contentHighlight, RoundedCornerShape(7.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            } else {
                Modifier
            },
            style = MaterialTheme.typography.labelMedium,
            color = if (active) colors.ink else colors.muted
        )
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stack = maxWidth < 310.dp || LocalDensity.current.fontScale > 1.3f
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(step.icon),
                null,
                Modifier.size(23.dp),
                tint = when {
                    active -> colors.amberText
                    complete -> colors.ink
                    else -> colors.muted
                }
            )
            Column(Modifier.weight(1f)) {
                Text(step.title, style = MaterialTheme.typography.titleSmall, color = colors.ink)
                Text(
                    step.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                if (stack) tag()
            }
            if (!stack) tag()
        }
    }
}

@Composable
private fun ContentCheckDial(art: ContentArt, count: Int, activeIndex: Int, animate: Boolean) {
    val colors = SecureXTheme.colors
    val cycle = if (animate && ValueAnimator.areAnimatorsEnabled()) {
        rememberInfiniteTransition(label = "Content check").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(4000, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "Scan tracer"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    Canvas(Modifier.size(216.dp)) {
        val step = 360f / count
        val phase = cycle.value
        scale(size.minDimension / 200f, pivot = Offset.Zero) {
            repeat(60) { tick ->
                val major = tick % 5 == 0
                val angle = tick * 6f - 90f
                drawLine(
                    colors.ink.copy(alpha = if (major) .8f else .35f),
                    contentOrbit(angle, 91f),
                    contentOrbit(angle, if (major) 84f else 88f),
                    strokeWidth = 1f
                )
            }
            drawCircle(colors.ink.copy(alpha = .16f), 78f, Offset(100f, 100f), style = Stroke(1f))
            repeat(count) { index ->
                val color = when {
                    index == activeIndex -> colors.gold
                    index < activeIndex -> colors.muted
                    else -> colors.line
                }
                drawArc(
                    color,
                    -90f + step * index,
                    step - 8f,
                    false,
                    Offset(17f, 17f),
                    Size(166f, 166f),
                    style = Stroke(5f, cap = StrokeCap.Round)
                )
            }
            translate(30f, 30f) { drawCheckArtwork(art, colors, phase) }
            val point = contentOrbit(-90f + phase * 360f, 83f)
            drawCircle(colors.onGold, 5.2f, point)
            drawCircle(colors.gold, 3.8f, point)
        }
    }
}

private fun contentOrbit(degrees: Float, radius: Float): Offset {
    val angle = Math.toRadians(degrees.toDouble())
    return Offset(100f + cos(angle).toFloat() * radius, 100f + sin(angle).toFloat() * radius)
}
