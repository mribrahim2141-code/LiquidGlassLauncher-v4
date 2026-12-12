package com.ios27.liquidglass.launcher.data

import androidx.compose.ui.graphics.ImageBitmap

enum class GlassStyle(val labelAr: String, val labelEn: String) {
    CLEAR("زجاج شفاف", "Clear Glass"),
    FROSTED_DARK("زجاج داكن", "Frosted Dark"),
    TINTED("زجاج ملوّن", "Tinted Glass")
}

enum class IconStyle(val labelAr: String, val labelEn: String) {
    ORIGINAL("أصلي", "Original"),
    GLASS_TINT("زجاجي ملوّن", "Liquid Tint"),
    DARK_MODE("داكن iOS", "Dark Icons")
}

enum class FocusMode(val labelAr: String, val labelEn: String) {
    NONE("إيقاف", "Off"),
    DO_NOT_DISTURB("عدم الإزعاج", "Do Not Disturb"),
    WORK("العمل", "Work"),
    SLEEP("النوم", "Sleep"),
    PERSONAL("شخصي", "Personal")
}

enum class AppCategory(val labelAr: String, val labelEn: String) {
    SOCIAL("التواصل", "Social"),
    PRODUCTIVITY("الإنتاجية", "Productivity"),
    ENTERTAINMENT("الترفيه", "Entertainment"),
    UTILITIES("الأدوات", "Utilities"),
    SYSTEM("النظام", "System"),
    OTHER("أخرى", "Other")
}

enum class ActiveOverlay {
    NONE,
    LOCK_SCREEN,
    CONTROL_CENTER,
    SPOTLIGHT,
    APP_LIBRARY,
    NOTIFICATIONS,
    SETTINGS,
    SIRI_GLOW,
    CALCULATOR,
    NOTES,
    TIMER
}

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory
)

data class DailyTaskItem(
    val id: Long,
    val title: String,
    val completed: Boolean = false
)

data class WeatherInfo(
    val tempC: Int = 29,
    val conditionAr: String = "صافٍ",
    val conditionEn: String = "Clear",
    val cityAr: String = "جدة",
    val cityEn: String = "Jeddah",
    val isLive: Boolean = false
)

data class NotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long
)

data class LauncherSettings(
    val isArabic: Boolean = true,
    val glassStyle: GlassStyle = GlassStyle.CLEAR,
    val iconStyle: IconStyle = IconStyle.ORIGINAL,
    val blurRadiusDp: Float = 15f,
    val glassOpacity: Float = 0.24f,
    val cornerRadiusDp: Float = 24f,
    val gridColumns: Int = 4,
    val showAppLabels: Boolean = true,
    val wallpaperIndex: Int = 0,
    val focusMode: FocusMode = FocusMode.NONE,
    val floatingIslandEverywhere: Boolean = false,
    val appLockPin: String = "2727",
    val lockedPackages: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val dockPackages: List<String> = emptyList()
)
