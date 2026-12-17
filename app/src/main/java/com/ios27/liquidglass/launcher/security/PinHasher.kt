package com.ios27.liquidglass.launcher.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Derives a salted verifier for the launcher's four-digit app-lock PIN.
 * The PIN itself must never be persisted.
 */
object PinHasher {
    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256
    private const val ITERATIONS = 120_000
    private val random = SecureRandom()

    data class Credential(val salt: ByteArray, val hash: ByteArray)

    fun create(pin: CharArray): Credential {
        require(pin.size == 4 && pin.all { it in '0'..'9' }) {
            "PIN must contain exactly four digits"
        }
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        return Credential(salt, derive(pin, salt))
    }

    fun verify(pin: CharArray, salt: ByteArray, expectedHash: ByteArray): Boolean {
        if (pin.size != 4 || !pin.all { it in '0'..'9' }) return false
        if (salt.size != SALT_BYTES || expectedHash.size != KEY_BITS / 8) return false
        val actual = derive(pin, salt)
        return MessageDigest.isEqual(actual, expectedHash)
    }

    private fun derive(pin: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin, salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
