package com.securex.core.domain.health

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class NetworkProbeConsentTest {
    @Test fun refusalNeverInvokesEitherNetworkAdapter() = runTest {
        val connection = object : SecureConnectionProbe {
            override suspend fun assess(): SecureConnectionResult = error("Must not run")
        }
        val router = object : RouterSecurityProbe {
            override fun authorizeCurrentNetwork() = Unit
            override fun revokeAuthorization() = Unit
            override suspend fun assess(
                onChecking: (RouterService) -> Unit,
                onResult: (RouterServiceCheck) -> Unit
            ): List<RouterServiceCheck> = error("Must not run")
        }
        assertEquals(
            SecureConnectionResult.NOT_REQUESTED,
            RunSecureConnectionCheck(connection)(false)
        )
        assertEquals(
            RouterService.entries.size,
            RunRouterSecurityCheck(router)(false, {}, {}).count {
                it.result ==
                    RouterServiceResult.NOT_REQUESTED
            }
        )
    }

    @Test fun cancellationIsNeverConvertedToAnOutcome() = runTest {
        val connection = object : SecureConnectionProbe {
            override suspend fun assess(): SecureConnectionResult = throw CancellationException()
        }
        try {
            RunSecureConnectionCheck(connection)(true)
            fail("Cancellation must propagate")
        } catch (_: CancellationException) { /* expected */ }
    }
}
