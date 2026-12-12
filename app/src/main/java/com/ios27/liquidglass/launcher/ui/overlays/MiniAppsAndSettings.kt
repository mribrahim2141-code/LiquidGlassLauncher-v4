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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.GlassStyle
import com.ios27.liquidglass.launcher.data.IconStyle
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPanel
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import dev.chrisbanes.haze.HazeState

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

    fun pressOp(op: String) {
        firstOperand = display.toDoubleOrNull(); pendingOp = op; resetNext = true
    }

    fun evaluate() {
        val a = firstOperand ?: return
        val b = display.toDoubleOrNull() ?: return
        val res = when (pendingOp) {
            "+" -> a + b; "-" -> a - b; "×" -> a * b; "÷" -> if (b != 0.0) a / b else Double.NaN; else -> b
        }
        display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else String.format("%.4f", res).trimEnd('0').trimEnd('.')
        firstOperand = null; pendingOp = null; resetNext = true
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).statusBarsPadding().padding(20.dp), contentAlignment = Alignment.Center) {
        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isArabic) "الحاسبة الزجاجية" else "Liquid Calculator", color = Color.White, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
                Text(display, color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.End, maxLines = 1, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
                val rows = listOf(listOf("C", "±", "%", "÷"), listOf("7", "8", "9", "×"), listOf("4", "5", "6", "-"), listOf("1", "2", "3", "+"), listOf("0", ".", "⌫", "="))
                rows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { key ->
                            val isOp = key in listOf("÷", "×", "-", "+", "=")
                            Box(
                                modifier = Modifier.weight(1f).height(56.dp).clip(CircleShape)
                                    .background(if (isOp) Color(0xFFF59E0B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f))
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
                            ) { Text(key, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold) }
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
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).statusBarsPadding().padding(20.dp), contentAlignment = Alignment.Center) {
        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isArabic) "ملاحظات سريعة" else "Quick Notes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = { onSaveNotes(text); onClose() }) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; onSaveNotes(it) },
                    placeholder = { Text(if (settings.isArabic) "اكتب ملاحظاتك هنا..." else "Write your note here...", color = Color.White.copy(alpha = 0.5f)) },
                    minLines = 7, maxLines = 12,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color.White.copy(alpha = 0.6f), unfocusedBorderColor = Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun TimerOverlay(secondsLeft: Int, hazeState: HazeState, settings: LauncherSettings, onStartTimer: (Int) -> Unit, onStopTimer: () -> Unit, onClose: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).statusBarsPadding().padding(20.dp), contentAlignment = Alignment.Center) {
        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isArabic) "مؤقت التركيز (متصل بالجزيرة)" else "Focus Timer (Dynamic Island)", color = Color.White, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
                Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60), color = Color(0xFFF59E0B), fontSize = 48.sp, fontWeight = FontWeight.Light)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "1m", 5 to "5m", 15 to "15m", 25 to "25m").forEach { (mins, lbl) ->
                        LiquidGlassPillButton(lbl, null, false, hazeState, settings) { onStartTimer(mins * 60) }
                    }
                }
                if (secondsLeft > 0) {
                    LiquidGlassPillButton(if (settings.isArabic) "إيقاف المؤقت" else "Stop Timer", null, true, hazeState, settings, Color(0xFFEF4444), onClick = onStopTimer)
                }
            }
        }
    }
}

