package com.ios27.liquidglass.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.FocusMode
import com.ios27.liquidglass.launcher.data.WeatherInfo

@Composable
fun ProDynamicIsland(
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
    onOpenLockScreen: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val pillWidth by animateDpAsState(
        targetValue = if (expanded) 340.dp else if (timerSecondsLeft > 0 || focusMode != FocusMode.NONE) 216.dp else 168.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "islandWidth"
    )
    val pillHeight by animateDpAsState(
        targetValue = if (expanded) 136.dp else 36.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "islandHeight"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 30.dp else 20.dp,
        label = "islandCorner"
    )

    val rimBrush = Brush.linearGradient(
        listOf(
            Color(0xFF38BDF8).copy(alpha = 0.7f),
            Color.White.copy(alpha = 0.25f),
            Color(0xFFEC4899).copy(alpha = 0.7f)
        )
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(pillHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(Color(0xF206080D))
                .border(1.dp, rimBrush, RoundedCornerShape(cornerRadius))
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = !expanded
                }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(targetState = expanded, label = "islandContent") { isExp ->
                if (!isExp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (timerSecondsLeft > 0) {
                                Icon(Icons.Rounded.Timer, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = String.format("%02d:%02d", timerSecondsLeft / 60, timerSecondsLeft % 60),
                                    color = Color(0xFFF59E0B),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (focusMode != FocusMode.NONE) {
                                Icon(Icons.Rounded.DoNotDisturbOn, null, tint = Color(0xFFA855F7), modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) focusMode.labelAr else focusMode.labelEn,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFACC15), modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${weather.tempC}°", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (notificationCount > 0) {
                                Box(
                                    modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(0xFFEF4444)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(notificationCount.coerceAtMost(9).toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(6.dp))
                            }
                            Icon(
                                imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = if (isCharging || batteryPercent > 25) Color(0xFF4ADE80) else Color(0xFFEF4444),
                                modifier = Modifier.size(15.dp)
                            )
                            Text("$batteryPercent%", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "الجزيرة التفاعلية iOS 27" else "iOS 27 Dynamic Island",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isArabic) "${weather.cityAr} ${weather.tempC}° • البطارية $batteryPercent%" else "${weather.cityEn} ${weather.tempC}° • Battery $batteryPercent%",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = { expanded = false; onOpenSiri() },
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF6366F1).copy(alpha = 0.35f))
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFF93C5FD), modifier = Modifier.size(17.dp))
                                }
                                IconButton(
                                    onClick = { expanded = false; onOpenNotifications() },
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f))
                                ) {
                                    Icon(Icons.Rounded.Notifications, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                }
                                IconButton(
                                    onClick = { expanded = false; onOpenLockScreen() },
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF0EA5E9).copy(alpha = 0.32f))
                                ) {
                                    Icon(Icons.Rounded.Lock, null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(17.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isArabic) "التحكم بالوسائط" else "Media Controls",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onMediaPrev, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = onMediaPlayPause, modifier = Modifier.size(34.dp)) {
                                    Icon(
                                        if (isPlayingMedia) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        null,
                                        tint = Color(0xFF38BDF8),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(onClick = onMediaNext, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
