package com.ios27.liquidglass.launcher.ui.overlays

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.AppCategory
import com.ios27.liquidglass.launcher.data.InstalledApp
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.data.NotificationItem
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPanel
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import dev.chrisbanes.haze.HazeState

@Composable
fun SpotlightOverlay(
    apps: List<InstalledApp>,
    hazeState: HazeState,
    settings: LauncherSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onWebSearch: (String) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps.take(12)
        else apps.filter { it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true) }
    }
    val mathResult = remember(query) { evaluateSimpleMath(query) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(if (settings.isArabic) "ابحث في التطبيقات أو احسب (مثل 25*4)..." else "Search apps or calculate...", color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color.White) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White.copy(alpha = 0.7f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                        focusedContainerColor = Color.White.copy(alpha = 0.14f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.10f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
            }

            if (mathResult != null) {
                Spacer(Modifier.height(10.dp))
                LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Text("= $mathResult", color = Color(0xFF7DD3FC), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (query.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                LiquidGlassPillButton(if (settings.isArabic) "البحث في الويب عن "$query"" else "Search web for "$query"", Icons.Rounded.Search, true, hazeState, settings, Color(0xFF0EA5E9), Modifier.fillMaxWidth()) {
                    onWebSearch(query); onClose()
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { onLaunchApp(app); onClose() }.padding(4.dp)
                    ) {
                        if (app.icon != null) {
                            Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(app.label, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

private fun evaluateSimpleMath(input: String): String? {
    val clean = input.replace(" ", "")
    val regex = Regex("^(-?\d+(?:\.\d+)?)([+\-*/])(-?\d+(?:\.\d+)?)$")
    val match = regex.matchEntire(clean) ?: return null
    val a = match.groupValues[1].toDoubleOrNull() ?: return null
    val op = match.groupValues[2]
    val b = match.groupValues[3].toDoubleOrNull() ?: return null
    val res = when (op) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b != 0.0) a / b else return null
        else -> return null
    }
    return if (res % 1.0 == 0.0) res.toLong().toString() else String.format("%.2f", res)
}

@Composable
fun AppLibraryOverlay(
    apps: List<InstalledApp>,
    hazeState: HazeState,
    settings: LauncherSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onClose: () -> Unit
) {
    val grouped = remember(apps) {
        AppCategory.entries.mapNotNull { cat ->
            val list = apps.filter { it.category == cat }
            if (list.isEmpty()) null else cat to list
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings.isArabic) "مكتبة التطبيقات" else "App Library", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(grouped, key = { it.first.name }) { (category, catApps) ->
                    LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (settings.isArabic) "${category.labelAr} (${catApps.size})" else "${category.labelEn} (${catApps.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            catApps.chunked(4).forEach { rowApps ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowApps.forEach { app ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onLaunchApp(app); onClose() }.padding(4.dp)
                                        ) {
                                            if (app.icon != null) {
                                                Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)))
                                            }
                                            Spacer(Modifier.height(3.dp))
                                            Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    repeat(4 - rowApps.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCenterOverlay(
    notifications: List<NotificationItem>,
    hazeState: HazeState,
    settings: LauncherSettings,
    onDismiss: (String) -> Unit,
    onClearAll: () -> Unit,
    onGrantAccess: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.52f)).statusBarsPadding().padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings.isArabic) "مركز الإشعارات" else "Notification Center", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row {
                    if (notifications.isNotEmpty()) {
                        IconButton(onClick = onClearAll) { Icon(Icons.Rounded.DeleteSweep, null, tint = Color.White) }
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (notifications.isEmpty()) {
                LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)) {
                        Icon(Icons.Rounded.NotificationsOff, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(if (settings.isArabic) "لا توجد إشعارات حالياً" else "No active notifications", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        LiquidGlassPillButton(if (settings.isArabic) "تفعيل صلاحية قراءة الإشعارات" else "Enable Notification Access", null, true, hazeState, settings, Color(0xFF0EA5E9), onClick = onGrantAccess)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    items(notifications, key = { it.key }) { item ->
                        LiquidGlassPanel(hazeState = hazeState, settings = settings, contentPadding = PaddingValues(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.appName, color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(item.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (item.text.isNotBlank()) {
                                        Text(item.text, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                IconButton(onClick = { onDismiss(item.key) }) { Icon(Icons.Rounded.Close, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SiriEdgeGlowOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    onRunCommand: (String) -> Unit,
    onClose: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "siriGlow")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "glowShift"
    )

    val glowBrush = Brush.sweepGradient(
        listOf(
            Color(0xFF38BDF8).copy(alpha = 0.85f),
            Color(0xFF818CF8).copy(alpha = 0.9f),
            Color(0xFFEC4899).copy(alpha = 0.9f),
            Color(0xFFF59E0B).copy(alpha = 0.8f * shift + 0.2f),
            Color(0xFF38BDF8).copy(alpha = 0.85f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .border(width = 7.dp, brush = glowBrush, shape = RoundedCornerShape(36.dp))
            .clickable { onClose() }
            .padding(22.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassPanel(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth().clickable(enabled = false) {}) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFF93C5FD), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (settings.isArabic) "مساعد iOS 27 الذكي" else "iOS 27 Smart Assistant", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                val commands = if (settings.isArabic) {
                    listOf("تشغيل الكشاف" to "torch", "فتح الحاسبة" to "calc", "فتح الكاميرا" to "camera", "شاشة القفل" to "lock", "الملاحظات" to "notes", "الإعدادات" to "settings")
                } else {
                    listOf("Toggle Torch" to "torch", "Calculator" to "calc", "Camera" to "camera", "Lock Screen" to "lock", "Notes" to "notes", "Settings" to "settings")
                }

                commands.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { (label, cmd) ->
                            LiquidGlassPillButton(label, null, false, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f)) {
                                onClose(); onRunCommand(cmd)
                            }
                        }
                    }
                }
            }
        }
    }
}
