package com.securex.core.data.network

import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import org.junit.Assert.assertEquals
import org.junit.Test

class DnsDiagnosticsTest {
    @Test
    fun noDataAndNameNotFoundRemainDistinct() {
        assertEquals(ResolverOutcome.NO_ANSWERS, classifyDnsAnswer(0, 0).outcome)
        assertEquals(ResolverOutcome.NAME_NOT_FOUND, classifyDnsAnswer(0, 3).outcome)
    }

    @Test
    fun resolverFailureDoesNotReportAnswersAndCountsAreBounded() {
        assertEquals(ResolverOutcome.UNAVAILABLE, classifyDnsAnswer(3, 2).outcome)
        assertEquals(ResolverObservation(ResolverOutcome.ANSWERS, 16), classifyDnsAnswer(20, 0))
    }
}
