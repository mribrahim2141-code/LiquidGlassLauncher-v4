package com.ios27.liquidglass.launcher.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.ios27.liquidglass.launcher.security.PinHasher

class LauncherPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ios27_authentic_v5_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): LauncherSettings {
        migrateLegacyPinIfNeeded()
        val styleName = prefs.getString("glass_style", GlassStyle.CLEAR.name) ?: GlassStyle.CLEAR.name
        val iconStyleName = prefs.getString("icon_style", IconStyle.ORIGINAL.name) ?: IconStyle.ORIGINAL.name
        val focusName = prefs.getString("focus_mode", FocusMode.NONE.name) ?: FocusMode.NONE.name
        val dockRaw = prefs.getString("dock_packages", "") ?: ""
        return LauncherSettings(
            isArabic = prefs.getBoolean("is_arabic", true),
            glassStyle = runCatching { GlassStyle.valueOf(styleName) }.getOrDefault(GlassStyle.CLEAR),
            iconStyle = runCatching { IconStyle.valueOf(iconStyleName) }.getOrDefault(IconStyle.ORIGINAL),
            blurRadiusDp = prefs.getFloat("blur_radius", 20f),
            glassOpacity = prefs.getFloat("glass_opacity", 0.22f),
            showAppLabels = prefs.getBoolean("show_labels", true),
            wallpaperIndex = prefs.getInt("wallpaper_index", 0),
            focusMode = runCatching { FocusMode.valueOf(focusName) }.getOrDefault(FocusMode.NONE),
            floatingIslandEverywhere = prefs.getBoolean("floating_island_everywhere", false),
            appLockPinSalt = prefs.getString("app_lock_pin_salt", null),
            appLockPinHash = prefs.getString("app_lock_pin_hash", null),
            lockedPackages = prefs.getStringSet("locked_packages", emptySet())?.toSet() ?: emptySet(),
            hiddenPackages = prefs.getStringSet("hidden_packages", emptySet())?.toSet() ?: emptySet(),
            dockPackages = if (dockRaw.isBlank()) emptyList() else dockRaw.split("|").filter { it.isNotBlank() }
        )
    }

    fun saveSettings(s: LauncherSettings) {
        prefs.edit()
            .putBoolean("is_arabic", s.isArabic)
            .putString("glass_style", s.glassStyle.name)
            .putString("icon_style", s.iconStyle.name)
            .putFloat("blur_radius", s.blurRadiusDp)
            .putFloat("glass_opacity", s.glassOpacity)
            .putBoolean("show_labels", s.showAppLabels)
            .putInt("wallpaper_index", s.wallpaperIndex)
            .putString("focus_mode", s.focusMode.name)
            .putBoolean("floating_island_everywhere", s.floatingIslandEverywhere)
            .putStringSet("locked_packages", s.lockedPackages)
            .putStringSet("hidden_packages", s.hiddenPackages)
            .putString("dock_packages", s.dockPackages.joinToString("|"))
            .apply()
    }

    private fun migrateLegacyPinIfNeeded() {
        val hasSalt = prefs.contains("app_lock_pin_salt")
        val hasHash = prefs.contains("app_lock_pin_hash")
        if (hasSalt && hasHash) {
            prefs.edit().remove("app_lock_pin").apply()
            return
        }

        val hasLockedApps = prefs.getStringSet("locked_packages", emptySet())?.isNotEmpty() == true
        val legacyPin = PinAttemptPolicy.legacyPinToMigrate(
            prefs.getString("app_lock_pin", null),
            hasLockedApps
        )
        if (legacyPin != null) {
            setAppLockPin(legacyPin.toCharArray())
        } else {
            prefs.edit().remove("app_lock_pin").apply()
        }
    }

    fun setAppLockPin(pin: CharArray) {
        val credential = PinHasher.create(pin)
        prefs.edit()
            .putString("app_lock_pin_salt", Base64.encodeToString(credential.salt, Base64.NO_WRAP))
            .putString("app_lock_pin_hash", Base64.encodeToString(credential.hash, Base64.NO_WRAP))
            .remove("app_lock_pin")
            .putInt("app_lock_failed_attempts", 0)
            .putLong("app_lock_locked_until", 0L)
            .apply()
        pin.fill('\u0000')
    }

    fun verifyAppLockPin(pin: CharArray, nowMillis: Long = System.currentTimeMillis()): PinVerificationResult {
        val remaining = getPinLockoutRemainingMs(nowMillis)
        if (remaining > 0L) {
            pin.fill('\u0000')
            return PinVerificationResult(success = false, lockoutRemainingMs = remaining)
        }

        val salt = runCatching {
            Base64.decode(prefs.getString("app_lock_pin_salt", null), Base64.NO_WRAP)
        }.getOrNull()
        val hash = runCatching {
            Base64.decode(prefs.getString("app_lock_pin_hash", null), Base64.NO_WRAP)
        }.getOrNull()
        val valid = salt != null && hash != null && PinHasher.verify(pin, salt, hash)
        pin.fill('\u0000')

        if (valid) {
            prefs.edit()
                .putInt("app_lock_failed_attempts", 0)
                .putLong("app_lock_locked_until", 0L)
                .apply()
            return PinVerificationResult(success = true)
        }

        val attempts = prefs.getInt("app_lock_failed_attempts", 0) + 1
        val lockout = PinAttemptPolicy.lockoutDurationMs(attempts)
        prefs.edit()
            .putInt("app_lock_failed_attempts", attempts)
            .putLong("app_lock_locked_until", if (lockout > 0L) nowMillis + lockout else 0L)
            .apply()
        return PinVerificationResult(success = false, lockoutRemainingMs = lockout)
    }

    fun getPinLockoutRemainingMs(nowMillis: Long = System.currentTimeMillis()): Long {
        return (prefs.getLong("app_lock_locked_until", 0L) - nowMillis).coerceAtLeast(0L)
    }

    fun resetPinAttemptState() {
        prefs.edit()
            .putInt("app_lock_failed_attempts", 0)
            .putLong("app_lock_locked_until", 0L)
            .apply()
    }

    fun loadNotes(): String = prefs.getString("quick_notes", "") ?: ""
    fun saveNotes(text: String) { prefs.edit().putString("quick_notes", text).apply() }
}

data class PinVerificationResult(val success: Boolean, val lockoutRemainingMs: Long = 0L)
