package com.securex.core.data.applock

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

/** Device-bound verification for the additional UI gate, not password-derived encryption. */
internal fun interface BoundLockCredential {
    fun derive(secret: CharArray, salt: ByteArray): ByteArray
}

internal class KeystoreLockCredential : BoundLockCredential {
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore")
            .apply {
                init(
                    KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
                        .setDigests(KeyProperties.DIGEST_SHA256).build()
                )
            }.generateKey()
    }

    override fun derive(secret: CharArray, salt: ByteArray): ByteArray {
        require(salt.size == 32 && secret.size <= 64 && secret.all { it.code in 32..126 })
        val bytes = ByteArray(secret.size) { secret[it].code.toByte() }
        return try {
            Mac.getInstance("HmacSHA256").run {
                init(key())
                update("SecureX.AppLock.v2\u0000".toByteArray(Charsets.US_ASCII))
                update(salt)
                doFinal(bytes)
            }
        } finally {
            bytes.fill(0)
        }
    }

    private companion object {
        const val ALIAS = "securex.app-lock.verifier.v2"
    }
}
