package com.securex.feature.applock

import androidx.compose.ui.geometry.Offset

/** UI hit testing only. Domain midpoint/repeat rules remain in LockSecrets. */
internal fun patternSegmentHits(from: Offset, to: Offset, width: Float, height: Float): List<Int> {
    if (width <= 0f || height <= 0f) return emptyList()
    val delta = to - from
    val lengthSquared = delta.x * delta.x + delta.y * delta.y
    val radius = minOf(width, height) / 8f
    return (1..9).mapNotNull { node ->
        val center = Offset(
            ((node - 1) % 3 + .5f) * width / 3f,
            ((node - 1) / 3 + .5f) * height / 3f
        )
        val relative = center - from
        val progress = if (lengthSquared == 0f) {
            0f
        } else {
            ((relative.x * delta.x + relative.y * delta.y) / lengthSquared).coerceIn(0f, 1f)
        }
        if ((center - (from + delta * progress)).getDistance() <= radius) {
            node to progress
        } else {
            null
        }
    }.sortedBy { it.second }.map { it.first }
}
