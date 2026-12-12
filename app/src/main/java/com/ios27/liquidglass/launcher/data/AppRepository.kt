package com.ios27.liquidglass.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AppRepository {

    suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val selfPkg = context.packageName

        resolveInfos
            .filter { it.activityInfo.packageName != selfPkg }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm)?.toString() ?: pkg
                val iconBitmap = runCatching {
                    drawableToBitmap(info.loadIcon(pm), 96).asImageBitmap()
                }.getOrNull()
                InstalledApp(
                    packageName = pkg,
                    label = label,
                    icon = iconBitmap,
                    category = categorizePackage(pkg, label)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val p = (pkg + " " + label).lowercase()
        return when {
            listOf("whatsapp", "telegram", "instagram", "snapchat", "twitter", "x.com", "facebook", "messenger", "discord", "tiktok", "signal", "viber", "chat", "mail", "gmail", "dialer", "phone", "contacts", "messaging").any { p.contains(it) } -> AppCategory.SOCIAL
            listOf("docs", "sheets", "slides", "drive", "notion", "calendar", "notes", "office", "word", "excel", "pdf", "keep", "tasks", "slack", "teams", "zoom", "meet", "browser", "chrome", "edge", "firefox").any { p.contains(it) } -> AppCategory.PRODUCTIVITY
            listOf("youtube", "spotify", "netflix", "music", "video", "gallery", "photos", "camera", "game", "play", "twitch", "shahid", "anghami", "sound").any { p.contains(it) } -> AppCategory.ENTERTAINMENT
            listOf("calc", "clock", "weather", "maps", "files", "compass", "recorder", "translate", "scanner", "bank", "wallet", "health", "fitness").any { p.contains(it) } -> AppCategory.UTILITIES
            listOf("settings", "android.system", "huawei", "honor", "hihonor", "google.android.gms", "vending", "security", "backup").any { p.contains(it) } -> AppCategory.SYSTEM
            else -> AppCategory.OTHER
        }
    }

    suspend fun fetchLiveWeather(lat: Double = 21.4858, lon: Double = 39.1925): WeatherInfo = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4500
                readTimeout = 4500
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val current = JSONObject(body).getJSONObject("current_weather")
                val temp = current.getDouble("temperature").toInt()
                val code = current.getInt("weathercode")
                val (ar, en) = when (code) {
                    0 -> "صافٍ" to "Clear"
                    1, 2, 3 -> "غائم جزئياً" to "Partly Cloudy"
                    45, 48 -> "ضباب" to "Foggy"
                    51, 53, 55, 61, 63, 65 -> "ممطر" to "Rainy"
                    80, 81, 82 -> "زخات مطر" to "Showers"
                    95, 96, 99 -> "عاصف" to "Thunderstorm"
                    else -> "معتدل" to "Mild"
                }
                WeatherInfo(tempC = temp, conditionAr = ar, conditionEn = en, isLive = true)
            } else {
                WeatherInfo()
            }
        } catch (_: Exception) {
            WeatherInfo()
        }
    }
}
