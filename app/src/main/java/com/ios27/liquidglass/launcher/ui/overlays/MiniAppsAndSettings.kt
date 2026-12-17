package com.ios27.liquidglass.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.GlassStyle
import com.ios27.liquidglass.launcher.data.IconStyle
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassSurface
import com.ios27.liquidglass.launcher.ui.theme.LiquidWallpapers
import dev.chrisbanes.haze.HazeState
import com.ios27.liquidglass.launcher.data.PinVerificationResult
import kotlinx.coroutines.delay

@Composable
fun CalculatorOverlay(hazeState: HazeState, settings: LauncherSettings, onClose: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun pressDigit(d: String) {
        if (resetNext || display == "0") { display = d; resetNext = false }
        else if (display.length < 12) display += d
    }
    fun pressOp(op: String) { firstOperand = display.toDoubleOrNull(); pendingOp = op; resetNext = true }
    fun evaluate() {
        val a = firstOperand ?: return
        val b = display.toDoubleOrNull() ?: return
        val res = when (pendingOp) { "+" -> a + b; "-" -> a - b; "×" -> a * b; "÷" -> if (b != 0.0) a / b else Double.NaN; else -> b }
        display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else String.format("%.4f", res).trimEnd('0').trimEnd('.')
        firstOperand = null; pendingOp = null; resetNext = true
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.60f)).statusBarsPadding().padding(20.dp), contentAlignment = Alignment.Center) {
        LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isArabic) "الحاسبة" else "Calculator", color = Color.White, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
                Text(display, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.End, maxLines = 1, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
                val rows = listOf(listOf("C", "±", "%", "÷"), listOf("7", "8", "9", "×"), listOf("4", "5", "6", "-"), listOf("1", "2", "3", "+"), listOf("0", ".", "⌫", "="))
                rows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { key ->
                            val isOp = key in listOf("÷", "×", "-", "+", "=")
                            Box(
                                modifier = Modifier.weight(1f).height(58.dp).clip(CircleShape)
                                    .background(if (isOp) Color(0xFFFF9F0A) else Color.White.copy(alpha = 0.18f))
                                    .clickable {
                                        when (key) {
                                            "C" -> { display = "0"; firstOperand = null; pendingOp = null }
                                            "⌫" -> display = if (display.length > 1) display.dropLast(1) else "0"
                                            "±" -> display = if (display.startsWith("-")) display.drop(1) else if (display != "0") "-$display" else "0"
                                            "%" -> display = ((display.toDoubleOrNull() ?: 0.0) / 100.0).toString()
                                            "." -> if (!display.contains(".")) display += "."
                                            "=" -> evaluate()
                                            "÷", "×", "-", "+" -> pressOp(key)
                                            else -> pressDigit(key)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) { Text(key, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotesOverlay(initialNotes: String, hazeState: HazeState, settings: LauncherSettings, onSaveNotes: (String) -> Unit, onClose: () -> Unit) {
    var text by remember { mutableStateOf(initialNotes) }
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)).statusBarsPadding().padding(20.dp), contentAlignment = Alignment.Center) {
        LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isArabic) "الملاحظات" else "Notes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    IconButton(onClick = { onSaveNotes(text); onClose() }) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
                OutlinedTextField(
                    value = text, onValueChange = { text = it; onSaveNotes(it) },
                    placeholder = { Text(if (settings.isArabic) "اكتب ملاحظة..." else "Write a note...", color = Color.White.copy(alpha = 0.5f)) },
                    minLines = 7, maxLines = 12,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color.White.copy(alpha = 0.5f), unfocusedBorderColor = Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun TimerOverlay(secondsLeft: Int, hazeState: HazeState, settings: LauncherSettings, onStartTimer: (Int) -> Unit, onStopTimer: () -> Unit, onClose: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)).statusBarsPadding().padding(20.dp), contentAlignment = Alignment.Center) {
        LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isArabic) "المؤقت" else "Timer", color = Color.White, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
                Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60), color = Color(0xFFFF9F0A), fontSize = 52.sp, fontWeight = FontWeight.Light)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "1m", 5 to "5m", 15 to "15m", 25 to "25m").forEach { (mins, lbl) ->
                        LiquidGlassPillButton(lbl, null, false, hazeState, settings) { onStartTimer(mins * 60) }
                    }
                }
                if (secondsLeft > 0) LiquidGlassPillButton(if (settings.isArabic) "إيقاف" else "Stop", null, true, hazeState, settings, Color(0xFFFF3B30), onClick = onStopTimer)
            }
        }
    }
}

