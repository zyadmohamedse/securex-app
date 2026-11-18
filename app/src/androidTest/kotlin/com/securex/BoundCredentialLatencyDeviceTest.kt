package com.securex

import android.os.Bundle
import android.os.SystemClock
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Isolated synthetic key; never reads or modifies the owner's App Lock configuration. */
@RunWith(AndroidJUnit4::class)
class BoundCredentialLatencyDeviceTest {
    @Test fun measureDeviceBoundVerification() {
        val alias = "securex.test.latency.${SystemClock.elapsedRealtime()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore")
                .apply {
                    init(
                        KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN)
                            .setDigests(KeyProperties.DIGEST_SHA256).build()
                    )
                }.generateKey()
            val samples = (1..8).map {
                val started = SystemClock.elapsedRealtime()
                val key = store.getKey(alias, null)
                val mac = Mac.getInstance("HmacSHA256").apply { init(key) }
                mac.update("SecureX.AppLock.v2\u0000".toByteArray())
                mac.update(ByteArray(32))
                assertEquals(32, mac.doFinal("135790".toByteArray()).size)
                SystemClock.elapsedRealtime() - started
            }
            InstrumentationRegistry.getInstrumentation().sendStatus(
                0,
                Bundle().apply {
                    putString("synthetic_keystore_hmac_ms", samples.joinToString(","))
                }
            )
        } finally {
            store.deleteEntry(alias)
        }
    }
}
