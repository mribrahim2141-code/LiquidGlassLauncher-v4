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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.FocusMode
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.ui.theme.LiquidCircleButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassSurface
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
    onOpenSiri: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateSettings: (LauncherSettings) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable { onClose() }
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            // Row 1: Authentic iPhone 2x2 Connectivity Pod + 2x2 Now Playing Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LiquidGlassSurface(
                    hazeState = hazeState,
                    settings = settings,
                    shape = RoundedCornerShape(32.dp),
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.weight(1f).height(162.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LiquidCircleButton(Icons.Rounded.AirplanemodeActive, false, Color(0xFFFF9F0A), hazeState, settings, 58, onOpenAirplane)
                            LiquidCircleButton(Icons.Rounded.SignalCellularAlt, true, Color(0xFF34C759), hazeState, settings, 58, onOpenMobileData)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LiquidCircleButton(Icons.Rounded.Wifi, true, Color(0xFF007AFF), hazeState, settings, 58, onOpenInternetPanel)
                            LiquidCircleButton(Icons.Rounded.Bluetooth, true, Color(0xFF007AFF), hazeState, settings, 58, onOpenBluetooth)
                        }
                    }
                }

                LiquidGlassSurface(
                    hazeState = hazeState,
                    settings = settings,
                    shape = RoundedCornerShape(32.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.weight(1f).height(162.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(if (settings.isArabic) "الوسائط" else "Not Playing", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(if (settings.isArabic) "iPhone Audio" else "iPhone Audio", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onMediaPrev, modifier = Modifier.size(34.dp)) { Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White) }
                            IconButton(onClick = onMediaPlayPause, modifier = Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))) {
                                Icon(if (isPlayingMedia) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White)
                            }
                            IconButton(onClick = onMediaNext, modifier = Modifier.size(34.dp)) { Icon(Icons.Rounded.SkipNext, null, tint = Color.White) }
                        }
                    }
                }
            }

            // Row 2: Left (Focus Pill + Lock & Ringer Circles) + Right (Authentic iOS Vertical Brightness & Volume Capsules!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).height(166.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LiquidCircleButton(
                            icon = if (isSilentOrVibrate) Icons.Rounded.Vibration else Icons.Rounded.NotificationsActive,
                            active = isSilentOrVibrate,
                            activeColor = Color(0xFFFF3B30),
                            hazeState = hazeState,
                            settings = settings,
                            sizeDp = 68,
                            onClick = onToggleRinger
                        )
                        LiquidCircleButton(
                            icon = Icons.Rounded.Lock,
                            active = false,
                            activeColor = Color(0xFF007AFF),
                            hazeState = hazeState,
                            settings = settings,
                            sizeDp = 68,
                            onClick = { onClose(); onOpenLockScreen() }
                        )
                    }

                    // Authentic iPhone Focus Mode Pill
                    LiquidGlassSurface(
                        hazeState = hazeState,
                        settings = settings,
                        shape = RoundedCornerShape(30.dp),
                        tintOverride = if (settings.focusMode != FocusMode.NONE) Color(0xFF5E5CE6).copy(alpha = 0.80f) else null,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clickable {
                                val next = FocusMode.entries[(settings.focusMode.ordinal + 1) % FocusMode.entries.size]
                                onUpdateSettings(settings.copy(focusMode = next))
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.DoNotDisturbOn, null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (settings.isArabic) settings.focusMode.labelAr else settings.focusMode.labelEn,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Authentic iPhone Vertical Glass Capsules (Brightness & Volume)
                Row(
                    modifier = Modifier.weight(1f).height(166.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IosVerticalCapsuleSlider(
                        value = brightness,
                        icon = Icons.Rounded.Brightness6,
                        hazeState = hazeState,
                        settings = settings,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onValueChange = onBrightnessChange
                    )
                    IosVerticalCapsuleSlider(
                        value = volume,
                        icon = Icons.Rounded.VolumeUp,
                        hazeState = hazeState,
                        settings = settings,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onValueChange = onVolumeChange
                    )
                }
            }

            // Row 3: Authentic Circular iOS 27 Quick Tools
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidCircleButton(Icons.Rounded.FlashlightOn, isFlashlightOn, Color(0xFFFF9F0A), hazeState, settings, 68, onToggleFlashlight)
                LiquidCircleButton(Icons.Rounded.Timer, false, Color(0xFFFF9F0A), hazeState, settings, 68) { onClose(); onOpenTimer() }
                LiquidCircleButton(Icons.Rounded.Calculate, false, Color(0xFF007AFF), hazeState, settings, 68) { onClose(); onOpenCalculator() }
                LiquidCircleButton(Icons.Rounded.CameraAlt, false, Color(0xFF007AFF), hazeState, settings, 68) { onClose(); onOpenCamera() }
            }

            // Row 4: Notes, Siri Glow, Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LiquidCircleButton(Icons.Rounded.EditNote, false, Color(0xFFFFCC00), hazeState, settings, 64) { onClose(); onOpenNotes() }
                LiquidCircleButton(Icons.Rounded.AutoAwesome, true, Color(0xFF5E5CE6), hazeState, settings, 64) { onClose(); onOpenSiri() }
                LiquidCircleButton(Icons.Rounded.Settings, false, Color(0xFF8E8E93), hazeState, settings, 64) { onClose(); onOpenSettings() }
            }

            Spacer(Modifier.weight(1f))

            // Swipe-up Home Indicator to dismiss Control Center
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(134.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .clickable { onClose() }
            )
        }
    }
}

@Composable
private fun IosVerticalCapsuleSlider(
    value: Float,
    icon: ImageVector,
    hazeState: HazeState,
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    val clamped = value.coerceIn(0.05f, 1f)
    LiquidGlassSurface(
        hazeState = hazeState,
        settings = settings,
        shape = RoundedCornerShape(30.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.pointerInput(clamped) {
            detectVerticalDragGestures { _, dragAmount ->
                val delta = -dragAmount / size.height.toFloat().coerceAtLeast(1f)
                onValueChange((clamped + delta).coerceIn(0.05f, 1f))
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Luminous white liquid fill rising from bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = clamped)
                    .background(Color.White.copy(alpha = 0.88f))
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (clamped > 0.28f) Color(0xFF1C1C1E) else Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .size(24.dp)
            )
        }
    }
}
