package com.securex.core.data.apk

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

/** Copies and fingerprints the same bounded stream. A null result means the size limit was exceeded. */
internal suspend fun copyApkAndFingerprint(
    input: InputStream,
    output: OutputStream,
    maxBytes: Long
): String? {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0L
    while (true) {
        coroutineContext.ensureActive()
        val count = input.read(buffer)
        if (count < 0) break
        if (count == 0) throw IOException()
        total += count
        if (total > maxBytes) return null
        output.write(buffer, 0, count)
        digest.update(buffer, 0, count)
    }
    coroutineContext.ensureActive()
    return digest.digest().toHexString()
}
