package com.ios27.liquidglass.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.FocusMode
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.data.WeatherInfo
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IosTopStatusBarWithIsland(
    isArabic: Boolean,
    batteryPercent: Int,
    isCharging: Boolean,
    weather: WeatherInfo,
    focusMode: FocusMode,
    timerSecondsLeft: Int,
    notificationCount: Int,
    isPlayingMedia: Boolean,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSiri: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(10_000L)
        }
    }
    val clockStr = remember(nowMillis / 60000L) {
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date(nowMillis))
    }

    val pillWidth by animateDpAsState(
        targetValue = if (expanded) 340.dp else if (timerSecondsLeft > 0) 156.dp else 118.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "islandW"
    )
    val pillHeight by animateDpAsState(
        targetValue = if (expanded) 132.dp else 33.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "islandH"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        if (!expanded) {
            // Left: Authentic iPhone Time
            Text(
                text = clockStr,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .clickable { onOpenNotifications() }
            )

            // Right: Authentic iPhone Signal + Wi-Fi + Battery Capsule (tapping opens Control Center)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .clickable { onOpenControlCenter() }
            ) {
                Icon(Icons.Rounded.SignalCellularAlt, null, tint = Color.White, modifier = Modifier.size(15.dp))
                Icon(Icons.Rounded.Wifi, null, tint = Color.White, modifier = Modifier.size(15.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isCharging) Color(0xFF34C759) else Color.White.copy(alpha = 0.25f))
                        .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text("$batteryPercent", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Center: Authentic Pitch-Black iPhone Dynamic Island
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(pillWidth)
                .height(pillHeight)
                .clip(RoundedCornerShape(if (expanded) 34.dp else 20.dp))
                .background(Color(0xFF040507))
                .border(
                    width = 0.8.dp,
                    color = if (expanded) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(if (expanded) 34.dp else 20.dp)
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = !expanded
                }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(targetState = expanded, label = "islandBody") { isExp ->
                if (!isExp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (timerSecondsLeft > 0) {
                            Icon(Icons.Rounded.Timer, null, tint = Color(0xFFFF9F0A), modifier = Modifier.size(14.dp))
                            Text(
                                text = String.format("%02d:%02d", timerSecondsLeft / 60, timerSecondsLeft % 60),
                                color = Color(0xFFFF9F0A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            // Subtle Face ID lens dot + notification dot just like iPhone 16/17 Pro
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF141824)))
                            if (notificationCount > 0) {
                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF34C759)))
                            } else {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF0F172A)))
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(if (isArabic) "الجزيرة التفاعلية" else "Dynamic Island", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isArabic) "${weather.cityAr} ${weather.tempC}° • ${focusMode.labelAr}" else "${weather.cityEn} ${weather.tempC}°",
                                    color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = { expanded = false; onOpenSiri() }, modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF5E5CE6).copy(alpha = 0.4f))) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { expanded = false; onOpenNotifications() }, modifier = Modifier.size(30.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f))) {
                                    Icon(Icons.Rounded.Notifications, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { expanded = false; onOpenLockScreen() }, modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF007AFF).copy(alpha = 0.4f))) {
                                    Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 12.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isArabic) "الوسائط" else "Now Playing", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                            Row {
                                IconButton(onClick = onMediaPrev, modifier = Modifier.size(30.dp)) { Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(19.dp)) }
                                IconButton(onClick = onMediaPlayPause, modifier = Modifier.size(32.dp)) { Icon(if (isPlayingMedia) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(21.dp)) }
                                IconButton(onClick = onMediaNext, modifier = Modifier.size(30.dp)) { Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(19.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Authentic iPhone 2x2 Weather + 2x2 Apple Clock Widgets (clean, spacious, zero clutter)
 */
@Composable
fun IosHomeWidgetsRow(
    hazeState: HazeState,
    settings: LauncherSettings,
    weather: WeatherInfo,
    onOpenControlCenter: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left 2x2 Apple Weather Widget
        LiquidGlassSurface(
            hazeState = hazeState,
            settings = settings,
            shape = RoundedCornerShape(26.dp),
            tintOverride = Color(0xFF1D4ED8).copy(alpha = 0.34f),
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .weight(1f)
                .height(158.dp)
                .clickable { onOpenControlCenter() }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (settings.isArabic) weather.cityAr else weather.cityEn,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${weather.tempC}°",
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1.5).sp
                    )
                }
                Column {
                    Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFFD60A), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (settings.isArabic) weather.conditionAr else weather.conditionEn,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (settings.isArabic) "ع:${weather.highC}°  ص:${weather.lowC}°" else "H:${weather.highC}°  L:${weather.lowC}°",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Right 2x2 Authentic Apple Analog Clock Widget (isolated 1-second tick for 120Hz)
        LiquidGlassSurface(
            hazeState = hazeState,
            settings = settings,
            shape = RoundedCornerShape(26.dp),
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(158.dp)
        ) {
            AppleAnalogClockFace(modifier = Modifier.align(Alignment.Center).size(126.dp))
        }
    }
}

@Composable
private fun AppleAnalogClockFace(modifier: Modifier = Modifier) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }

    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(r, r)
        // Translucent luminous Apple dial
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.10f)),
                center = c,
                radius = r
            ),
            radius = r,
            center = c
        )
        // 60 minute/hour ticks like Apple Watch / iOS Clock widget
        for (i in 0 until 60) {
            val isHour = i % 5 == 0
            val angle = (i * 6.0 - 90.0) * PI / 180.0
            val inner = if (isHour) r * 0.78f else r * 0.86f
            val outer = r * 0.93f
            drawLine(
                color = if (isHour) Color.White else Color.White.copy(alpha = 0.45f),
                start = Offset(c.x + (inner * cos(angle)).toFloat(), c.y + (inner * sin(angle)).toFloat()),
                end = Offset(c.x + (outer * cos(angle)).toFloat(), c.y + (outer * sin(angle)).toFloat()),
                strokeWidth = if (isHour) 2.6f else 1.2f,
                cap = StrokeCap.Round
            )
        }
        val sec = cal.get(Calendar.SECOND)
        val min = cal.get(Calendar.MINUTE)
        val hr = cal.get(Calendar.HOUR)
        val hrAngle = ((hr + min / 60f) * 30.0 - 90.0) * PI / 180.0
        val minAngle = (min * 6.0 - 90.0) * PI / 180.0
        val secAngle = (sec * 6.0 - 90.0) * PI / 180.0

        drawLine(Color.White, c, Offset(c.x + (r * 0.46f * cos(hrAngle)).toFloat(), c.y + (r * 0.46f * sin(hrAngle)).toFloat()), 5f, StrokeCap.Round)
        drawLine(Color.White, c, Offset(c.x + (r * 0.68f * cos(minAngle)).toFloat(), c.y + (r * 0.68f * sin(minAngle)).toFloat()), 3.4f, StrokeCap.Round)
        drawLine(Color(0xFFFF9F0A), c, Offset(c.x + (r * 0.78f * cos(secAngle)).toFloat(), c.y + (r * 0.78f * sin(secAngle)).toFloat()), 1.8f, StrokeCap.Round)
        drawCircle(Color(0xFFFF9F0A), radius = 4.2f, center = c)
    }
}
