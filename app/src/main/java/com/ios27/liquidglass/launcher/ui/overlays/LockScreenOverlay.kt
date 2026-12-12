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
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPanel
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
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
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
            .background(Color.Black.copy(alpha = 0.25f))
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
        // Top Authentic iOS 27 Lock Screen Clock & Widgets
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 34.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = dateStr,
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = timeStr,
                color = Color.White.copy(alpha = 0.96f),
                fontSize = 86.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-2).sp
            )
            Spacer(Modifier.height(6.dp))
            LiquidGlassPanel(
                hazeState = hazeState,
                settings = settings,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFACC15), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (settings.isArabic) "${weather.cityAr} ${weather.tempC}° • ${weather.conditionAr} • $batteryPercent%" else "${weather.cityEn} ${weather.tempC}° • $batteryPercent%",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Bottom Stacked Notifications + iOS Flashlight & Camera Buttons + Home Bar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
        ) {
            notifications.take(2).forEach { n ->
                LiquidGlassPanel(
                    hazeState = hazeState,
                    settings = settings,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column {
                        Text(n.appName, color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(n.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (n.text.isNotBlank()) {
                            Text(n.text, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPanel(
                    hazeState = hazeState,
                    settings = settings,
                    shape = CircleShape,
                    tintOverride = if (isFlashlightOn) Color(0xFFF59E0B).copy(alpha = 0.85f) else null,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(54.dp).clickable { onToggleFlashlight() }
                ) {
                    Icon(Icons.Rounded.FlashlightOn, null, tint = Color.White, modifier = Modifier.align(Alignment.Center).size(24.dp))
                }

                Text(
                    text = if (settings.isArabic) "اسحب للأعلى للفتح" else "Swipe up to open",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onUnlock() }
                )

                LiquidGlassPanel(
                    hazeState = hazeState,
                    settings = settings,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(54.dp).clickable { onOpenCamera() }
                ) {
                    Icon(Icons.Rounded.CameraAlt, null, tint = Color.White, modifier = Modifier.align(Alignment.Center).size(24.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            // Authentic iPhone Home Indicator Bar
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .clickable { onUnlock() }
            )
        }
    }
}
