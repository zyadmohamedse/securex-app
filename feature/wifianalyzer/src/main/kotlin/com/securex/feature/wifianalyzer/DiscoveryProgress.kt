package com.securex.feature.wifianalyzer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

/** Only composed while Android is browsing. The rings never represent a count or a percentage. */
@Composable
internal fun DiscoveryProgress() {
    val c = SecureXTheme.colors
    val pulse = rememberInfiniteTransition(label = "discovery").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "signal"
    )
    Column(
        Modifier.fillMaxWidth().background(
            Brush.verticalGradient(listOf(c.sky, c.paper)),
            SecureXShapes.card
        ).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(208.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(208.dp)) {
                val radius = size.minDimension / 2
                drawCircle(c.blueText.copy(alpha = .06f), radius * .68f)
                repeat(3) { index ->
                    val phase = (pulse.value + index / 3f) % 1f
                    drawCircle(
                        c.blueText.copy(alpha = .42f * (1f - phase)),
                        radius * (.38f + phase * .62f),
                        style = Stroke(2.dp.toPx())
                    )
                }
            }
            Image(painterResource(Art.drawable.sx_art_router), null, Modifier.size(137.dp))
        }
        Text(
            stringResource(R.string.discovery_running),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = c.ink
        )
        LinearProgressIndicator(Modifier.fillMaxWidth(.74f), color = c.blueText, trackColor = c.sky)
        Text(
            stringResource(R.string.discovery_listening),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = c.muted
        )
    }
}
