package com.securex.feature.applock

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

/** Decorative reference halo only; it never indicates authentication success. */
@Composable
internal fun ConsumerLockHalo(animationsEnabled: Boolean, authenticating: Boolean) {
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
    val size = if (authenticating) 70.dp else 76.dp
    Box(Modifier.padding(vertical = 10.dp).size(size + 14.dp), Alignment.Center) {
        Box(
            Modifier.matchParentSize().graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
                .border(1.dp, SecureXTheme.colors.line, RoundedCornerShape(34.dp))
        )
        Box(
            Modifier.size(size).background(
                SecureXTheme.colors.gold,
                RoundedCornerShape(28.dp, 18.dp, 28.dp, 18.dp)
            ),
            Alignment.Center
        ) {
            Icon(
                painterResource(SecureXIcons.Lock),
                null,
                Modifier.size(34.dp),
                tint = SecureXTheme.colors.onGold
            )
        }
    }
}
