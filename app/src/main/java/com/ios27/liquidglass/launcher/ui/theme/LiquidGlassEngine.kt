package com.ios27.liquidglass.launcher.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ios27.liquidglass.launcher.data.GlassStyle
import com.ios27.liquidglass.launcher.data.LauncherSettings
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

object LiquidWallpapers {
    val palettes: List<Pair<String, List<Color>>> = listOf(
        "أورورا iOS 27" to listOf(Color(0xFF0A1026), Color(0xFF1B2B65), Color(0xFF3A4FA8), Color(0xFF7B3FA1), Color(0xFF131936)),
        "زمرد المحيط" to listOf(Color(0xFF041C24), Color(0xFF0B4F6C), Color(0xFF14919B), Color(0xFF0AD1C8), Color(0xFF062938)),
        "شفق الصحراء" to listOf(Color(0xFF1E0B24), Color(0xFF5C1E4E), Color(0xFFC2416C), Color(0xFFF59E0B), Color(0xFF28102D)),
        "تيتانيوم ليلي" to listOf(Color(0xFF07090F), Color(0xFF182032), Color(0xFF2E3B55), Color(0xFF161D2B), Color(0xFF05070B)),
        "سماء الكريستال" to listOf(Color(0xFF0C1E3A), Color(0xFF1D4ED8), Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFF0F172A)),
        "نيون كوزموس" to listOf(Color(0xFF0D0620), Color(0xFF3B0764), Color(0xFF9333EA), Color(0xFFEC4899), Color(0xFF13092B))
    )
}

@Composable
fun LiquidWallpaperBackground(
    wallpaperIndex: Int,
    modifier: Modifier = Modifier
) {
    val colors = LiquidWallpapers.palettes[wallpaperIndex.coerceIn(0, LiquidWallpapers.palettes.lastIndex)].second
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = colors,
                    start = Offset(0f, 0f),
                    end = Offset(1100f, 2400f)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(colors[2].copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(220f, 480f),
                        radius = 700f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(colors[3].copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(880f, 1650f),
                        radius = 750f
                    )
                )
        )
    }
}

@Composable
fun LiquidGlassPanel(
    hazeState: HazeState,
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(settings.cornerRadiusDp.dp),
    tintOverride: Color? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val baseTint = tintOverride ?: when (settings.glassStyle) {
        GlassStyle.CLEAR -> Color.White.copy(alpha = settings.glassOpacity.coerceIn(0.10f, 0.45f))
        GlassStyle.FROSTED_DARK -> Color(0xFF0D111A).copy(alpha = (settings.glassOpacity + 0.32f).coerceIn(0.40f, 0.80f))
        GlassStyle.TINTED -> Color(0xFF38BDF8).copy(alpha = settings.glassOpacity.coerceIn(0.14f, 0.42f))
    }

    val specularBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.68f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.40f)
        ),
        start = Offset(0f, 0f),
        end = Offset(500f, 500f)
    )

    val innerSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            Color.Transparent,
            Color.Black.copy(alpha = 0.08f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .hazeChild(
                state = hazeState,
                shape = shape,
                style = HazeStyle(
                    backgroundColor = Color.Transparent,
                    tint = HazeTint(baseTint),
                    blurRadius = settings.blurRadiusDp.dp,
                    noiseFactor = 0.04f
                )
            )
            .background(innerSheen)
            .border(width = 1.dp, brush = specularBorder, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassActionButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    hazeState: HazeState,
    settings: LauncherSettings,
    activeColor: Color = Color(0xFF38BDF8),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btnScale"
    )

    val bgTint by animateColorAsState(
        targetValue = if (active) {
            activeColor.copy(alpha = if (isPressed) 0.92f else 0.78f)
        } else {
            Color.White.copy(alpha = if (isPressed) 0.32f else 0.16f)
        },
        label = "btnTint"
    )

    LiquidGlassPanel(
        hazeState = hazeState,
        settings = settings,
        shape = RoundedCornerShape(20.dp),
        tintOverride = bgTint,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            if (label.isNotBlank()) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun LiquidGlassPillButton(
    text: String,
    icon: ImageVector? = null,
    active: Boolean = false,
    hazeState: HazeState,
    settings: LauncherSettings,
    activeColor: Color = Color(0xFF0EA5E9),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pillScale"
    )

    LiquidGlassPanel(
        hazeState = hazeState,
        settings = settings,
        shape = CircleShape,
        tintOverride = if (active) activeColor.copy(alpha = 0.78f) else Color.White.copy(alpha = if (isPressed) 0.30f else 0.18f),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
