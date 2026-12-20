package com.ssccomeback.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Signature v6.0 Liquid Glass Prism booting sequence:
 * - Swirling aurora nebula orbs + counter-rotating orbital neon rings
 * - Floating translucent rounded glass prism with diagonal specular light sweep
 * - Neon-etched "SSC" monogram matching the upgraded v6 launcher icon
 * - Liquid-filled progress capsule synced with async Dispatchers.IO hydration
 */
@Composable
fun BootSplashOverlay(
    progress: Float,
    statusText: String
) {
    val prismScale = remember { Animatable(0.58f) }
    val prismAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        prismAlpha.animateTo(1f, animationSpec = tween(280, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        prismScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    LaunchedEffect(Unit) {
        titleOffset.animateTo(0f, animationSpec = tween(420, easing = FastOutSlowInEasing))
    }

    val infinite = rememberInfiniteTransition(label = "bootV6")
    val outerSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outerSpin"
    )
    val innerSpin by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerSpin"
    )
    val sheenSlide by infinite.animateFloat(
        initialValue = -1.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheenSlide"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val safeProgress = progress.coerceIn(0f, 1f)
    val pctText = "${(safeProgress * 100f).roundToInt()}%"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04060B)),
        contentAlignment = Alignment.Center
    ) {
        // Swirling ambient Obsidian Aurora energy field + orbiting particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.43f
            val rad = Math.toRadians(outerSpin.toDouble())

            val cCyan = Offset(cx + cos(rad).toFloat() * 48f, cy + sin(rad).toFloat() * 34f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AppColors.Cyan.copy(alpha = 0.28f),
                        AppColors.Cyan.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = cCyan,
                    radius = size.minDimension * 0.65f * glowPulse
                ),
                radius = size.minDimension * 0.65f * glowPulse,
                center = cCyan
            )

            val cEmerald = Offset(cx - cos(rad).toFloat() * 54f, cy - sin(rad).toFloat() * 42f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AppColors.CheckGreen.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = cEmerald,
                    radius = size.minDimension * 0.56f * glowPulse
                ),
                radius = size.minDimension * 0.56f * glowPulse,
                center = cEmerald
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AppColors.Violet.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy + 120f),
                    radius = size.minDimension * 0.48f
                ),
                radius = size.minDimension * 0.48f,
                center = Offset(cx, cy + 120f)
            )

            // 8 orbiting glass-light spark particles
            val orbitBase = size.minDimension * 0.34f
            for (i in 0 until 8) {
                val angle = Math.toRadians((outerSpin * 0.7 + i * 45.0))
                val wobble = 1f + 0.12f * sin(Math.toRadians((innerSpin + i * 60.0))).toFloat()
                val px = cx + cos(angle).toFloat() * orbitBase * wobble
                val py = cy + sin(angle).toFloat() * orbitBase * wobble
                val pColor = if (i % 2 == 0) AppColors.Cyan else AppColors.CheckGreen
                drawCircle(
                    color = pColor.copy(alpha = 0.55f),
                    radius = if (i % 2 == 0) 3.2.dp.toPx() else 2.2.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Floating Liquid Glass SSC Prism Crest
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer {
                        scaleX = prismScale.value
                        scaleY = prismScale.value
                        alpha = prismAlpha.value
                    },
                contentAlignment = Alignment.Center
            ) {
                // Counter-rotating dual neon orbital rings
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerInset = 6.dp.toPx()
                    val outerSize = Size(size.width - outerInset * 2f, size.height - outerInset * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                AppColors.Cyan,
                                AppColors.CheckGreen,
                                Color.Transparent
                            )
                        ),
                        startAngle = outerSpin,
                        sweepAngle = 200f,
                        useCenter = false,
                        topLeft = Offset(outerInset, outerInset),
                        size = outerSize,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val innerInset = 18.dp.toPx()
                    val innerSize = Size(size.width - innerInset * 2f, size.height - innerInset * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                AppColors.Violet.copy(alpha = 0.85f),
                                AppColors.Cyan.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        ),
                        startAngle = innerSpin,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = innerSize,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Frosted 3D Glass Squircle Prism with diagonal specular light sweep
                val prismShape = RoundedCornerShape(28.dp)
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(prismShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0x4538BDF8),
                                    Color(0xCC0A1322),
                                    Color(0x3510B981)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(300f, 300f)
                            )
                        )
                        .border(
                            width = 1.6.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xCCFFFFFF),
                                    AppColors.Cyan.copy(alpha = 0.7f),
                                    AppColors.Violet.copy(alpha = 0.55f),
                                    AppColors.CheckGreen.copy(alpha = 0.75f)
                                )
                            ),
                            shape = prismShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Animated diagonal specular light beam sweeping across the glass
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sx = size.width * sheenSlide
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent
                                ),
                                start = Offset(sx - 40f, 0f),
                                end = Offset(sx + 60f, size.height)
                            ),
                            cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                        )
                    }

                    // Etched neon "SSC" monogram matching the launcher icon
                    Text(
                        text = "SSC",
                        style = TextStyle(
                            fontFamily = AppType.Display,
                            fontWeight = FontWeight.Black,
                            fontSize = 31.sp,
                            letterSpacing = 2.6.sp,
                            color = Color(0xFFF8FAFC),
                            shadow = Shadow(
                                color = AppColors.Cyan.copy(alpha = 0.92f),
                                offset = Offset(0f, 0f),
                                blurRadius = 22f
                            )
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = prismAlpha.value
                    translationY = titleOffset.value
                }
            ) {
                NeonGlassText(
                    text = "SSC COMEBACK",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.2.sp,
                    glowColor = AppColors.Cyan,
                    blurRadius = 22f
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "LIQUID GLASS • OBSIDIAN AURORA v6.0",
                    color = AppColors.CheckGreen.copy(alpha = 0.92f),
                    fontFamily = AppType.Mono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Liquid-filled Glass Progress Capsule
            Box(
                modifier = Modifier
                    .width(236.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                AppColors.Cyan.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.16f),
                                AppColors.CheckGreen.copy(alpha = 0.45f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(safeProgress)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(AppColors.Cyan, AppColors.Violet, AppColors.CheckGreen)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = statusText,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "bootStatus"
            ) { text ->
                Text(
                    text = "$text  •  $pctText",
                    color = AppColors.TextSecondary.copy(alpha = 0.85f),
                    fontFamily = AppType.Mono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}
