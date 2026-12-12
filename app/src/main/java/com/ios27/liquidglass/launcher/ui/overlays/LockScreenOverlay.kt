package com.ios27.liquidglass.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.data.NotificationItem
import com.ios27.liquidglass.launcher.data.WeatherInfo
import com.ios27.liquidglass.launcher.ui.theme.LiquidCircleButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    weather: WeatherInfo,
    batteryPercent: Int,
    notifications: List<NotificationItem>,
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onUnlock: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) { nowMillis = System.currentTimeMillis(); delay(1000L) }
    }
    val locale = if (settings.isArabic) Locale("ar") else Locale.ENGLISH
    val dateStr = remember(nowMillis / 60000L, settings.isArabic) {
        SimpleDateFormat("EEEE، d MMMM", locale).format(Date(nowMillis))
    }
    val timeStr = remember(nowMillis / 60000L) {
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date(nowMillis))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.18f))
            .pointerInput(Unit) {
                var drag = 0f
                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onVerticalDrag = { _, dy -> drag += dy },
                    onDragEnd = { if (drag < -90f) onUnlock() }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(top = 38.dp)
        ) {
            Icon(Icons.Rounded.LockOpen, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(6.dp))
            Text(dateStr, color = Color.White.copy(alpha = 0.94f), fontSize = 19.sp, fontWeight = FontWeight.Medium)
            Text(timeStr, color = Color.White.copy(alpha = 0.95f), fontSize = 92.sp, fontWeight = FontWeight.Bold, letterSpacing = (-3).sp)
            LiquidGlassSurface(hazeState = hazeState, settings = settings, shape = CircleShape, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFFD60A), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (settings.isArabic) "${weather.cityAr} ${weather.tempC}° • ${weather.conditionAr} • $batteryPercent%" else "${weather.cityEn} ${weather.tempC}° • $batteryPercent%",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            notifications.take(2).forEach { n ->
                LiquidGlassSurface(hazeState = hazeState, settings = settings, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column {
                        Text(n.appName, color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(n.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (n.text.isNotBlank()) Text(n.text, color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                LiquidCircleButton(Icons.Rounded.FlashlightOn, isFlashlightOn, Color(0xFFFF9F0A), hazeState, settings, 54, onToggleFlashlight)
                Text(if (settings.isArabic) "اسحب للأعلى للفتح" else "Swipe up to open", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, modifier = Modifier.clickable { onUnlock() })
                LiquidCircleButton(Icons.Rounded.CameraAlt, false, Color(0xFF007AFF), hazeState, settings, 54, onOpenCamera)
            }
            Spacer(Modifier.height(18.dp))
            Box(modifier = Modifier.width(136.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.9f)).clickable { onUnlock() })
        }
    }
}
