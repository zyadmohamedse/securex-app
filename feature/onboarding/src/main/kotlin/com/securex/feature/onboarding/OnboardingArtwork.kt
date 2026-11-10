package com.securex.feature.onboarding

import android.animation.ValueAnimator
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

/** Reuses the approved transparent illustration, with system-respecting decorative motion. */
@Composable
internal fun OnboardingArtwork(@DrawableRes drawable: Int) {
    val motion = ValueAnimator.areAnimatorsEnabled()
    val shift = if (motion) {
        val transition = rememberInfiniteTransition(label = "introduction")
        val y by transition.animateFloat(
            0f,
            -5f,
            infiniteRepeatable(tween(2400), RepeatMode.Reverse),
            label = "artwork float"
        )
        y
    } else {
        0f
    }
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()) {
        Image(
            painterResource(drawable),
            null,
            Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 290.dp).graphicsLayer {
                translationY =
                    shift
            }
        )
        if (drawable == R.drawable.consumer_welcome) {
            listOf(
                SecureXIcons.Link to androidx.compose.ui.Alignment.TopStart,
                SecureXIcons.Message to androidx.compose.ui.Alignment.BottomEnd
            ).forEach { (glyph, alignment) ->
                androidx.compose.foundation.layout.Box(
                    Modifier.align(alignment).padding(18.dp).size(42.dp)
                        .background(
                            SecureXTheme.colors.paper,
                            androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                        )
                        .border(
                            1.dp,
                            SecureXTheme.colors.line,
                            androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                        ),
                    androidx.compose.ui.Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        painterResource(glyph),
                        null,
                        Modifier.size(22.dp),
                        tint = SecureXTheme.colors.blueText
                    )
                }
            }
        }
    }
}
