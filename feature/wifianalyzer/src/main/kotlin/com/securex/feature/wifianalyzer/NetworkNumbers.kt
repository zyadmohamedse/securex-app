package com.securex.feature.wifianalyzer

import java.util.Locale

/** Bounded metric width, Latin numerals in every locale. Full totals remain available in Activity. */
internal fun compactPacketCount(value: Long): String {
    val count = value.coerceAtLeast(0)
    val (unit, suffix) = when {
        count >= 1_000_000_000 -> 1_000_000_000L to "B"
        count >= 1_000_000 -> 1_000_000L to "M"
        count >= 1_000 -> 1_000L to "K"
        else -> return count.toString()
    }
    val tenths = count / (unit / 10)
    return if (tenths % 10 == 0L) {
        "${tenths / 10}$suffix"
    } else {
        String.format(Locale.ROOT, "%d.%d%s", tenths / 10, tenths % 10, suffix)
    }
}
