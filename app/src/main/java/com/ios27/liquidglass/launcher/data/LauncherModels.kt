package com.ios27.liquidglass.launcher.data

import androidx.compose.ui.graphics.ImageBitmap

enum class GlassStyle(val labelAr: String, val labelEn: String) {
    CLEAR("زجاج شفاف", "Clear"),
    FROSTED_DARK("داكن زجاجي", "Dark"),
    TINTED("ملوّن", "Tinted")
}

enum class IconStyle(val labelAr: String, val labelEn: String) {
    ORIGINAL("أصلي", "Default"),
    LIQUID_CLEAR("زجاجي iOS 27", "Liquid Clear"),
    DARK_MODE("داكن", "Dark")
}

enum class FocusMode(val labelAr: String, val labelEn: String) {
    NONE("التركيز", "Focus"),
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

data class WeatherInfo(
    val tempC: Int = 29,
    val highC: Int = 33,
    val lowC: Int = 24,
    val conditionAr: String = "صافٍ",
    val conditionEn: String = "Clear",
    val cityAr: String = "جدة",
    val cityEn: String = "Jeddah"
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
    val blurRadiusDp: Float = 20f,
    val glassOpacity: Float = 0.22f,
    val showAppLabels: Boolean = true,
    val wallpaperIndex: Int = 0,
    val focusMode: FocusMode = FocusMode.NONE,
    val floatingIslandEverywhere: Boolean = false,
    val appLockPinSalt: String? = null,
    val appLockPinHash: String? = null,
    val lockedPackages: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val dockPackages: List<String> = emptyList()
) {
    val hasAppLockPin: Boolean
        get() = !appLockPinSalt.isNullOrBlank() && !appLockPinHash.isNullOrBlank()
}
