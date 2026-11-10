package com.securex.feature.applock

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternGeometryTest {
    @Test fun fastSegmentsIncludeCrossedTargetsInTravelOrder() {
        assertEquals(listOf(1, 2, 3), hits(Offset(40f, 40f), Offset(200f, 40f)))
        assertEquals(listOf(3, 2, 1), hits(Offset(200f, 40f), Offset(40f, 40f)))
        assertEquals(listOf(1, 5, 9), hits(Offset(40f, 40f), Offset(200f, 200f)))
    }

    @Test fun immediateTouchIsDetectedButEmptySpaceAndInvalidBoundsAreNotTargets() {
        assertEquals(listOf(1), hits(Offset(40f, 40f), Offset(40f, 40f)))
        assertEquals(emptyList<Int>(), hits(Offset(-10f, -10f), Offset(-5f, -5f)))
        assertEquals(emptyList<Int>(), patternSegmentHits(Offset.Zero, Offset.Zero, 0f, 240f))
    }

    private fun hits(from: Offset, to: Offset) = patternSegmentHits(from, to, 240f, 240f)
}
