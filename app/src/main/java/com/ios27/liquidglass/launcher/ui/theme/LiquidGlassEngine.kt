package com.ios27.liquidglass.launcher.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
    // Authentic Apple iOS 26/27 Liquid Glass luminous wave palettes
    val palettes: List<Pair<String, List<Color>>> = listOf(
        "iOS 27 Liquid Blue" to listOf(Color(0xFF061638), Color(0xFF0A4DA2), Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF0B1F4B)),
        "iOS 27 Sunset Silk" to listOf(Color(0xFF1A0B2E), Color(0xFF6B21A8), Color(0xFFEC4899), Color(0xFFFDBA74), Color(0xFF1E1035)),
        "iOS 27 Titanium" to listOf(Color(0xFF0A0C10), Color(0xFF1E293B), Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF0F172A)),
        "iOS 27 Emerald" to listOf(Color(0xFF022C22), Color(0xFF0F766E), Color(0xFF2DD4BF), Color(0xFFA7F3D0), Color(0xFF064E3B)),
        "iOS 27 Cobalt" to listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF6366F1), Color(0xFFA5B4FC), Color(0xFF1E1B4B)),
        "iOS 27 Desert Gold" to listOf(Color(0xFF271408), Color(0xFF9A3412), Color(0xFFF59E0B), Color(0xFFFEF3C7), Color(0xFF3B1A0A))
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
                Brush.verticalGradient(
                    colors = listOf(colors[0], colors[1], colors[4])
                )
            )
    ) {
        // Authentic Apple fluid ribbon light waves so Liquid Glass refracts real contrast behind it
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors[2].copy(alpha = 0.85f), colors[1].copy(alpha = 0.2f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.26f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.22f, h * 0.26f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors[3].copy(alpha = 0.65f), colors[2].copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.48f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.82f, h * 0.48f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors[2].copy(alpha = 0.60f), Color.Transparent),
                    center = Offset(w * 0.35f, h * 0.82f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.35f, h * 0.82f)
            )
        }
    }
}

@Composable
fun LiquidGlassSurface(
    hazeState: HazeState,
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tintOverride: Color? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val baseTint = tintOverride ?: when (settings.glassStyle) {
        GlassStyle.CLEAR -> Color.White.copy(alpha = settings.glassOpacity.coerceIn(0.12f, 0.38f))
        GlassStyle.FROSTED_DARK -> Color(0xFF0A0D14).copy(alpha = (settings.glassOpacity + 0.34f).coerceIn(0.42f, 0.78f))
        GlassStyle.TINTED -> Color(0xFF38BDF8).copy(alpha = settings.glassOpacity.coerceIn(0.16f, 0.40f))
    }

    // Apple iOS 27 optical specular rim: bright top-left refraction catching light, soft bottom-right edge
    val specularRim = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.78f),
            Color.White.copy(alpha = 0.16f),
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.42f)
        ),
        start = Offset(0f, 0f),
        end = Offset(480f, 480f)
    )

    val topCausticGlow = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            Color.White.copy(alpha = 0.04f),
            Color.Transparent
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .hazeChild(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = Color.Transparent,
                    tints = listOf(HazeTint(baseTint)),
                    blurRadius = settings.blurRadiusDp.dp,
                    noiseFactor = 0.03f
                )
            )
            .background(topCausticGlow)
            .border(width = 1.1.dp, brush = specularRim, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidCircleButton(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    hazeState: HazeState,
    settings: LauncherSettings,
    sizeDp: Int = 58,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "circleScale"
    )
    val tint by animateColorAsState(
        targetValue = if (active) activeColor.copy(alpha = 0.92f) else Color.White.copy(alpha = if (pressed) 0.34f else 0.18f),
        label = "circleTint"
    )

    LiquidGlassSurface(
        hazeState = hazeState,
        settings = settings,
        shape = CircleShape,
        tintOverride = tint,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .size(sizeDp.dp)
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.align(Alignment.Center).size((sizeDp * 0.44f).dp)
        )
    }
}

@Composable
fun LiquidGlassPillButton(
    text: String,
    icon: ImageVector? = null,
    active: Boolean = false,
    hazeState: HazeState,
    settings: LauncherSettings,
    activeColor: Color = Color(0xFF007AFF),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pillScale"
    )

    LiquidGlassSurface(
        hazeState = hazeState,
        settings = settings,
        shape = CircleShape,
        tintOverride = if (active) activeColor.copy(alpha = 0.88f) else Color.White.copy(alpha = if (pressed) 0.32f else 0.18f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            if (icon != null) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
