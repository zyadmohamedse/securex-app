package com.securex.feature.wifianalyzer

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Android callbacks can finish after the screen has cancelled or replaced a request. */
internal suspend inline fun <T> diagnosticRead(unavailable: T, read: () -> T): T {
    val result = try {
        read()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        unavailable
    }
    currentCoroutineContext().ensureActive()
    return result
}
