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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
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
import com.ios27.liquidglass.launcher.ui.components.IosHomeWidgetsRow
import com.ios27.liquidglass.launcher.ui.components.IosTopStatusBarWithIsland
import com.ios27.liquidglass.launcher.ui.overlays.AppLockOverlay
import com.ios27.liquidglass.launcher.ui.overlays.AppLockPinSetupOverlay
import com.ios27.liquidglass.launcher.ui.overlays.CalculatorOverlay
import com.ios27.liquidglass.launcher.ui.overlays.ControlCenterOverlay
import com.ios27.liquidglass.launcher.ui.overlays.IosAppLibraryPage
import com.ios27.liquidglass.launcher.ui.overlays.LauncherSettingsOverlay
import com.ios27.liquidglass.launcher.ui.overlays.LockScreenOverlay
import com.ios27.liquidglass.launcher.ui.overlays.NotesOverlay
import com.ios27.liquidglass.launcher.ui.overlays.NotificationCenterOverlay
import com.ios27.liquidglass.launcher.ui.overlays.SiriEdgeGlowOverlay
import com.ios27.liquidglass.launcher.ui.overlays.SpotlightOverlay
import com.ios27.liquidglass.launcher.ui.overlays.TimerOverlay
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassSurface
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
        setContent { LauncherRoot(activity = this, prefs = prefs) }
    }

    fun setFloatingIslandEnabled(enable: Boolean): Boolean {
        val serviceIntent = Intent(this, FloatingIslandService::class.java)
        if (!enable) { stopService(serviceIntent); return false }
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            Toast.makeText(this, "فعّل صلاحية الظهور فوق التطبيقات ثم أعد التفعيل", Toast.LENGTH_LONG).show()
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent) else startService(serviceIntent)
        return true
    }

    fun toggleFlashlight(): Boolean {
        return try {
            val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull() ?: return false
            isFlashlightOn = !isFlashlightOn
            cm.setTorchMode(id, isFlashlightOn)
            isFlashlightOn
        } catch (_: Exception) { false }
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
        packageManager.getLaunchIntentForPackage(pkg)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(it)
        }
    }

    fun openSafeIntent(action: String) {
        runCatching { startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) } }
    }

    fun showBiometricPrompt(onSuccess: () -> Unit) {
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { onSuccess() }
        })
        val info = BiometricPrompt.PromptInfo.Builder().setTitle("فتح التطبيق").setNegativeButtonText("الرمز").build()
        runCatching { prompt.authenticate(info) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherRoot(activity: MainActivity, prefs: LauncherPrefs) {
    var settings by remember { mutableStateOf(prefs.loadSettings()) }
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var weather by remember { mutableStateOf(WeatherInfo()) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var lockedTargetApp by remember { mutableStateOf<InstalledApp?>(null) }
    var contextMenuApp by remember { mutableStateOf<InstalledApp?>(null) }
    var showPinSetup by remember { mutableStateOf(false) }
    var changingPin by remember { mutableStateOf(false) }
    var pinSetupTargetApp by remember { mutableStateOf<InstalledApp?>(null) }
    var isJiggleMode by remember { mutableStateOf(false) }

    var batteryPercent by remember { mutableIntStateOf(92) }
    var isCharging by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    var vibrateOn by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.8f) }
    var volume by remember { mutableFloatStateOf(activity.getMusicVolumeFraction()) }
    var isPlayingMedia by remember { mutableStateOf(false) }
    var timerSecondsLeft by remember { mutableIntStateOf(0) }

    val notifications by NotificationStore.notifications.collectAsState()
    val hazeState = remember { HazeState() }
    val haptic = LocalHapticFeedback.current

    val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by jiggleTransition.animateFloat(-2.2f, 2.2f, infiniteRepeatable(tween(130, easing = LinearEasing), RepeatMode.Reverse), label = "deg")

    LaunchedEffect(Unit) {
        apps = AppRepository.loadInstalledApps(activity)
        weather = AppRepository.fetchLiveWeather()
    }

    LaunchedEffect(timerSecondsLeft) {
        if (timerSecondsLeft > 0) { delay(1000L); timerSecondsLeft -= 1 }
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

    fun updateSettings(s: LauncherSettings) { settings = s; prefs.saveSettings(s) }

    fun requestLaunch(app: InstalledApp) {
        if (isJiggleMode) { contextMenuApp = app; return }
        if (settings.lockedPackages.contains(app.packageName)) lockedTargetApp = app
        else activity.launchPackage(app.packageName)
    }

    BackHandler(enabled = activeOverlay != ActiveOverlay.NONE || lockedTargetApp != null || showPinSetup || isJiggleMode) {
        if (showPinSetup) {
            showPinSetup = false
            changingPin = false
            pinSetupTargetApp = null
        }
        isJiggleMode = false
        lockedTargetApp = null
        activeOverlay = ActiveOverlay.NONE
    }

    val visibleApps = remember(apps, settings.hiddenPackages) {
        apps.filterNot { settings.hiddenPackages.contains(it.packageName) }
    }
    val dockApps = remember(visibleApps, settings.dockPackages) {
        if (settings.dockPackages.isNotEmpty()) settings.dockPackages.mapNotNull { pkg -> visibleApps.find { it.packageName == pkg } }.take(4)
        else visibleApps.take(4)
    }

    // Authentic iPhone horizontal pages: Page 0 = 2x2 Widgets + 12 apps (3 rows x 4), Next pages = 20 apps (5 rows x 4), Last page = App Library
    val homePages = remember(visibleApps) {
        val pages = mutableListOf<List<InstalledApp>>()
        pages.add(visibleApps.take(12))
        val remaining = visibleApps.drop(12)
        if (remaining.isNotEmpty()) {
            pages.addAll(remaining.chunked(20))
        }
        pages
    }
    val totalPages = homePages.size + 1 // +1 for App Library page
    val pagerState = rememberPagerState(pageCount = { totalPages })

    val iconColorFilter = remember(settings.iconStyle) {
        when (settings.iconStyle) {
            IconStyle.ORIGINAL -> null
            IconStyle.LIQUID_CLEAR -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
            IconStyle.DARK_MODE -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
                0.76f, 0f, 0f, 0f, -14f,
                0f, 0.76f, 0f, 0f, -14f,
                0f, 0f, 0.84f, 0f, -8f,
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
                        onDragStart = { offset -> dragSum = 0f; startX = offset.x; startY = offset.y },
                        onVerticalDrag = { _, dy -> dragSum += dy },
                        onDragEnd = {
                            if (activeOverlay == ActiveOverlay.NONE) {
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val topZone = startY < 260f
                                if (dragSum > 95f) {
                                    activeOverlay = when {
                                        topZone && startX > w * 0.62f -> ActiveOverlay.CONTROL_CENTER
                                        topZone && startX < w * 0.38f -> ActiveOverlay.NOTIFICATIONS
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
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                // 1. Authentic iPhone Status Bar + Pitch-Black Dynamic Island
                Box(modifier = Modifier.fillMaxWidth()) {
                    IosTopStatusBarWithIsland(
                        isArabic = settings.isArabic,
                        batteryPercent = batteryPercent,
                        isCharging = isCharging,
                        weather = weather,
                        focusMode = settings.focusMode,
                        timerSecondsLeft = timerSecondsLeft,
                        notificationCount = notifications.size,
                        isPlayingMedia = isPlayingMedia,
                        onMediaPrev = { activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                        onMediaPlayPause = { isPlayingMedia = !isPlayingMedia; activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                        onMediaNext = { activity.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                        onOpenNotifications = { activeOverlay = ActiveOverlay.NOTIFICATIONS },
                        onOpenSiri = { activeOverlay = ActiveOverlay.SIRI_GLOW },
                        onOpenLockScreen = { activeOverlay = ActiveOverlay.LOCK_SCREEN },
                        onOpenControlCenter = { activeOverlay = ActiveOverlay.CONTROL_CENTER }
                    )
                    if (isJiggleMode) {
                        LiquidGlassPillButton(if (settings.isArabic) "تم" else "Done", Icons.Rounded.Check, true, hazeState, settings, Color(0xFF007AFF), Modifier.align(Alignment.CenterEnd)) {
                            isJiggleMode = false
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 2. Authentic iPhone Horizontal Paged Home Screen + App Library as Final Page
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { pageIndex ->
                    if (pageIndex == totalPages - 1) {
                        IosAppLibraryPage(
                            apps = visibleApps,
                            hazeState = hazeState,
                            settings = settings,
                            onLaunchApp = { requestLaunch(it) },
                            onOpenSpotlight = { activeOverlay = ActiveOverlay.SPOTLIGHT }
                        )
                    } else {
                        val pageApps = homePages[pageIndex]
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            if (pageIndex == 0) {
                                IosHomeWidgetsRow(
                                    hazeState = hazeState,
                                    settings = settings,
                                    weather = weather,
                                    onOpenControlCenter = { activeOverlay = ActiveOverlay.CONTROL_CENTER }
                                )
                            }

                            val rows = pageApps.chunked(4)
                            rows.forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    rowApps.forEach { app ->
                                        IosAppIconTile(
                                            app = app,
                                            isLocked = settings.lockedPackages.contains(app.packageName),
                                            isJiggleMode = isJiggleMode,
                                            jiggleAngle = jiggleAngle,
                                            settings = settings,
                                            colorFilter = iconColorFilter,
                                            modifier = Modifier.weight(1f),
                                            onClick = { requestLaunch(app) },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                isJiggleMode = true
                                                contextMenuApp = app
                                            }
                                        )
                                    }
                                    repeat(4 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Authentic iPhone Floating Search Pill / Page Dots right above Dock
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassSurface(
                        hazeState = hazeState,
                        settings = settings,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.clickable { activeOverlay = ActiveOverlay.SPOTLIGHT }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(13.dp))
                            Text(if (settings.isArabic) "بحث" else "Search", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // 4. Authentic iPhone Floating Liquid Glass Dock
                LiquidGlassSurface(
                    hazeState = hazeState,
                    settings = settings,
                    shape = RoundedCornerShape(32.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            val dockShape = RoundedCornerShape(24)
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(dockShape)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.38f), dockShape)
                                    .combinedClickable(onClick = { requestLaunch(app) }, onLongClick = { contextMenuApp = app })
                            ) {
                                if (app.icon != null) {
                                    Image(bitmap = app.icon, contentDescription = app.label, colorFilter = iconColorFilter, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }

                // 5. Authentic iPhone Home Indicator Bar (tap to open Settings / Control Center)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(134.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.80f))
                        .clickable { activeOverlay = ActiveOverlay.CONTROL_CENTER }
                )
            }

            // Overlays
            AnimatedVisibility(visible = activeOverlay == ActiveOverlay.LOCK_SCREEN, enter = fadeIn(), exit = slideOutVertically { -it } + fadeOut()) {
                LockScreenOverlay(
                    hazeState, settings, weather, batteryPercent, notifications, torchOn,
                    onToggleFlashlight = { torchOn = activity.toggleFlashlight() },
                    onOpenCamera = { activeOverlay = ActiveOverlay.NONE; activity.openSafeIntent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) },
                    onUnlock = { activeOverlay = ActiveOverlay.NONE }
                )
            }

            AnimatedVisibility(visible = activeOverlay == ActiveOverlay.CONTROL_CENTER, enter = slideInVertically { -it / 2 } + fadeIn(), exit = slideOutVertically { -it / 2 } + fadeOut()) {
                ControlCenterOverlay(
                    hazeState, settings, torchOn, vibrateOn, brightness, volume, isPlayingMedia,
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
                    onOpenSiri = { activeOverlay = ActiveOverlay.SIRI_GLOW },
                    onOpenLockScreen = { activeOverlay = ActiveOverlay.LOCK_SCREEN },
                    onOpenSettings = { activeOverlay = ActiveOverlay.SETTINGS },
                    onUpdateSettings = { updateSettings(it) }
                )
            }

            if (activeOverlay == ActiveOverlay.SPOTLIGHT) {
                SpotlightOverlay(visibleApps, hazeState, settings, { requestLaunch(it) }, { q ->
                    activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(q)}")))
                }) { activeOverlay = ActiveOverlay.NONE }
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
                    hazeState, settings, { updateSettings(it) },
                    onToggleFloatingIsland = { want -> updateSettings(settings.copy(floatingIslandEverywhere = activity.setFloatingIslandEnabled(want))) },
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
                    hazeState = hazeState,
                    settings = settings,
                    initialLockoutRemainingMs = prefs.getPinLockoutRemainingMs(),
                    onVerifyPin = { prefs.verifyAppLockPin(it.toCharArray()) },
                    onBiometricPrompt = { activity.showBiometricPrompt { prefs.resetPinAttemptState(); val p = targetLock.packageName; lockedTargetApp = null; activity.launchPackage(p) } },
                    onUnlocked = { val p = targetLock.packageName; lockedTargetApp = null; activity.launchPackage(p) },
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
                                val updated = if (isPinned) settings.dockPackages - menuApp.packageName else (settings.dockPackages + menuApp.packageName).takeLast(4)
                                updateSettings(settings.copy(dockPackages = updated)); contextMenuApp = null
                            }) { Text(if (isPinned) "إزالة من الشريط السفلي (Dock)" else "تثبيت في الشريط السفلي (Dock)") }
                            TextButton(onClick = {
                                if (isLocked) {
                                    updateSettings(settings.copy(lockedPackages = settings.lockedPackages - menuApp.packageName))
                                } else if (settings.hasAppLockPin) {
                                    updateSettings(settings.copy(lockedPackages = settings.lockedPackages + menuApp.packageName))
                                } else {
                                    pinSetupTargetApp = menuApp
                                    changingPin = false
                                    showPinSetup = true
                                }
                                contextMenuApp = null
                            }) {
                                Text(
                                    when {
                                        isLocked -> "إلغاء قفل التطبيق"
                                        settings.hasAppLockPin -> "قفل التطبيق بالرمز الشخصي"
                                        else -> "إعداد رمز شخصي ثم قفل التطبيق"
                                    }
                                )
                            }
                            if (settings.hasAppLockPin) {
                                TextButton(onClick = {
                                    pinSetupTargetApp = null
                                    changingPin = true
                                    showPinSetup = true
                                    contextMenuApp = null
                                }) { Text("تغيير رمز القفل") }
                            }
                            TextButton(onClick = {
                                activity.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", menuApp.packageName, null)))
                                contextMenuApp = null
                            }) { Text("معلومات التطبيق") }
                        }
                    },
                    confirmButton = { TextButton(onClick = { contextMenuApp = null }) { Text(if (settings.isArabic) "إغلاق" else "Close") } }
                )
            }

            if (showPinSetup) {
                AppLockPinSetupOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    requireCurrentPin = changingPin && settings.hasAppLockPin,
                    onVerifyCurrentPin = { prefs.verifyAppLockPin(it.toCharArray()) },
                    onSavePin = { newPin ->
                        prefs.setAppLockPin(newPin.toCharArray())
                        settings = prefs.loadSettings()
                        pinSetupTargetApp?.let { target ->
                            updateSettings(settings.copy(lockedPackages = settings.lockedPackages + target.packageName))
                        }
                        showPinSetup = false
                        changingPin = false
                        pinSetupTargetApp = null
                    },
                    onCancel = {
                        showPinSetup = false
                        changingPin = false
                        pinSetupTargetApp = null
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IosAppIconTile(
    app: InstalledApp,
    isLocked: Boolean,
    isJiggleMode: Boolean,
    jiggleAngle: Float,
    settings: LauncherSettings,
    colorFilter: ColorFilter?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val iconShape = RoundedCornerShape(24)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .rotate(if (isJiggleMode) jiggleAngle else 0f)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(iconShape)
                .background(
                    when (settings.iconStyle) {
                        IconStyle.LIQUID_CLEAR -> Color.White.copy(alpha = 0.24f)
                        IconStyle.DARK_MODE -> Color(0xFF1C1C1E)
                        IconStyle.ORIGINAL -> Color.Transparent
                    }
                )
                .border(
                    width = if (settings.iconStyle == IconStyle.LIQUID_CLEAR) 1.2.dp else 0.6.dp,
                    color = Color.White.copy(alpha = if (settings.iconStyle == IconStyle.LIQUID_CLEAR) 0.65f else 0.25f),
                    shape = iconShape
                )
        ) {
            if (app.icon != null) {
                Image(bitmap = app.icon, contentDescription = app.label, colorFilter = colorFilter, modifier = Modifier.fillMaxSize().clip(iconShape))
            }
            if (isLocked) {
                Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).size(16.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.72f)).padding(2.dp))
            }
        }
        if (settings.showAppLabels) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
