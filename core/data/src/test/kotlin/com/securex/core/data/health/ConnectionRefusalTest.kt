package com.securex.core.data.health

import android.system.ErrnoException
import android.system.OsConstants
import com.securex.core.domain.health.RouterServiceResult
import java.net.ConnectException
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ConnectionRefusalTest {
    @Test fun onlyKernelRefusalConfirmsPortRejection() {
        assertEquals(RouterServiceResult.UNCONFIRMED, classifyConnectionFailure(ConnectException()))
        val refused = ConnectException().apply {
            initCause(ErrnoException("connect", OsConstants.ECONNREFUSED))
        }
        assertEquals(RouterServiceResult.CONNECTION_REFUSED, classifyConnectionFailure(refused))
        val unreachable = ConnectException().apply {
            initCause(ErrnoException("connect", OsConstants.ENETUNREACH))
        }
        assertEquals(RouterServiceResult.UNCONFIRMED, classifyConnectionFailure(unreachable))
    }
}
