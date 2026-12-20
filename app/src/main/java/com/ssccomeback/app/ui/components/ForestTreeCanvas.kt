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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ssccomeback.app.theme.AppColors
import kotlin.math.sin

/**
 * Forest-style animated growing tree canvas.
 * Grows smoothly from seed -> sprout -> sapling -> full blooming tree
 * with gentle breeze sway and ambient glowing particles.
 */
@Composable
fun ForestTreeCanvas(
    progress: Float,          // 0f .. 1f
    species: String = "Pine", // "Pine", "Bamboo", "Sakura", "Banyan", "Golden"
    withered: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tr = rememberInfiniteTransition(label = "forestTree")
    val sway by tr.animateFloat(
        -1f, 1f,
        infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway"
    )
    val drift by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "drift"
    )

    val (canopyMain, canopyLight, glowColor) = when {
        withered -> Triple(Color(0xFF4B5563), Color(0xFF6B7280), Color(0xFF374151))
        species == "Sakura" -> Triple(Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFFEC4899))
        species == "Golden" -> Triple(Color(0xFFF59E0B), Color(0xFFFDE68A), Color(0xFFFBBF24))
        species == "Bamboo" -> Triple(Color(0xFF34D399), Color(0xFFA7F3D0), Color(0xFF10B981))
        species == "Banyan" -> Triple(Color(0xFF059669), Color(0xFF6EE7B7), Color(0xFF38BDF8))
        else -> Triple(Color(0xFF10B981), Color(0xFF67E8F9), Color(0xFF38BDF8))
    }

    val p = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(
                Brush.radialGradient(
                    listOf(glowColor.copy(alpha = 0.22f), Color(0x140F172A), Color(0xFF060A14))
                ),
                RoundedCornerShape(22.dp)
            )
            .border(1.dp, Brush.linearGradient(listOf(Color(0x55FFFFFF), glowColor.copy(alpha = 0.35f))), RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            val cx = size.width / 2f
            val groundY = size.height - 34f
            val wind = sway * (4f + p * 8f)

            // Outer circular progress halo
            val ringRadius = (size.minDimension / 2f) - 18f
            val ringCenter = Offset(cx, size.height / 2f - 4f)
            drawCircle(
                color = Color(0x22FFFFFF),
                radius = ringRadius,
                center = ringCenter,
                style = Stroke(width = 6f)
            )
            drawArc(
                color = if (withered) AppColors.Red else glowColor,
                startAngle = -90f,
                sweepAngle = 360f * p,
                useCenter = false,
                topLeft = Offset(ringCenter.x - ringRadius, ringCenter.y - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            // Ground soil island
            drawOval(
                color = Color(0xFF1E293B),
                topLeft = Offset(cx - 56f, groundY - 8f),
                size = Size(112f, 20f)
            )
            drawOval(
                color = canopyMain.copy(alpha = 0.35f),
                topLeft = Offset(cx - 48f, groundY - 10f),
                size = Size(96f, 12f)
            )

            // Trunk grows smoothly with progress
            val trunkH = 14f + p * 82f
            val trunkTop = Offset(cx + wind * 0.45f, groundY - trunkH)
            drawLine(
                color = if (withered) Color(0xFF52525B) else Color(0xFF8B5E3C),
                start = Offset(cx, groundY - 2f),
                end = trunkTop,
                strokeWidth = 6f + p * 9f,
                cap = StrokeCap.Round
            )

            // Branches & Foliage stages
            if (p > 0.18f) {
                val bScale = ((p - 0.18f) / 0.82f).coerceIn(0f, 1f)
                val leafR = 12f + bScale * 34f
                // Left/Right sub-clusters
                drawCircle(canopyMain.copy(alpha = 0.9f), radius = leafR * 0.78f, center = Offset(trunkTop.x - leafR * 0.65f + wind * 0.3f, trunkTop.y + 8f))
                drawCircle(canopyMain.copy(alpha = 0.9f), radius = leafR * 0.78f, center = Offset(trunkTop.x + leafR * 0.65f + wind * 0.3f, trunkTop.y + 8f))
                // Main canopy crown
                drawCircle(canopyMain, radius = leafR, center = Offset(trunkTop.x + wind * 0.5f, trunkTop.y - leafR * 0.3f))
                // Top specular highlight
                drawCircle(canopyLight.copy(alpha = 0.65f), radius = leafR * 0.52f, center = Offset(trunkTop.x - leafR * 0.2f + wind * 0.55f, trunkTop.y - leafR * 0.52f))
            } else {
                // Cute seed / sprout
                drawCircle(canopyLight, radius = 7f + p * 18f, center = Offset(trunkTop.x, trunkTop.y - 4f))
            }

            // Ambient floating sparkles / sakura petals
            if (!withered && p > 0.3f) {
                for (i in 0..5) {
                    val phase = (drift + i * 0.17f) % 1f
                    val px = cx - 72f + i * 28f + sin(phase * 6.28f) * 14f
                    val py = groundY - 25f - phase * 110f
                    drawCircle(
                        color = canopyLight.copy(alpha = (1f - phase) * 0.75f),
                        radius = 2.6f + (i % 2) * 1.4f,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}
