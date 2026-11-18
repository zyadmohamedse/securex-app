package com.securex.core.domain.network

import org.junit.Assert.assertEquals
import org.junit.Test

class TrafficSessionTotalsTest {
    @Test fun resetRejectsLateEventsAndKeepsRuleDropsOutOfTransferredBytes() {
        val totals = TrafficSessionTotals()
        val old = totals.reset()
        totals.record(old, TrafficEventKind.UPLOAD, 700)
        val current = totals.reset()
        totals.record(old, TrafficEventKind.DOWNLOAD, 600)
        totals.record(current, TrafficEventKind.DOWNLOAD, 850)
        totals.record(current, TrafficEventKind.RULE_DROP, 200)
        totals.record(current, TrafficEventKind.ENGINE_DROP, 300)
        assertEquals(TrafficSessionSnapshot(0, 850, 1, 1), totals.snapshot)
    }
}
