package com.ios27.liquidglass.launcher.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    @Test fun verifiesCorrectPin() {
        val credential = PinHasher.create("4826".toCharArray())
        assertTrue(PinHasher.verify("4826".toCharArray(), credential.salt, credential.hash))
    }

    @Test fun rejectsIncorrectPin() {
        val credential = PinHasher.create("4826".toCharArray())
        assertFalse(PinHasher.verify("1111".toCharArray(), credential.salt, credential.hash))
    }

    @Test fun usesDifferentSaltForEachCredential() {
        val first = PinHasher.create("4826".toCharArray())
        val second = PinHasher.create("4826".toCharArray())
        assertNotEquals(first.salt.toList(), second.salt.toList())
        assertNotEquals(first.hash.toList(), second.hash.toList())
    }

    @Test fun rejectsMalformedPinsAndCredentials() {
        val credential = PinHasher.create("4826".toCharArray())
        assertFalse(PinHasher.verify("123".toCharArray(), credential.salt, credential.hash))
        assertFalse(PinHasher.verify("12a4".toCharArray(), credential.salt, credential.hash))
        assertFalse(PinHasher.verify("4826".toCharArray(), byteArrayOf(1), credential.hash))
    }

    @Test(expected = IllegalArgumentException::class)
    fun refusesToCreateCredentialFromInvalidPin() {
        PinHasher.create("2727x".toCharArray())
    }
}
