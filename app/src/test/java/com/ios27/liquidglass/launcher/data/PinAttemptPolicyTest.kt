package com.ios27.liquidglass.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PinAttemptPolicyTest {
    @Test fun doesNotMigrateLegacyPinWhenNoAppsAreLocked() {
        assertNull(PinAttemptPolicy.legacyPinToMigrate("1234", hasLockedApps = false))
    }

    @Test fun preservesExistingLegacyPinForLockedApps() {
        assertEquals("5931", PinAttemptPolicy.legacyPinToMigrate("5931", hasLockedApps = true))
    }

    @Test fun fallsBackToPreviousDefaultWhenLockedAppsHaveNoStoredPin() {
        assertEquals("2727", PinAttemptPolicy.legacyPinToMigrate(null, hasLockedApps = true))
    }

    @Test fun rejectsMalformedLegacyPinAndUsesCompatibleDefault() {
        assertEquals("2727", PinAttemptPolicy.legacyPinToMigrate("12x", hasLockedApps = true))
    }

    @Test fun delaysBeginAfterFiveFailedAttemptsAndEscalate() {
        assertEquals(0L, PinAttemptPolicy.lockoutDurationMs(4))
        assertEquals(30_000L, PinAttemptPolicy.lockoutDurationMs(5))
        assertEquals(60_000L, PinAttemptPolicy.lockoutDurationMs(6))
        assertEquals(120_000L, PinAttemptPolicy.lockoutDurationMs(7))
    }

    @Test fun lockoutDurationIsCappedAtFifteenMinutes() {
        assertEquals(15 * 60_000L, PinAttemptPolicy.lockoutDurationMs(20))
    }
}
