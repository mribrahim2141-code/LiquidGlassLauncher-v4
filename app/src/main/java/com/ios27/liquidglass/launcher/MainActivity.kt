package com.ios27.liquidglass.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.ios27.liquidglass.launcher.data.ActiveOverlay
import com.ios27.liquidglass.launcher.data.AppRepository
import com.ios27.liquidglass.launcher.data.IconStyle
import com.ios27.liquidglass.launcher.data.InstalledApp
import com.ios27.liquidglass.launcher.data.LauncherPrefs
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.data.WeatherInfo
import com.ios27.liquidglass.launcher.service.FloatingIslandService
import com.ios27.liquidglass.launcher.service.NotificationStore
import com.ios27.liquidglass.launcher.ui.components.ClockAndWeatherWidgetRow
import com.ios27.liquidglass.launcher.ui.components.InteractiveQuickButtonsBar
import com.ios27.liquidglass.launcher.ui.components.InteractiveTasksWidget
import com.ios27.liquidglass.launcher.ui.components.ProDynamicIsland
import com.ios27.liquidglass.launcher.ui.overlays.AppLibraryOverlay
import com.ios27.liquidglass.launcher.ui.overlays.AppLockOverlay
import com.ios27.liquidglass.launcher.ui.overlays.CalculatorOverlay
import com.ios27.liquidglass.launcher.ui.overlays.ControlCenterOverlay
import com.ios27.liquidglass.launcher.ui.overlays.LauncherSettingsOverlay
import com.ios27.liquidglass.launcher.ui.overlays.LockScreenOverlay
import com.ios27.liquidglass.launcher.ui.overlays.NotesOverlay
import com.ios27.liquidglass.launcher.ui.overlays.NotificationCenterOverlay
import com.ios27.liquidglass.launcher.ui.overlays.SiriEdgeGlowOverlay
import com.ios27.liquidglass.launcher.ui.overlays.SpotlightOverlay
import com.ios27.liquidglass.launcher.ui.overlays.TimerOverlay
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPanel
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidWallpaperBackground
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.delay

class MainActivity : FragmentActivity() {

