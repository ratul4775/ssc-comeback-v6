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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import kotlin.math.sin

@Composable
fun AnimatedBoyCanvas(animKey: String, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "boy")
    val bob by tr.animateFloat(0f, 10f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val pen by tr.animateFloat(-14f, 14f, infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pen")
    val pulse by tr.animateFloat(0.92f, 1.12f, infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val spark by tr.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "spark")

    val caption = when (animKey) {
        "blurting" -> "খাতায় না দেখে লেখো"
        "spaced_rep" -> "1 • 3 • 7 • 14 • 30 Days"
        "kaizen" -> "+1% Daily Growth"
        "pomodoro" -> "25:00 Deep Focus"
        "feynman" -> "সহজ ভাষায় শেখাও"
        "three_pass" -> "3-Pass Reading"
        "active_recall" -> "Recall First"
        "ikigai" -> "Clear Purpose"
        "shokunin" -> "Single-Task Mastery"
        "leitner" -> "Box 1 → 2 → 3"
        "cornell" -> "3-Section Note"
        else -> "Mixed Practice"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xFF0A1424), Color(0xFF0E1B30), Color(0xFF070C17))),
                RoundedCornerShape(20.dp)
            )
            .border(1.dp, Brush.linearGradient(listOf(Color(0x55FFFFFF), AppColors.Cyan.copy(0.45f))), RoundedCornerShape(20.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(184.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(184.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Ambient aurora focus halo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(AppColors.Cyan.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(cx, cy - 10f),
                        radius = 96f * pulse
                    ),
                    radius = 96f * pulse,
                    center = Offset(cx, cy - 10f)
                )

                // Floating knowledge particles
                for (i in 0..4) {
                    val phase = (spark + i * 0.2f) % 1f
                    val px = cx - 90f + i * 44f + sin(phase * 6.28f) * 10f
                    val py = cy + 40f - phase * 105f
                    drawCircle(
                        color = if (i % 2 == 0) AppColors.Cyan.copy(alpha = (1f - phase) * 0.8f) else AppColors.CheckGreen.copy(alpha = (1f - phase) * 0.7f),
                        radius = 2.6f,
                        center = Offset(px, py)
                    )
                }

                // Prop badge top-right
                if (animKey == "pomodoro") {
                    drawCircle(AppColors.Red.copy(alpha = 0.25f), radius = 26f * pulse, center = Offset(cx + 88f, cy - 50f))
                    drawCircle(AppColors.Red, radius = 19f, center = Offset(cx + 88f, cy - 50f))
                    drawLine(Color.White, Offset(cx + 88f, cy - 50f), Offset(cx + 88f, cy - 61f), 2.8f, StrokeCap.Round)
                    drawLine(Color.White, Offset(cx + 88f, cy - 50f), Offset(cx + 97f, cy - 50f), 2.8f, StrokeCap.Round)
                } else {
                    drawCircle(AppColors.Cyan.copy(alpha = 0.2f), radius = 24f * pulse, center = Offset(cx + 88f, cy - 50f))
                    drawCircle(AppColors.Cyan, radius = 16f, center = Offset(cx + 88f, cy - 50f), style = Stroke(2.2f))
                    drawCircle(Color.White, radius = 5f * pulse, center = Offset(cx + 88f, cy - 50f))
                }

                // Glass Desk
                drawRoundRect(
                    Brush.horizontalGradient(listOf(AppColors.Cyan.copy(0.45f), Color(0x66FFFFFF), AppColors.CheckGreen.copy(0.4f))),
                    Offset(cx - 88f, cy + 54f),
                    Size(176f, 8f),
                    CornerRadius(4f)
                )

                // Boy torso with breathing lift
                val by = cy + 12f - bob * 0.6f
                drawRoundRect(
                    Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))),
                    Offset(cx - 26f, by),
                    Size(52f, 44f),
                    CornerRadius(16f)
                )

                // Open Notebook glow
                drawRoundRect(Color(0xFF0F172A), Offset(cx - 46f, cy + 38f), Size(92f, 20f), CornerRadius(5f))
                drawRoundRect(AppColors.Cyan.copy(0.8f), Offset(cx - 46f, cy + 38f), Size(92f, 20f), CornerRadius(5f), style = Stroke(1.8f))
                drawLine(Color.White.copy(0.5f), Offset(cx, cy + 40f), Offset(cx, cy + 56f), 1.6f)

                // Head
                val hy = cy - 22f - bob * 0.7f
                drawCircle(Color(0xFFF8FAFC), radius = 24f, center = Offset(cx, hy))
                drawCircle(AppColors.Cyan.copy(0.6f), radius = 24f, center = Offset(cx, hy), style = Stroke(2f))
                // Hair arc
                val hair = Path().apply {
                    moveTo(cx - 24f, hy - 2f)
                    cubicTo(cx - 24f, hy - 32f, cx + 26f, hy - 34f, cx + 24f, hy - 2f)
                    lineTo(cx + 12f, hy - 10f)
                    lineTo(cx - 10f, hy - 8f)
                    close()
                }
                drawPath(hair, Color(0xFF0F172A))
                // Eyes
                drawCircle(Color(0xFF0F172A), radius = 2.6f, center = Offset(cx - 8f, hy + 2f))
                drawCircle(Color(0xFF0F172A), radius = 2.6f, center = Offset(cx + 8f, hy + 2f))
                // Focused smile
                drawArc(
                    color = AppColors.Cyan,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - 7f, hy + 6f),
                    size = Size(14f, 8f),
                    style = Stroke(2f, cap = StrokeCap.Round)
                )

                // Moving writing hand & stylus
                val hx = cx + 24f + pen * 0.7f
                val hty = cy + 42f - (bob * 0.25f)
                drawLine(Color.White, Offset(cx + 22f, by + 16f), Offset(hx, hty), 6f, StrokeCap.Round)
                drawLine(AppColors.Red, Offset(hx, hty), Offset(hx + 10f, hty - 14f), 3.4f, StrokeCap.Round)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = caption,
            color = AppColors.Cyan,
            fontFamily = AppType.Sans,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
