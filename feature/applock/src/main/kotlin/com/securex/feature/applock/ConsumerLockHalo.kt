package com.securex.feature.applock

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXTheme

/** Decorative reference halo only; it never indicates authentication success. */
@Composable
internal fun ConsumerLockHalo(
    animationsEnabled: Boolean,
    authenticating: Boolean,
    pattern: Boolean = false
) {
    val scale = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "lock contour")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "breathing"
        )
        value
    } else {
        1f
    }
    val colors = SecureXTheme.colors
    val symbol = when {
        pattern -> R.drawable.lock_ic_pattern
        authenticating -> Art.drawable.sx_solar_lock
        else -> Art.drawable.sx_solar_key
    }
    Box(Modifier.size(94.dp), Alignment.Center) {
        Box(
            Modifier.matchParentSize().graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.border(1.dp, colors.line, CircleShape)
        )
        Box(Modifier.size(78.dp).background(colors.sky, CircleShape), Alignment.Center) {
            Icon(painterResource(symbol), null, Modifier.size(39.dp), tint = colors.blueText)
        }
    }
}