    private var isFlashlightOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = LauncherPrefs(this)
        setContent {
            LauncherRoot(activity = this, prefs = prefs)
        }
    }

    fun setFloatingIslandEnabled(enable: Boolean): Boolean {
        val serviceIntent = Intent(this, FloatingIslandService::class.java)
        if (!enable) {
            stopService(serviceIntent)
            return false
        }
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            Toast.makeText(this, "فعّل صلاحية الظهور فوق التطبيقات ثم أعد التفعيل", Toast.LENGTH_LONG).show()
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        return true
    }

    fun toggleFlashlight(): Boolean {
        return try {
            val camManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = camManager.cameraIdList.firstOrNull() ?: return false
            isFlashlightOn = !isFlashlightOn
            camManager.setTorchMode(cameraId, isFlashlightOn)
            isFlashlightOn
        } catch (_: Exception) {
            Toast.makeText(this, "الكشاف غير متاح حالياً", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun dispatchMediaKey(keyCode: Int) {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    fun setWindowBrightness(value: Float) {
        val lp = window.attributes
        lp.screenBrightness = value.coerceIn(0.05f, 1f)
        window.attributes = lp
    }

    fun setMusicVolume(fraction: Float) {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, (fraction * max).toInt(), 0)
    }

    fun getMusicVolumeFraction(): Float {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return am.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max
    }

    fun toggleRingerMode(): Boolean {
        return try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val next = if (am.ringerMode == AudioManager.RINGER_MODE_NORMAL) AudioManager.RINGER_MODE_VIBRATE else AudioManager.RINGER_MODE_NORMAL
            am.ringerMode = next
            next != AudioManager.RINGER_MODE_NORMAL
        } catch (_: Exception) { false }
    }

    fun launchPackage(pkg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
    }

    fun openSafeIntent(action: String) {
        runCatching { startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) } }
    }

    fun showBiometricPrompt(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { onSuccess() }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("فتح التطبيق المحمي")
            .setNegativeButtonText("استخدام الرمز")
            .build()
        runCatching { prompt.authenticate(info) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherRoot(activity: MainActivity, prefs: LauncherPrefs) {
    var settings by remember { mutableStateOf(prefs.loadSettings()) }
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var tasks by remember { mutableStateOf(prefs.loadTasks()) }
    var weather by remember { mutableStateOf(WeatherInfo()) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var lockedTargetApp by remember { mutableStateOf<InstalledApp?>(null) }
    var contextMenuApp by remember { mutableStateOf<InstalledApp?>(null) }
    var isJiggleMode by remember { mutableStateOf(false) }

    var batteryPercent by remember { mutableIntStateOf(88) }
    var isCharging by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    var vibrateOn by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.75f) }
    var volume by remember { mutableFloatStateOf(activity.getMusicVolumeFraction()) }
    var isPlayingMedia by remember { mutableStateOf(false) }
    var timerSecondsLeft by remember { mutableIntStateOf(0) }

    val notifications by NotificationStore.notifications.collectAsState()
    val hazeState = remember { HazeState() }
    val haptic = LocalHapticFeedback.current

    val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by jiggleTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(130, easing = LinearEasing), RepeatMode.Reverse),
        label = "jiggleDeg"
    )

    LaunchedEffect(Unit) {
        apps = AppRepository.loadInstalledApps(activity)
        weather = AppRepository.fetchLiveWeather()
    }

    LaunchedEffect(timerSecondsLeft) {
        if (timerSecondsLeft > 0) {
            delay(1000L)
            timerSecondsLeft -= 1
        }
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                if (level >= 0 && scale > 0) batteryPercent = (level * 100) / scale
                val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        activity.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { runCatching { activity.unregisterReceiver(receiver) } }
    }

    fun updateSettings(newSettings: LauncherSettings) {
        settings = newSettings
        prefs.saveSettings(newSettings)
    }

    fun requestLaunch(app: InstalledApp) {
        if (isJiggleMode) {
            contextMenuApp = app
            return
        }
        if (settings.lockedPackages.contains(app.packageName)) lockedTargetApp = app
        else activity.launchPackage(app.packageName)
    }

    BackHandler(enabled = activeOverlay != ActiveOverlay.NONE || lockedTargetApp != null || isJiggleMode) {
        isJiggleMode = false
        lockedTargetApp = null
        activeOverlay = ActiveOverlay.NONE
    }

    val visibleApps = remember(apps, settings.hiddenPackages) {
        apps.filterNot { settings.hiddenPackages.contains(it.packageName) }
    }

    val dockApps = remember(visibleApps, settings.dockPackages) {
        if (settings.dockPackages.isNotEmpty()) {
            settings.dockPackages.mapNotNull { pkg -> visibleApps.find { it.packageName == pkg } }.take(4)
        } else visibleApps.take(4)
    }

    val iconColorFilter = remember(settings.iconStyle) {
        when (settings.iconStyle) {
            IconStyle.ORIGINAL -> null
            IconStyle.GLASS_TINT -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) })
            IconStyle.DARK_MODE -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
                0.78f, 0f, 0f, 0f, -15f,
                0f, 0.78f, 0f, 0f, -15f,
                0f, 0f, 0.85f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            )))
        }
    }

    val layoutDir = if (settings.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(activeOverlay) {
                    var dragSum = 0f
                    var startX = 0f
                    var startY = 0f
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            dragSum = 0f
                            startX = offset.x
                            startY = offset.y
                        },
                        onVerticalDrag = { _, dragAmount -> dragSum += dragAmount },
                        onDragEnd = {
                            if (activeOverlay == ActiveOverlay.NONE) {
                                val width = size.width.toFloat().coerceAtLeast(1f)
                                val topZone = startY < 260f
                                if (dragSum > 100f) {
                                    // Authentic iPhone pull-down zones: top-corner -> Control Center, opposite corner -> Notifications, middle -> Spotlight
                                    activeOverlay = when {
                                        topZone && startX > width * 0.65f -> ActiveOverlay.CONTROL_CENTER
                                        topZone && startX < width * 0.35f -> ActiveOverlay.NOTIFICATIONS
                                        else -> ActiveOverlay.SPOTLIGHT
                                    }
                                } else if (dragSum < -110f) {
                                    activeOverlay = ActiveOverlay.CONTROL_CENTER
                                }
                            }
                        }
                    )
                }
        ) {
            LiquidWallpaperBackground(
                wallpaperIndex = settings.wallpaperIndex,
                modifier = Modifier.haze(state = hazeState)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                // Top Bar: Pro Dynamic Island + Jiggle Done pill when editing
                Box(modifier = Modifier.fillMaxWidth()) {
                    ProDynamicIsland(
                        isArabic = settings.isArabic,
                        batteryPercent = batteryPercent,
                        isCharging = isCharging,
                        weather = weather,
                        focusMode = settings.focusMode,
                        timerSecondsLeft = timerSecondsLeft,
                        notificationCount = notifications.size,
                        isPlayingMedia = isPlayingMedia,
                        onMediaPrev = { activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                        onMediaPlayPause = {
                            isPlayingMedia = !isPlayingMedia
                            activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        },
                        onMediaNext = { activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                        onOpenNotifications = { activeOverlay = ActiveOverlay.NOTIFICATIONS },
                        onOpenSiri = { activeOverlay = ActiveOverlay.SIRI_GLOW },
                        onOpenLockScreen = { activeOverlay = ActiveOverlay.LOCK_SCREEN }
                    )

                    if (isJiggleMode) {
                        LiquidGlassPillButton(
                            text = if (settings.isArabic) "تم" else "Done",
                            icon = Icons.Rounded.Check,
                            active = true,
                            hazeState = hazeState,
                            settings = settings,
                            modifier = Modifier.align(Alignment.CenterEnd),
                            onClick = { isJiggleMode = false }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(settings.gridColumns),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item(span = { GridItemSpan(settings.gridColumns) }) {
                        ClockAndWeatherWidgetRow(
                            hazeState = hazeState,
                            settings = settings,
                            weather = weather,
                            batteryPercent = batteryPercent,
                            onOpenControlCenter = { activeOverlay = ActiveOverlay.CONTROL_CENTER }
                        )
                    }

                    item(span = { GridItemSpan(settings.gridColumns) }) {
                        InteractiveQuickButtonsBar(
                            hazeState = hazeState,
                            settings = settings,
                            isFlashlightOn = torchOn,
                            onToggleFlashlight = { torchOn = activity.toggleFlashlight() },
                            onOpenCalculator = { activeOverlay = ActiveOverlay.CALCULATOR },
                            onOpenNotes = { activeOverlay = ActiveOverlay.NOTES },
                            onOpenTimer = { activeOverlay = ActiveOverlay.TIMER },
                            onOpenSiri = { activeOverlay = ActiveOverlay.SIRI_GLOW },
                            onOpenLockScreen = { activeOverlay = ActiveOverlay.LOCK_SCREEN }
                        )
                    }

                    item(span = { GridItemSpan(settings.gridColumns) }) {
                        InteractiveTasksWidget(
                            tasks = tasks,
                            hazeState = hazeState,
                            settings = settings,
                            onToggleTask = { id ->
                                tasks = tasks.map { if (it.id == id) it.copy(completed = !it.completed) else it }
                                prefs.saveTasks(tasks)
                            }
                        )
                    }

                    items(visibleApps, key = { it.packageName }) { app ->
                        val isLocked = settings.lockedPackages.contains(app.packageName)
                        val iconShape = RoundedCornerShape(24) // Authentic iOS squircle curve
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .rotate(if (isJiggleMode) jiggleAngle else 0f)
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = { requestLaunch(app) },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        isJiggleMode = true
                                        contextMenuApp = app
                                    }
                                )
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(iconShape)
                                    .background(
                                        when (settings.iconStyle) {
                                            IconStyle.GLASS_TINT -> Color(0xFF38BDF8).copy(alpha = 0.25f)
                                            IconStyle.DARK_MODE -> Color(0xFF111827)
                                            IconStyle.ORIGINAL -> Color.Transparent
                                        }
                                    )
                                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), iconShape)
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        colorFilter = iconColorFilter,
                                        modifier = Modifier.fillMaxSize().clip(iconShape)
                                    )
                                }
                                if (isLocked) {
                                    Icon(
                                        Icons.Rounded.Lock, null, tint = Color(0xFF38BDF8),
                                        modifier = Modifier.align(Alignment.TopEnd).size(16.dp).clip(RoundedCornerShape(6.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(2.dp)
                                    )
                                }
                            }
                            if (settings.showAppLabels) {
                                Spacer(Modifier.height(4.dp))
                                Text(app.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                // Authentic iPhone Search / Library / Settings Pill
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPillButton(if (settings.isArabic) "بحث" else "Search", Icons.Rounded.Search, false, hazeState, settings) { activeOverlay = ActiveOverlay.SPOTLIGHT }
                    Spacer(Modifier.size(8.dp))
                    LiquidGlassPillButton(if (settings.isArabic) "المكتبة" else "Library", Icons.Rounded.Apps, false, hazeState, settings) { activeOverlay = ActiveOverlay.APP_LIBRARY }
                    Spacer(Modifier.size(8.dp))
                    LiquidGlassPillButton(if (settings.isArabic) "الإعدادات" else "Settings", Icons.Rounded.Settings, false, hazeState, settings) { activeOverlay = ActiveOverlay.SETTINGS }
                }

                // Floating Liquid Glass Dock
                LiquidGlassPanel(
                    hazeState = hazeState,
                    settings = settings,
                    shape = RoundedCornerShape(28.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        dockApps.forEach { app ->
                            val dockShape = RoundedCornerShape(24)
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(dockShape)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), dockShape)
                                    .combinedClickable(onClick = { requestLaunch(app) }, onLongClick = { contextMenuApp = app })
                            ) {
                                if (app.icon != null) {
                                    Image(bitmap = app.icon, contentDescription = app.label, colorFilter = iconColorFilter, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }

                // Authentic iPhone Bottom Home Indicator Bar
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(124.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.72f))
                        .clickable { activeOverlay = ActiveOverlay.CONTROL_CENTER }
                )
            }

            // Overlays
            AnimatedVisibility(visible = activeOverlay == ActiveOverlay.LOCK_SCREEN, enter = fadeIn(), exit = slideOutVertically { -it } + fadeOut()) {
                LockScreenOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    weather = weather,
                    batteryPercent = batteryPercent,
                    notifications = notifications,
                    isFlashlightOn = torchOn,
                    onToggleFlashlight = { torchOn = activity.toggleFlashlight() },
                    onOpenCamera = { activeOverlay = ActiveOverlay.NONE; activity.openSafeIntent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) },
                    onUnlock = { activeOverlay = ActiveOverlay.NONE }
                )
            }

            AnimatedVisibility(visible = activeOverlay == ActiveOverlay.CONTROL_CENTER, enter = slideInVertically { -it / 2 } + fadeIn(), exit = slideOutVertically { -it / 2 } + fadeOut()) {
                ControlCenterOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    isFlashlightOn = torchOn,
                    isSilentOrVibrate = vibrateOn,
                    brightness = brightness,
                    volume = volume,
                    isPlayingMedia = isPlayingMedia,
                    onClose = { activeOverlay = ActiveOverlay.NONE },
                    onOpenInternetPanel = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) activity.openSafeIntent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                        else activity.openSafeIntent(Settings.ACTION_WIFI_SETTINGS)
                    },
                    onOpenBluetooth = { activity.openSafeIntent(Settings.ACTION_BLUETOOTH_SETTINGS) },
                    onOpenMobileData = { activity.openSafeIntent(Settings.ACTION_DATA_ROAMING_SETTINGS) },
                    onOpenAirplane = { activity.openSafeIntent(Settings.ACTION_AIRPLANE_MODE_SETTINGS) },
                    onToggleFlashlight = { torchOn = activity.toggleFlashlight() },
                    onToggleRinger = { vibrateOn = activity.toggleRingerMode() },
                    onBrightnessChange = { brightness = it; activity.setWindowBrightness(it) },
                    onVolumeChange = { volume = it; activity.setMusicVolume(it) },
                    onMediaPrev = { activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                    onMediaPlayPause = { isPlayingMedia = !isPlayingMedia; activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                    onMediaNext = { activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                    onOpenCamera = { activity.openSafeIntent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) },
                    onOpenCalculator = { activeOverlay = ActiveOverlay.CALCULATOR },
                    onOpenNotes = { activeOverlay = ActiveOverlay.NOTES },
                    onOpenTimer = { activeOverlay = ActiveOverlay.TIMER },
                    onOpenSettings = { activeOverlay = ActiveOverlay.SETTINGS },
                    onUpdateSettings = { updateSettings(it) }
                )
            }

            if (activeOverlay == ActiveOverlay.SPOTLIGHT) {
                SpotlightOverlay(visibleApps, hazeState, settings, { requestLaunch(it) }, { q ->
                    activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(q)}")))
                }) { activeOverlay = ActiveOverlay.NONE }
            }

            if (activeOverlay == ActiveOverlay.APP_LIBRARY) {
                AppLibraryOverlay(visibleApps, hazeState, settings, { requestLaunch(it) }) { activeOverlay = ActiveOverlay.NONE }
            }

            if (activeOverlay == ActiveOverlay.NOTIFICATIONS) {
                NotificationCenterOverlay(notifications, hazeState, settings, { NotificationStore.dismiss(it) }, { NotificationStore.clearAll() }, { activity.openSafeIntent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }) { activeOverlay = ActiveOverlay.NONE }
            }

            if (activeOverlay == ActiveOverlay.SIRI_GLOW) {
                SiriEdgeGlowOverlay(hazeState, settings, { cmd ->
                    when (cmd) {
                        "torch" -> torchOn = activity.toggleFlashlight()
                        "calc" -> activeOverlay = ActiveOverlay.CALCULATOR
                        "camera" -> activity.openSafeIntent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                        "lock" -> activeOverlay = ActiveOverlay.LOCK_SCREEN
                        "notes" -> activeOverlay = ActiveOverlay.NOTES
                        "settings" -> activeOverlay = ActiveOverlay.SETTINGS
                    }
                }) { activeOverlay = ActiveOverlay.NONE }
            }

            if (activeOverlay == ActiveOverlay.CALCULATOR) CalculatorOverlay(hazeState, settings) { activeOverlay = ActiveOverlay.NONE }
            if (activeOverlay == ActiveOverlay.NOTES) NotesOverlay(prefs.loadNotes(), hazeState, settings, { prefs.saveNotes(it) }) { activeOverlay = ActiveOverlay.NONE }
            if (activeOverlay == ActiveOverlay.TIMER) TimerOverlay(timerSecondsLeft, hazeState, settings, { timerSecondsLeft = it }, { timerSecondsLeft = 0 }) { activeOverlay = ActiveOverlay.NONE }

            if (activeOverlay == ActiveOverlay.SETTINGS) {
                LauncherSettingsOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    onUpdateSettings = { updateSettings(it) },
                    onToggleFloatingIsland = { wantOn ->
                        val active = activity.setFloatingIslandEnabled(wantOn)
                        updateSettings(settings.copy(floatingIslandEverywhere = active))
                    },
                    onSetDefaultHome = { activity.openSafeIntent(Settings.ACTION_HOME_SETTINGS) },
                    onOpenNotificationAccess = { activity.openSafeIntent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) },
                    onOpenSystemSettings = { activity.openSafeIntent(Settings.ACTION_SETTINGS) },
                    onClose = { activeOverlay = ActiveOverlay.NONE }
                )
            }

            val targetLock = lockedTargetApp
            if (targetLock != null) {
                AppLockOverlay(
                    appName = targetLock.label,
                    expectedPin = settings.appLockPin,
                    hazeState = hazeState,
                    settings = settings,
                    onBiometricPrompt = {
                        activity.showBiometricPrompt {
                            val pkg = targetLock.packageName
                            lockedTargetApp = null
                            activity.launchPackage(pkg)
                        }
                    },
                    onUnlocked = {
                        val pkg = targetLock.packageName
                        lockedTargetApp = null
                        activity.launchPackage(pkg)
                    },
                    onCancel = { lockedTargetApp = null }
                )
            }

            val menuApp = contextMenuApp
            if (menuApp != null) {
                val isPinned = settings.dockPackages.contains(menuApp.packageName)
                val isLocked = settings.lockedPackages.contains(menuApp.packageName)
                AlertDialog(
                    onDismissRequest = { contextMenuApp = null },
                    title = { Text(menuApp.label) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                val updatedDock = if (isPinned) settings.dockPackages - menuApp.packageName else (settings.dockPackages + menuApp.packageName).takeLast(4)
                                updateSettings(settings.copy(dockPackages = updatedDock))
                                contextMenuApp = null
                            }) { Text(if (isPinned) "إزالة من الشريط السفلي (Dock)" else "تثبيت في الشريط السفلي (Dock)") }
                            TextButton(onClick = {
                                val updatedLocks = if (isLocked) settings.lockedPackages - menuApp.packageName else settings.lockedPackages + menuApp.packageName
                                updateSettings(settings.copy(lockedPackages = updatedLocks))
                                contextMenuApp = null
                            }) { Text(if (isLocked) "إلغاء قفل التطبيق" else "قفل التطبيق بالبصمة والرمز") }
                            TextButton(onClick = {
                                activity.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", menuApp.packageName, null)))
                                contextMenuApp = null
                            }) { Text("معلومات التطبيق") }
                        }
                    },
                    confirmButton = { TextButton(onClick = { contextMenuApp = null }) { Text(if (settings.isArabic) "إغلاق" else "Close") } }
                )
            }
        }
    }
}