@Composable
fun AppLockOverlay(
    appName: String,
    hazeState: HazeState,
    settings: LauncherSettings,
    initialLockoutRemainingMs: Long,
    onVerifyPin: (String) -> PinVerificationResult,
    onBiometricPrompt: () -> Unit,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var lockoutRemainingMs by remember { mutableStateOf(initialLockoutRemainingMs) }

    LaunchedEffect(lockoutRemainingMs) {
        if (lockoutRemainingMs > 0L) {
            delay(1_000L)
            lockoutRemainingMs = (lockoutRemainingMs - 1_000L).coerceAtLeast(0L)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)).padding(24.dp), contentAlignment = Alignment.Center) {
        LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(30.dp))
                Text(if (settings.isArabic) "فتح $appName" else "Unlock $appName", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(4) { i ->
                        Box(modifier = Modifier.size(13.dp).clip(CircleShape).background(when { wrong -> Color(0xFFFF3B30); i < entered.length -> Color.White; else -> Color.White.copy(alpha = 0.28f) }))
                    }
                }
                if (lockoutRemainingMs > 0L) {
                    Text(
                        if (settings.isArabic) "محاولات كثيرة. انتظر ${(lockoutRemainingMs + 999L) / 1_000L} ثانية" else "Too many attempts. Wait ${(lockoutRemainingMs + 999L) / 1_000L}s",
                        color = Color(0xFFFF9F0A), fontSize = 13.sp
                    )
                } else if (wrong) {
                    Text(if (settings.isArabic) "الرمز غير صحيح" else "Incorrect PIN", color = Color(0xFFFF6961), fontSize = 13.sp)
                }
                val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("BIO", "0", "DEL"))
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        row.forEach { k ->
                            Box(
                                modifier = Modifier.size(66.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                                    .clickable(enabled = k == "BIO" || lockoutRemainingMs <= 0L) {
                                        when (k) {
                                            "BIO" -> onBiometricPrompt()
                                            "DEL" -> { wrong = false; if (entered.isNotEmpty()) entered = entered.dropLast(1) }
                                            else -> {
                                                wrong = false
                                                if (entered.length < 4) {
                                                    entered += k
                                                    if (entered.length == 4) {
                                                        val result = onVerifyPin(entered)
                                                        entered = ""
                                                        if (result.success) onUnlocked()
                                                        else {
                                                            wrong = true
                                                            lockoutRemainingMs = result.lockoutRemainingMs
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                when (k) {
                                    "BIO" -> Icon(Icons.Rounded.Fingerprint, null, tint = Color(0xFF38BDF8))
                                    "DEL" -> Icon(Icons.Rounded.Backspace, null, tint = Color.White)
                                    else -> Text(k, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Light)
                                }
                            }
                        }
                    }
                }
                LiquidGlassPillButton(if (settings.isArabic) "إلغاء" else "Cancel", null, false, hazeState, settings, onClick = onCancel)
            }
        }
    }
}

@Composable
fun AppLockPinSetupOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    requireCurrentPin: Boolean,
    onVerifyCurrentPin: (String) -> PinVerificationResult,
    onSavePin: (String) -> Unit,
    onCancel: () -> Unit
) {
    var stage by remember { mutableStateOf(if (requireCurrentPin) 0 else 1) }
    var entered by remember { mutableStateOf("") }
    var firstPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var lockoutRemainingMs by remember { mutableStateOf(0L) }

    LaunchedEffect(lockoutRemainingMs) {
        if (lockoutRemainingMs > 0L) {
            delay(1_000L)
            lockoutRemainingMs = (lockoutRemainingMs - 1_000L).coerceAtLeast(0L)
        }
    }

    val title = when (stage) {
        0 -> if (settings.isArabic) "أدخل الرمز الحالي" else "Enter current PIN"
        1 -> if (settings.isArabic) "أنشئ رمزاً شخصياً من 4 أرقام" else "Create a 4-digit PIN"
        else -> if (settings.isArabic) "أكد الرمز الشخصي" else "Confirm your PIN"
    }

    fun submitPin(value: String) {
        when (stage) {
            0 -> {
                val result = onVerifyCurrentPin(value)
                if (result.success) { stage = 1; error = false }
                else { error = true; lockoutRemainingMs = result.lockoutRemainingMs }
            }
            1 -> { firstPin = value; stage = 2; error = false }
            else -> {
                if (value == firstPin) onSavePin(value)
                else { stage = 1; firstPin = ""; error = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(24.dp), contentAlignment = Alignment.Center) {
        LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(30.dp))
                Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(4) { i ->
                        Box(modifier = Modifier.size(13.dp).clip(CircleShape).background(when { error -> Color(0xFFFF3B30); i < entered.length -> Color.White; else -> Color.White.copy(alpha = 0.28f) }))
                    }
                }
                if (lockoutRemainingMs > 0L) {
                    Text(if (settings.isArabic) "انتظر ${(lockoutRemainingMs + 999L) / 1_000L} ثانية" else "Wait ${(lockoutRemainingMs + 999L) / 1_000L}s", color = Color(0xFFFF9F0A), fontSize = 13.sp)
                } else if (error) {
                    Text(if (stage == 2) (if (settings.isArabic) "الرمزان غير متطابقين" else "PINs do not match") else (if (settings.isArabic) "الرمز غير صحيح" else "Incorrect PIN"), color = Color(0xFFFF6961), fontSize = 13.sp)
                }
                val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("DEL", "0", "OK"))
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier.size(66.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                                    .clickable(enabled = lockoutRemainingMs <= 0L) {
                                        when (key) {
                                            "DEL" -> { entered = entered.dropLast(1); error = false }
                                            "OK" -> if (entered.length == 4) { val value = entered; entered = ""; submitPin(value) }
                                            else -> if (entered.length < 4) {
                                                entered += key
                                                if (entered.length == 4) { val value = entered; entered = ""; submitPin(value) }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    when (key) { "DEL" -> "⌫"; "OK" -> "✓"; else -> key },
                                    color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Light
                                )
                            }
                        }
                    }
                }
                LiquidGlassPillButton(if (settings.isArabic) "إلغاء" else "Cancel", null, false, hazeState, settings, onClick = onCancel)
            }
        }
    }
}

