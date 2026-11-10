package com.securex.core.testing

import com.securex.core.domain.health.SecureConnectionProbe
import com.securex.core.domain.health.SecureConnectionResult
import kotlinx.coroutines.delay

class FakeSecureConnectionProbe : SecureConnectionProbe {
    var calls = 0
    var delayMillis = 0L
    var result = SecureConnectionResult.VERIFIED
    var failure: Exception? = null
    override suspend fun assess(): SecureConnectionResult {
        calls++
        delay(delayMillis)
        failure?.let { throw it }
        return result
    }
}
