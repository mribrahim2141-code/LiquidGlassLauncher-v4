package com.ios27.liquidglass.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.DailyTaskItem
import com.ios27.liquidglass.launcher.data.LauncherSettings
import com.ios27.liquidglass.launcher.data.WeatherInfo
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassActionButton
import com.ios27.liquidglass.launcher.ui.theme.LiquidGlassPanel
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
fun ClockAndWeatherWidgetRow(
    hazeState: HazeState,
    settings: LauncherSettings,
    weather: WeatherInfo,
    batteryPercent: Int,
    onOpenControlCenter: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiquidGlassPanel(
            hazeState = hazeState,
            settings = settings,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier.weight(1f).height(142.dp)
        ) {
            IsolatedClockContent(isArabic = settings.isArabic)
        }

        LiquidGlassPanel(
            hazeState = hazeState,
            settings = settings,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(142.dp)
                .clickable { onOpenControlCenter() }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (settings.isArabic) weather.cityAr else weather.cityEn,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFACC15), modifier = Modifier.size(20.dp))
                }

                Text("${weather.tempC}°", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light)

                Column {
                    Text(
                        text = if (settings.isArabic) weather.conditionAr else weather.conditionEn,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (batteryPercent / 100f).coerceIn(0.05f, 1f))
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(if (batteryPercent > 20) Color(0xFF4ADE80) else Color(0xFFEF4444))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IsolatedClockContent(isArabic: Boolean) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
    val timeText = remember(nowMillis / 60000L, isArabic) {
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis / 60000L, isArabic) {
        SimpleDateFormat("EEE, d MMM", locale).format(Date(nowMillis))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(timeText, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(dateText, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Text(if (isArabic) "iOS 27 • 120Hz" else "iOS 27 • 120Hz", color = Color(0xFF7DD3FC), fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }

        Canvas(modifier = Modifier.size(62.dp)) {
            val r = size.minDimension / 2f
            val c = Offset(r, r)
            drawCircle(color = Color.White.copy(alpha = 0.14f), radius = r, center = c)
            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val start = Offset(c.x + (r * 0.78f * cos(angle)).toFloat(), c.y + (r * 0.78f * sin(angle)).toFloat())
                val end = Offset(c.x + (r * 0.92f * cos(angle)).toFloat(), c.y + (r * 0.92f * sin(angle)).toFloat())
                drawLine(Color.White.copy(alpha = 0.5f), start, end, strokeWidth = 1.5f)
            }
            val sec = cal.get(Calendar.SECOND)
            val min = cal.get(Calendar.MINUTE)
            val hr = cal.get(Calendar.HOUR)
            val hrAngle = ((hr + min / 60f) * 30.0 - 90.0) * PI / 180.0
            val minAngle = (min * 6.0 - 90.0) * PI / 180.0
            val secAngle = (sec * 6.0 - 90.0) * PI / 180.0

            drawLine(Color.White, c, Offset(c.x + (r * 0.48f * cos(hrAngle)).toFloat(), c.y + (r * 0.48f * sin(hrAngle)).toFloat()), 3.2f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.9f), c, Offset(c.x + (r * 0.70f * cos(minAngle)).toFloat(), c.y + (r * 0.70f * sin(minAngle)).toFloat()), 2.4f, StrokeCap.Round)
            drawLine(Color(0xFFF59E0B), c, Offset(c.x + (r * 0.78f * cos(secAngle)).toFloat(), c.y + (r * 0.78f * sin(secAngle)).toFloat()), 1.5f, StrokeCap.Round)
            drawCircle(color = Color(0xFFF59E0B), radius = 3f, center = c)
        }
    }
}

@Composable
fun InteractiveQuickButtonsBar(
    hazeState: HazeState,
    settings: LauncherSettings,
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenSiri: () -> Unit,
    onOpenLockScreen: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassActionButton(Icons.Rounded.FlashlightOn, if (settings.isArabic) "كشاف" else "Torch", isFlashlightOn, hazeState, settings, Color(0xFFF59E0B), Modifier.weight(1f), onToggleFlashlight)
        LiquidGlassActionButton(Icons.Rounded.Calculate, if (settings.isArabic) "حاسبة" else "Calc", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f), onOpenCalculator)
        LiquidGlassActionButton(Icons.Rounded.EditNote, if (settings.isArabic) "ملاحظة" else "Notes", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f), onOpenNotes)
        LiquidGlassActionButton(Icons.Rounded.Timer, if (settings.isArabic) "مؤقت" else "Timer", false, hazeState, settings, Color(0xFF38BDF8), Modifier.weight(1f), onOpenTimer)
        LiquidGlassActionButton(Icons.Rounded.AutoAwesome, "Siri", true, hazeState, settings, Color(0xFF6366F1), Modifier.weight(1f), onOpenSiri)
        LiquidGlassActionButton(Icons.Rounded.Lock, if (settings.isArabic) "قفل" else "Lock", false, hazeState, settings, Color(0xFF0EA5E9), Modifier.weight(1f), onOpenLockScreen)
    }
}

@Composable
fun InteractiveTasksWidget(
    tasks: List<DailyTaskItem>,
    hazeState: HazeState,
    settings: LauncherSettings,
    onToggleTask: (Long) -> Unit
) {
    LiquidGlassPanel(
        hazeState = hazeState,
        settings = settings,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (settings.isArabic) "مهام اليوم التفاعلية" else "Interactive Tasks", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("${tasks.count { it.completed }}/${tasks.size}", color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            tasks.take(3).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleTask(item.id) }
                        .padding(vertical = 3.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (item.completed) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.title,
                        color = if (item.completed) Color.White.copy(alpha = 0.55f) else Color.White,
                        fontSize = 12.sp,
                        textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
