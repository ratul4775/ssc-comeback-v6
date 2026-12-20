package com.ssccomeback.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen animated Obsidian Aurora canvas.
 * Luminous cyan, indigo, and emerald orbs drift gently behind translucent
 * Liquid Glass cards so every screen feels alive without heavy GPU blur cost.
 */
@Composable
fun AuroraGlassBackground(content: @Composable BoxScope.() -> Unit) {
    val infinite = rememberInfiniteTransition(label = "auroraMesh")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraPhase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        AppColors.BgDeep,
                        AppColors.AuroraIndigo.copy(alpha = 0.62f),
                        AppColors.Bg
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1100f, 2000f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Drifting Electric Ice Cyan orb (top-left)
            val c1 = Offset(
                x = w * (0.22f + 0.08f * cos(phase)),
                y = h * (0.14f + 0.06f * sin(phase))
            )
            val r1 = size.minDimension * 0.72f * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AppColors.AuroraCyan.copy(alpha = 0.72f),
                        AppColors.Cyan.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = c1,
                    radius = r1
                ),
                radius = r1,
                center = c1
            )

            // Drifting Emerald Aurora orb (mid-right)
            val c2 = Offset(
                x = w * (0.84f + 0.07f * sin(phase * 1.1f)),
                y = h * (0.56f + 0.08f * cos(phase * 0.9f))
            )
            val r2 = size.minDimension * 0.68f * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AppColors.AuroraEmerald.copy(alpha = 0.58f),
                        AppColors.CheckGreen.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = c2,
                    radius = r2
                ),
                radius = r2,
                center = c2
            )

            // Subtle Indigo-Violet deep refraction orb (bottom-left)
            val c3 = Offset(
                x = w * (0.18f + 0.06f * sin(phase * 0.7f)),
                y = h * (0.86f + 0.05f * cos(phase))
            )
            val r3 = size.minDimension * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AppColors.Violet.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = c3,
                    radius = r3
                ),
                radius = r3,
                center = c3
            )
        }
        content()
    }
}

/**
 * Reusable Liquid Glass card with frosted vertical sheen and specular diagonal rim.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    accentBorder: Color? = null,
    tintFill: Color? = null,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (accentBorder != null) {
        Brush.linearGradient(
            listOf(
                accentBorder.copy(alpha = 0.88f),
                accentBorder.copy(alpha = 0.30f),
                Color(0x40FFFFFF)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0x5AFFFFFF),
                Color(0x16FFFFFF),
                Color(0x3838BDF8)
            )
        )
    }
    val fillBrush = Brush.verticalGradient(
        listOf(
            tintFill ?: Color(0x2BFFFFFF),
            tintFill?.copy(alpha = 0.09f) ?: Color(0x10FFFFFF)
        )
    )
    val baseMod = modifier
        .clip(shape)
        .background(fillBrush, shape)
        .border(1.dp, borderBrush, shape)
    val clickMod = if (onClick != null) baseMod.clickable(onClick = onClick) else baseMod

    Column(modifier = clickMod.padding(padding), content = content)
}

/**
 * Neon Liquid Glass text with glowing aurora aura and crisp SansSerif tracking.
 */
@Composable
fun NeonGlassText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AppColors.TextPrimary,
    glowColor: Color = AppColors.Cyan,
    fontSize: TextUnit = 22.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    letterSpacing: TextUnit = 0.6.sp,
    blurRadius: Float = 18f
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = AppType.Display,
            fontWeight = fontWeight,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            color = color,
            shadow = Shadow(
                color = glowColor.copy(alpha = 0.70f),
                offset = Offset(0f, 0f),
                blurRadius = blurRadius
            )
        )
    )
}
