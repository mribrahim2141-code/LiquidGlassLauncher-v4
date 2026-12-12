package com.ios27.liquidglass.launcher.data

import android.content.Context
import android.content.SharedPreferences

class LauncherPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ios27_liquid_glass_v4_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): LauncherSettings {
        val styleName = prefs.getString("glass_style", GlassStyle.CLEAR.name) ?: GlassStyle.CLEAR.name
        val iconStyleName = prefs.getString("icon_style", IconStyle.ORIGINAL.name) ?: IconStyle.ORIGINAL.name
        val focusName = prefs.getString("focus_mode", FocusMode.NONE.name) ?: FocusMode.NONE.name
        val dockRaw = prefs.getString("dock_packages", "") ?: ""
        return LauncherSettings(
            isArabic = prefs.getBoolean("is_arabic", true),
            glassStyle = runCatching { GlassStyle.valueOf(styleName) }.getOrDefault(GlassStyle.CLEAR),
            iconStyle = runCatching { IconStyle.valueOf(iconStyleName) }.getOrDefault(IconStyle.ORIGINAL),
            blurRadiusDp = prefs.getFloat("blur_radius", 15f),
            glassOpacity = prefs.getFloat("glass_opacity", 0.24f),
            cornerRadiusDp = prefs.getFloat("corner_radius", 24f),
            gridColumns = prefs.getInt("grid_columns", 4).coerceIn(4, 5),
            showAppLabels = prefs.getBoolean("show_labels", true),
            wallpaperIndex = prefs.getInt("wallpaper_index", 0),
            focusMode = runCatching { FocusMode.valueOf(focusName) }.getOrDefault(FocusMode.NONE),
            floatingIslandEverywhere = prefs.getBoolean("floating_island_everywhere", false),
            appLockPin = prefs.getString("app_lock_pin", "2727") ?: "2727",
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
            .putFloat("corner_radius", s.cornerRadiusDp)
            .putInt("grid_columns", s.gridColumns)
            .putBoolean("show_labels", s.showAppLabels)
            .putInt("wallpaper_index", s.wallpaperIndex)
            .putString("focus_mode", s.focusMode.name)
            .putBoolean("floating_island_everywhere", s.floatingIslandEverywhere)
            .putString("app_lock_pin", s.appLockPin)
            .putStringSet("locked_packages", s.lockedPackages)
            .putStringSet("hidden_packages", s.hiddenPackages)
            .putString("dock_packages", s.dockPackages.joinToString("|"))
            .apply()
    }

    fun loadNotes(): String = prefs.getString("quick_notes", "") ?: ""

    fun saveNotes(text: String) {
        prefs.edit().putString("quick_notes", text).apply()
    }

    fun loadTasks(): List<DailyTaskItem> {
        val raw = prefs.getString("daily_tasks", null)
        if (raw == null) {
            return listOf(
                DailyTaskItem(1L, "مراجعة الإشعارات اليومية", false),
                DailyTaskItem(2L, "تفعيل الجزيرة العائمة فوق التطبيقات", false),
                DailyTaskItem(3L, "تخصيص أيقونات Liquid Glass", true)
            )
        }
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split(":::")
            if (parts.size >= 3) {
                DailyTaskItem(
                    id = parts[0].toLongOrNull() ?: System.nanoTime(),
                    completed = parts[1] == "1",
                    title = parts[2]
                )
            } else null
        }
    }

    fun saveTasks(tasks: List<DailyTaskItem>) {
        val encoded = tasks.joinToString("\n") { "${it.id}:::${if (it.completed) "1" else "0"}:::${it.title.replace(":::", " ")}" }
        prefs.edit().putString("daily_tasks", encoded).apply()
    }
}
