package com.securex

import android.os.Bundle
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic-only KDF timing; does not read, alter or authenticate the owner's real lock. */
@RunWith(AndroidJUnit4::class)
class AppLockLatencyDeviceTest {
    @Test fun measureExistingCredentialKdfOnPhone() {
        val samples = (1..3).map {
            val spec =
                PBEKeySpec("135790".toCharArray(), ByteArray(32) { it.toByte() }, 600_000, 256)
            val started = SystemClock.elapsedRealtime()
            try {
                val derived = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                ).generateSecret(spec).encoded
                val elapsed = SystemClock.elapsedRealtime() - started
                assertEquals(32, derived.size)
                derived.fill(0)
                elapsed
            } finally {
                spec.clearPassword()
            }
        }
        InstrumentationRegistry.getInstrumentation().sendStatus(
            0,
            Bundle().apply {
                putString("synthetic_pbkdf2_600k_ms", samples.joinToString(","))
            }
        )
    }
}