@Composable
fun LauncherSettingsOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onToggleFloatingIsland: (Boolean) -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)).statusBarsPadding().padding(16.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings.isArabic) "الإعدادات" else "Settings", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
            }
            Spacer(Modifier.height(8.dp))
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Wallpaper & Liquid Glass Studio
                LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (settings.isArabic) "خلفيات iOS 27" else "iOS 27 Wallpapers", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidWallpapers.palettes.forEachIndexed { idx, (_, colors) ->
                                Box(
                                    modifier = Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(colors)).clickable {
                                        onUpdateSettings(settings.copy(wallpaperIndex = idx))
                                    }
                                ) {
                                    if (settings.wallpaperIndex == idx) Box(modifier = Modifier.align(Alignment.Center).size(12.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                        }
                        Text(if (settings.isArabic) "نمط الأيقونات (Liquid Glass / داكن / أصلي)" else "Icon Appearance", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconStyle.entries.forEach { style ->
                                LiquidGlassPillButton(if (settings.isArabic) style.labelAr else style.labelEn, null, settings.iconStyle == style, hazeState, settings, Color(0xFF007AFF), Modifier.weight(1f)) {
                                    onUpdateSettings(settings.copy(iconStyle = style))
                                }
                            }
                        }
                        Text(if (settings.isArabic) "نمط الزجاج" else "Glass Mode", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassStyle.entries.forEach { style ->
                                LiquidGlassPillButton(if (settings.isArabic) style.labelAr else style.labelEn, null, settings.glassStyle == style, hazeState, settings, Color(0xFF5E5CE6), Modifier.weight(1f)) {
                                    onUpdateSettings(settings.copy(glassStyle = style))
                                }
                            }
                        }
                        Text(if (settings.isArabic) "قوة الضبابية: ${settings.blurRadiusDp.toInt()}dp" else "Blur: ${settings.blurRadiusDp.toInt()}dp", color = Color.White, fontSize = 12.sp)
                        Slider(value = settings.blurRadiusDp, onValueChange = { onUpdateSettings(settings.copy(blurRadiusDp = it)) }, valueRange = 8f..28f)
                    }
                }

                // Dynamic Island & Language
                LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (settings.isArabic) "الجزيرة التفاعلية فوق التطبيقات" else "Dynamic Island Everywhere", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (settings.isArabic) "تظهر حتى داخل واتساب ويوتيوب" else "Active over all apps", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                            }
                            Switch(checked = settings.floatingIslandEverywhere, onCheckedChange = onToggleFloatingIsland)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (settings.isArabic) "اللغة العربية (RTL)" else "Arabic (RTL)", color = Color.White, fontSize = 14.sp)
                            Switch(checked = settings.isArabic, onCheckedChange = { onUpdateSettings(settings.copy(isArabic = it)) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (settings.isArabic) "إظهار أسماء التطبيقات" else "Show App Labels", color = Color.White, fontSize = 14.sp)
                            Switch(checked = settings.showAppLabels, onCheckedChange = { onUpdateSettings(settings.copy(showAppLabels = it)) })
                        }
                    }
                }

                // System Shortcuts
                LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassPillButton(if (settings.isArabic) "تعيين كـ لانشر افتراضي للجهاز" else "Set as Default Launcher", Icons.Rounded.Home, true, hazeState, settings, Color(0xFF007AFF), Modifier.fillMaxWidth(), onSetDefaultHome)
                        LiquidGlassPillButton(if (settings.isArabic) "صلاحية قراءة الإشعارات" else "Notification Access", Icons.Rounded.Notifications, false, hazeState, settings, Color(0xFF007AFF), Modifier.fillMaxWidth(), onOpenNotificationAccess)
                        LiquidGlassPillButton(if (settings.isArabic) "إعدادات الجهاز الأصلية" else "System Settings", Icons.Rounded.Settings, false, hazeState, settings, Color(0xFF007AFF), Modifier.fillMaxWidth(), onOpenSystemSettings)
                    }
                }
            }
        }
    }
}
