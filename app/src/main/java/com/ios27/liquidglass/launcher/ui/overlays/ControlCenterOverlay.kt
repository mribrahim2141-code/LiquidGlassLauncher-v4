package com.ios27.liquidglass.launcher.ui.overlays

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.FocusMode
import com.ios27.liquidglass.launcher.data.GlassStyle
import com.ios27.liquidglass.launcher.data.IconStyle
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassActionButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPanel
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidWallpapers
import dev.chrisbanes.haze.HazeState

@Composable
fun ControlCenterOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    isFlashlightOn: Boolean,
    isSilentOrVibrate: Boolean,
    brightness: Float,
    volume: Float,
    isPlayingMedia: Boolean,
    onClose: () -> Unit,
    onOpenInternetPanel: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenMobileData: () -> Unit,
    onOpenAirplane: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleRinger: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateSettings: (LauncherSettings) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 2 })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (settings.isArabic) "مركز التحكم iOS 27" else "iOS 27 Control Center",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(2) { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (pagerState.currentPage == idx) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (pagerState.currentPage == idx) Color.White else Color.White.copy(alpha = 0.35f))
                        )
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
            }

            Spacer(Modifier.height(10.dp))

            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                if (page == 0) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiquidGlassActionButton(Icons.Rounded.Wifi, if (settings.isArabic) "واي فاي" else "Wi-Fi", true, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f), onOpenInternetPanel)
                                        LiquidGlassActionButton(Icons.Rounded.Bluetooth, if (settings.isArabic) "بلوتوث" else "BT", true, hazeState, settings, Color(0xFF3B82F6), Modifier.weight(1f), onOpenBluetooth)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiquidGlassActionButton(Icons.Rounded.SignalCellularAlt, if (settings.isArabic) "بيانات" else "Data", true, hazeState, settings, Color(0xFF22C55E), Modifier.weight(1f), onOpenMobileData)
                                        LiquidGlassActionButton(Icons.Rounded.AirplanemodeActive, if (settings.isArabic) "طيران" else "Flight", false, hazeState, settings, Color(0xFFF97316), Modifier.weight(1f), onOpenAirplane)
                                    }
                                }
                            }

                            LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.weight(1f).height(152.dp), contentPadding = PaddingValues(12.dp)) {
                                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (settings.isArabic) "المشغّل الصوتي" else "Now Playing", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(if (settings.isArabic) "تحكم مباشر بوسائط النظام" else "System Media Control", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = onMediaPrev, modifier = Modifier.size(34.dp)) { Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White) }
                                        IconButton(onClick = onMediaPlayPause, modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))) {
                                            Icon(if (isPlayingMedia) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White)
                                        }
                                        IconButton(onClick = onMediaNext, modifier = Modifier.size(34.dp)) { Icon(Icons.Rounded.SkipNext, null, tint = Color.White) }
                                    }
                                }
                            }
                        }

                        LiquidGlassPanel(hazeState = hazeState, settings = settings, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Brightness6, null, tint = Color(0xFFFACC15), modifier = Modifier.size(20.dp))
                                    Slider(value = brightness, onValueChange = onBrightnessChange, valueRange = 0.1f..1f, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFFFACC15)), modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.VolumeUp, null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                                    Slider(value = volume, onValueChange = onVolumeChange, valueRange = 0f..1f, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF38BDF8)), modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidGlassActionButton(Icons.Rounded.FlashlightOn, if (settings.isArabic) "الكشاف" else "Flashlight", isFlashlightOn, hazeState, settings, Color(0xFFF59E0B), Modifier.weight(1f), onToggleFlashlight)
                            LiquidGlassActionButton(if (isSilentOrVibrate) Icons.Rounded.Vibration else Icons.Rounded.NotificationsActive, if (settings.isArabic) (if (isSilentOrVibrate) "اهتزاز" else "رنين") else (if (isSilentOrVibrate) "Vibrate" else "Ring"), isSilentOrVibrate, hazeState, settings, Color(0xFFEF4444), Modifier.weight(1f), onToggleRinger)
                            LiquidGlassActionButton(Icons.Rounded.DoNotDisturbOn, if (settings.isArabic) settings.focusMode.labelAr else settings.focusMode.labelEn, settings.focusMode != FocusMode.NONE, hazeState, settings, Color(0xFFA855F7), Modifier.weight(1f)) {
                                val next = FocusMode.entries[(settings.focusMode.ordinal + 1) % FocusMode.entries.size]
                                onUpdateSettings(settings.copy(focusMode = next))
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidGlassActionButton(Icons.Rounded.CameraAlt, if (settings.isArabic) "الكاميرا" else "Camera", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f)) { onClose(); onOpenCamera() }
                            LiquidGlassActionButton(Icons.Rounded.Calculate, if (settings.isArabic) "الحاسبة" else "Calc", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f)) { onClose(); onOpenCalculator() }
                            LiquidGlassActionButton(Icons.Rounded.EditNote, if (settings.isArabic) "الملاحظات" else "Notes", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f)) { onClose(); onOpenNotes() }
                            LiquidGlassActionButton(Icons.Rounded.Timer, if (settings.isArabic) "المؤقت" else "Timer", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f)) { onClose(); onOpenTimer() }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (settings.isArabic) "نمط الزجاج السائل (Liquid Glass)" else "Liquid Glass Mode", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GlassStyle.entries.forEach { style ->
                                        LiquidGlassPillButton(if (settings.isArabic) style.labelAr else style.labelEn, null, settings.glassStyle == style, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f)) {
                                            onUpdateSettings(settings.copy(glassStyle = style))
                                        }
                                    }
                                }
                            }
                        }

                        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (settings.isArabic) "نمط أيقونات iOS 27" else "iOS 27 Icon Style", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconStyle.entries.forEach { style ->
                                        LiquidGlassPillButton(if (settings.isArabic) style.labelAr else style.labelEn, null, settings.iconStyle == style, hazeState, settings, Color(0xFF6366F1), Modifier.weight(1f)) {
                                            onUpdateSettings(settings.copy(iconStyle = style))
                                        }
                                    }
                                }
                            }
                        }

                        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (settings.isArabic) "خلفيات iOS 27 التفاعلية" else "iOS 27 Wallpapers", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LiquidWallpapers.palettes.forEachIndexed { idx, (_, colors) ->
                                        Box(
                                            modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(colors)).clickable {
                                                onUpdateSettings(settings.copy(wallpaperIndex = idx))
                                            }
                                        ) {
                                            if (settings.wallpaperIndex == idx) {
                                                Box(modifier = Modifier.align(Alignment.Center).size(14.dp).clip(CircleShape).background(Color.White))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LiquidGlassPillButton(if (settings.isArabic) "فتح إعدادات الآيفون المتقدمة" else "Open Full iOS Settings", Icons.Rounded.Settings, true, hazeState, settings, Color(0xFF0EA5E9), Modifier.fillMaxWidth()) {
                            onClose(); onOpenSettings()
                        }
                    }
                }
            }
        }
    }
}
