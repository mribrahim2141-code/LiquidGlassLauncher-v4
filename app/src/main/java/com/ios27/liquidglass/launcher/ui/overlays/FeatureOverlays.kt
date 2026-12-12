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
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPillButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState

/**
 * Authentic iPhone App Library Page (swiped horizontally as the final Home page!)
 */
@Composable
fun IosAppLibraryPage(
    apps: List<InstalledApp>,
    hazeState: HazeState,
    settings: LauncherSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenSpotlight: () -> Unit
) {
    val grouped = remember(apps) {
        AppCategory.entries.mapNotNull { cat ->
            val list = apps.filter { it.category == cat }
            if (list.isEmpty()) null else cat to list
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Authentic iPhone App Library top search pill
        LiquidGlassSurface(
            hazeState = hazeState,
            settings = settings,
            shape = RoundedCornerShape(22.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier.fillMaxWidth().clickable { onOpenSpotlight() }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (settings.isArabic) "مكتبة التطبيقات" else "App Library", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Authentic 2-column iPhone Category Folder Pods
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(grouped, key = { it.first.name }) { (cat, catApps) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LiquidGlassSurface(
                        hazeState = hazeState,
                        settings = settings,
                        shape = RoundedCornerShape(28.dp),
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.fillMaxWidth().height(156.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                            catApps.take(4).chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    pair.forEach { app ->
                                        Box(
                                            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(24)).clickable { onLaunchApp(app) }
                                        ) {
                                            if (app.icon != null) {
                                                Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.fillMaxSize())
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.size(58.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (settings.isArabic) cat.labelAr else cat.labelEn,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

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
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.50f)).statusBarsPadding().padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(if (settings.isArabic) "بحث" else "Search", color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color.White) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White.copy(alpha = 0.65f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.30f),
                        focusedContainerColor = Color.White.copy(alpha = 0.16f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
            }

            if (mathResult != null) {
                Spacer(Modifier.height(10.dp))
                LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Text("= $mathResult", color = Color(0xFF7DD3FC), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (query.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                LiquidGlassPillButton(if (settings.isArabic) "البحث في الويب عن $query" else "Search web for $query", Icons.Rounded.Search, true, hazeState, settings, Color(0xFF007AFF), Modifier.fillMaxWidth()) {
                    onWebSearch(query); onClose()
                }
            }

            Spacer(Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onLaunchApp(app); onClose() }
                    ) {
                        if (app.icon != null) {
                            Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.size(58.dp).clip(RoundedCornerShape(24)))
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
    val regex = Regex("^(-?\\d+(?:\\.\\d+)?)([+\\-*/])(-?\\d+(?:\\.\\d+)?)$")
    val match = regex.matchEntire(clean) ?: return null
    val a = match.groupValues[1].toDoubleOrNull() ?: return null
    val op = match.groupValues[2]
    val b = match.groupValues[3].toDoubleOrNull() ?: return null
    val res = when (op) {
        "+" -> a + b; "-" -> a - b; "*" -> a * b; "/" -> if (b != 0.0) a / b else return null; else -> return null
    }
    return if (res % 1.0 == 0.0) res.toLong().toString() else String.format("%.2f", res)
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
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.50f)).statusBarsPadding().padding(18.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings.isArabic) "مركز الإشعارات" else "Notification Center", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row {
                    if (notifications.isNotEmpty()) IconButton(onClick = onClearAll) { Icon(Icons.Rounded.DeleteSweep, null, tint = Color.White) }
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (notifications.isEmpty()) {
                LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp)) {
                        Icon(Icons.Rounded.NotificationsOff, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(if (settings.isArabic) "لا توجد إشعارات" else "No Notifications", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        LiquidGlassPillButton(if (settings.isArabic) "تفعيل قراءة الإشعارات" else "Enable Notification Access", null, true, hazeState, settings, Color(0xFF007AFF), onClick = onGrantAccess)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    items(notifications, key = { it.key }) { item ->
                        LiquidGlassSurface(hazeState = hazeState, settings = settings, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.appName, color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(item.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (item.text.isNotBlank()) Text(item.text, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
    val shift by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse), label = "shift")
    val glowBrush = Brush.sweepGradient(
        listOf(
            Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFEC4899),
            Color(0xFFFF9F0A).copy(alpha = 0.6f + 0.4f * shift), Color(0xFF38BDF8)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.38f))
            .border(width = 8.dp, brush = glowBrush, shape = RoundedCornerShape(42.dp))
            .clickable { onClose() }
            .padding(22.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassSurface(hazeState = hazeState, settings = settings, modifier = Modifier.fillMaxWidth().clickable(enabled = false) {}) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFF93C5FD), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Apple Intelligence • Siri", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                val commands = if (settings.isArabic) {
                    listOf("تشغيل الكشاف" to "torch", "فتح الحاسبة" to "calc", "فتح الكاميرا" to "camera", "شاشة القفل" to "lock", "الملاحظات" to "notes", "الإعدادات" to "settings")
                } else {
                    listOf("Flashlight" to "torch", "Calculator" to "calc", "Camera" to "camera", "Lock Screen" to "lock", "Notes" to "notes", "Settings" to "settings")
                }
                commands.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { (label, cmd) ->
                            LiquidGlassPillButton(label, null, false, hazeState, settings, Color(0xFF007AFF), Modifier.weight(1f)) {
                                onClose(); onRunCommand(cmd)
                            }
                        }
                    }
                }
            }
        }
    }
}