@Composable
fun AppLockOverlay(appName: String, expectedPin: String, hazeState: HazeState, settings: LauncherSettings, onBiometricPrompt: () -> Unit, onUnlocked: () -> Unit, onCancel: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)).padding(24.dp), contentAlignment = Alignment.Center) {
        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Lock, null, tint = Color(0xFF38BDF8), modifier = Modifier.size(32.dp))
                Text(if (settings.isArabic) "قفل التطبيق: $appName" else "App Locked: $appName", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(4) { i ->
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(when { wrong -> Color(0xFFEF4444); i < entered.length -> Color.White; else -> Color.White.copy(alpha = 0.25f) }))
                    }
                }
                val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("BIO", "0", "DEL"))
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { k ->
                            Box(
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)).clickable {
                                    wrong = false
                                    when (k) {
                                        "BIO" -> onBiometricPrompt()
                                        "DEL" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                        else -> {
                                            if (entered.length < 4) {
                                                entered += k
                                                if (entered.length == 4) {
                                                    if (entered == expectedPin) onUnlocked() else { wrong = true; entered = "" }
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
                                    else -> Text(k, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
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
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)).statusBarsPadding().padding(16.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings.isArabic) "إعدادات iOS 27" else "iOS 27 Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
            }

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Dynamic Island Everywhere (System-Wide Overlay!)
                LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (settings.isArabic) "الجزيرة التفاعلية فوق جميع التطبيقات" else "Dynamic Island Over All Apps", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(if (settings.isArabic) "تبقى الجزيرة ظاهرة وتفاعلية داخل واتساب ويوتيوب وغيرها" else "Keep Dynamic Island active inside every app", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                        }
                        Switch(checked = settings.floatingIslandEverywhere, onCheckedChange = onToggleFloatingIsland)
                    }
                }

                // Language & Layout
                LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (settings.isArabic) "اللغة العربية (RTL)" else "Arabic Language (RTL)", color = Color.White, fontSize = 14.sp)
                            Switch(checked = settings.isArabic, onCheckedChange = { onUpdateSettings(settings.copy(isArabic = it)) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (settings.isArabic) "إظهار أسماء التطبيقات" else "Show App Labels", color = Color.White, fontSize = 14.sp)
                            Switch(checked = settings.showAppLabels, onCheckedChange = { onUpdateSettings(settings.copy(showAppLabels = it)) })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidGlassPillButton(if (settings.isArabic) "4 أعمدة" else "4 Columns", null, settings.gridColumns == 4, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f)) { onUpdateSettings(settings.copy(gridColumns = 4)) }
                            LiquidGlassPillButton(if (settings.isArabic) "5 أعمدة" else "5 Columns", null, settings.gridColumns == 5, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f)) { onUpdateSettings(settings.copy(gridColumns = 5)) }
                        }
                    }
                }

                // Liquid Glass & Icon Engine
                LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (settings.isArabic) "قوة الضبابية (Blur): ${settings.blurRadiusDp.toInt()}dp" else "Blur Radius: ${settings.blurRadiusDp.toInt()}dp", color = Color.White, fontSize = 13.sp)
                        Slider(value = settings.blurRadiusDp, onValueChange = { onUpdateSettings(settings.copy(blurRadiusDp = it)) }, valueRange = 6f..28f)
                        Text(if (settings.isArabic) "شفافية الزجاج: ${(settings.glassOpacity * 100).toInt()}%" else "Glass Opacity: ${(settings.glassOpacity * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
                        Slider(value = settings.glassOpacity, onValueChange = { onUpdateSettings(settings.copy(glassOpacity = it)) }, valueRange = 0.10f..0.50f)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassStyle.entries.forEach { style ->
                                LiquidGlassPillButton(if (settings.isArabic) style.labelAr else style.labelEn, null, settings.glassStyle == style, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f)) {
                                    onUpdateSettings(settings.copy(glassStyle = style))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconStyle.entries.forEach { style ->
                                LiquidGlassPillButton(if (settings.isArabic) style.labelAr else style.labelEn, null, settings.iconStyle == style, hazeState, settings, Color(0xFF6366F1), Modifier.weight(1f)) {
                                    onUpdateSettings(settings.copy(iconStyle = style))
                                }
                            }
                        }
                    }
                }

                // System Integrations
                LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassPillButton(if (settings.isArabic) "تعيين كـ لانشر افتراضي للجهاز" else "Set as Default Home Launcher", Icons.Rounded.Home, true, hazeState, settings, Color(0xFF0EA5E9), Modifier.fillMaxWidth(), onSetDefaultHome)
                        LiquidGlassPillButton(if (settings.isArabic) "صلاحية مركز الإشعارات" else "Notification Listener Access", Icons.Rounded.Notifications, false, hazeState, settings, Color(0xFF0EA5E9), Modifier.fillMaxWidth(), onOpenNotificationAccess)
                        LiquidGlassPillButton(if (settings.isArabic) "إعدادات النظام (HONOR / Android)" else "Device System Settings", Icons.Rounded.Settings, false, hazeState, settings, Color(0xFF0EA5E9), Modifier.fillMaxWidth(), onOpenSystemSettings)
                    }
                }
            }
        }
    }
}
