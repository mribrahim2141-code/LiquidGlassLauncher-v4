package com.ios27.liquidglass.launcher.data

/**
 * Shared policy for app-lock PIN migration and persistent throttling.
 * The old default is migrated only when old locked apps exist, preserving their access.
 */
object PinAttemptPolicy {
    private const val FIRST_LOCKOUT_ATTEMPT = 5
    private const val BASE_LOCKOUT_MS = 30_000L
    private const val MAX_LOCKOUT_MS = 15 * 60_000L

    fun legacyPinToMigrate(legacyPin: String?, hasLockedApps: Boolean): String? {
        if (!hasLockedApps) return null
        return legacyPin?.takeIf { it.length == 4 && it.all { digit -> digit in '0'..'9' } } ?: "2727"
    }

    fun lockoutDurationMs(failedAttempts: Int): Long {
        if (failedAttempts < FIRST_LOCKOUT_ATTEMPT) return 0L
        val exponent = (failedAttempts - FIRST_LOCKOUT_ATTEMPT).coerceAtMost(10)
        val multiplier = 1L shl exponent
        return (BASE_LOCKOUT_MS * multiplier).coerceAtMost(MAX_LOCKOUT_MS)
    }
}
