package com.securex.core.domain.network

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrafficSampleTest {
    private val earlier = TrafficSample(TrafficBytes(1_000, 2_000), 40)

    @Test fun periodsPartitionUsageWithoutOverlap() {
        val now = Instant.parse("2026-11-29T09:24:10.001Z").toEpochMilli()
        val zone = ZoneId.of("Africa/Cairo")
        val today = Instant.parse("2026-11-28T22:00:00Z").toEpochMilli()
        val expected = mapOf(
            TrafficPeriod.FIVE_MINUTES to now - 300_000,
            TrafficPeriod.HOUR to now - 3_600_000,
            TrafficPeriod.TODAY to today
        )
        for ((period, start) in expected) {
            val windows = period.windows(now, zone)
            assertEquals(start, windows.first().startMillis)
            assertEquals(now, windows.last().endMillis)
            assertEquals(now - start, windows.sumOf { it.endMillis - it.startMillis })
            windows.zipWithNext().forEach { (left, right) ->
                assertEquals(left.endMillis, right.startMillis)
            }
        }
        assertEquals(emptyList<TrafficWindow>(), TrafficPeriod.TODAY.windows(today, zone))
    }

    @Test fun separatesDownloadAndUploadUsingElapsedTime() {
        val later = TrafficSample(TrafficBytes(1_001_000, 252_000), 2040)
        val rate = requireNotNull(later.rateSince(earlier))
        assertEquals(4.0, rate.downloadMbps, .00001)
        assertEquals(1.0, rate.uploadMbps, .00001)
    }

    @Test fun rejectsResetsAndZeroLengthSamples() {
        assertNull(earlier.rateSince(earlier))
        assertNull(TrafficSample(TrafficBytes(0, 6_000), 2040).rateSince(earlier))
    }

    @Test fun keepsExactBytesForSubKilobyteSamples() {
        val next = TrafficSample(TrafficBytes(1_401, 2_001), 2040)
        val rate = requireNotNull(next.rateSince(earlier))
        assertEquals(TrafficBytes(401, 1), rate.sampledBytes)
        assertEquals(.001604, rate.downloadMbps, .000000001)
        assertEquals(.000004, rate.uploadMbps, .000000001)
        assertEquals(
            TrafficBytes(0, 0),
            earlier.copy(elapsedMillis = 2040).rateSince(earlier)?.sampledBytes
        )
    }

    @Test fun neverSubtractsCountersAcrossInterfaces() {
        val next = TrafficSample(TrafficBytes(2_000, 3_000), 2040, interfaceToken = 100)
        assertNull(next.rateSince(earlier))
        val rate = requireNotNull(next.rateSince(earlier.copy(interfaceToken = 100)))
        assertEquals(2040L, rate.elapsedMillis)
        assertEquals(true, rate.defaultInterfaceOnly)
    }
}
