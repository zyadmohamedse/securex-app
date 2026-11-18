package com.securex.core.data.applock

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Standard PBKDF2; expensive work runs on the repository's IO dispatcher, never Compose. */
internal object LockCredential {
    const val ITERATIONS = 600_000
    fun salt(): ByteArray = ByteArray(32).also(SecureRandom()::nextBytes)
    fun derive(secret: CharArray, salt: ByteArray): ByteArray {
        require(salt.size == 32)
        val spec = PBEKeySpec(secret, salt, ITERATIONS, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
    fun matches(left: ByteArray, right: ByteArray): Boolean = MessageDigest.isEqual(left, right)
}
