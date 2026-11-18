package com.securex.feature.applock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

/** Rejection pulses are transient; only a nonsensitive consumed event number survives rotation. */
@Composable
internal fun lockRejectionOffset(
    event: Long,
    animationsEnabled: Boolean,
    inputActive: Boolean = false
): Float {
    val offset = remember { Animatable(0f) }
    var consumed by rememberSaveable { mutableLongStateOf(0L) }
    val haptics = LocalHapticFeedback.current
    val distance = with(LocalDensity.current) { 8.dp.toPx() }
    LaunchedEffect(event, animationsEnabled, inputActive) {
        if (!animationsEnabled || inputActive) offset.snapTo(0f)
        if (event <= consumed) return@LaunchedEffect
        consumed = event
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        offset.snapTo(0f)
        if (animationsEnabled && !inputActive) {
            offset.animateTo(
                0f,
                keyframes {
                    durationMillis = 280
                    -distance at 40
                    distance at 90
                    -distance * .65f at 140
                    distance * .65f at 190
                    0f at 280
                }
            )
        }
    }
    return offset.value
}
