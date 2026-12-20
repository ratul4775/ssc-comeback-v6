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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ssccomeback.app.theme.AppColors

@Composable
fun AnimatedExerciseCanvas(animKey: String, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "ex")
    val p by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(if (animKey == "pranayama") 2200 else 950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "motion"
    )
    val glowPulse by tr.animateFloat(
        0.88f, 1.12f,
        infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "glowPulse"
    )
    val isFace = animKey in listOf("mewing", "chin_tuck", "jaw_clench", "cheek_lift", "neck_stretch")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(198.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xFF0A1424), Color(0xFF0B222A), Color(0xFF070C17))),
                RoundedCornerShape(20.dp)
            )
            .border(1.dp, Brush.linearGradient(listOf(Color(0x55FFFFFF), AppColors.CheckGreen.copy(0.45f))), RoundedCornerShape(20.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(182.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            // Ambient radial energy glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        (if (isFace) AppColors.Red else AppColors.CheckGreen).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = 96f * glowPulse
                ),
                radius = 96f * glowPulse,
                center = Offset(cx, cy)
            )

            // Bottom progress guide bar
            drawLine(
                color = Color(0x28FFFFFF),
                start = Offset(cx - 72f, size.height - 10f),
                end = Offset(cx + 72f, size.height - 10f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = if (isFace) AppColors.Red else AppColors.CheckGreen,
                start = Offset(cx - 72f, size.height - 10f),
                end = Offset(cx - 72f + 144f * p, size.height - 10f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            if (isFace) {
                val shiftX = if (animKey == "chin_tuck") -12f * p else 0f
                val shoulders = Path().apply {
                    moveTo(cx - 54f, cy + 72f)
                    cubicTo(cx - 42f, cy + 40f, cx + 42f, cy + 40f, cx + 54f, cy + 72f)
                }
                drawPath(shoulders, AppColors.White, style = Stroke(3.2f, cap = StrokeCap.Round))
                drawRect(AppColors.Cyan.copy(0.7f), Offset(cx - 13f + shiftX * 0.4f, cy + 18f), Size(26f, 30f), style = Stroke(2.6f))

                if (animKey == "mewing" || animKey == "chin_tuck") {
                    val head = Path().apply {
                        moveTo(cx - 30f + shiftX, cy + 4f)
                        cubicTo(cx - 32f + shiftX, cy - 50f, cx + 26f + shiftX, cy - 54f, cx + 36f + shiftX, cy - 16f)
                        lineTo(cx + 44f + shiftX, cy - 1f)
                        lineTo(cx + 36f + shiftX, cy + 8f)
                        lineTo(cx + 40f + shiftX, cy + 17f)
                        lineTo(cx + 26f + shiftX, cy + 30f)
                        cubicTo(cx + 8f + shiftX, cy + 35f, cx - 16f + shiftX, cy + 30f, cx - 30f + shiftX, cy + 4f)
                    }
                    drawPath(head, Color(0xFF0A1220))
                    drawPath(head, Color.White, style = Stroke(2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    // Glowing jawline target contour
                    val jaw = Path().apply {
                        moveTo(cx - 14f + shiftX, cy + 16f)
                        lineTo(cx + 12f + shiftX, cy + 28f)
                        lineTo(cx + 32f + shiftX, cy + 22f)
                    }
                    drawPath(jaw, AppColors.Red, style = Stroke(5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(AppColors.Cyan, 3.4f, Offset(cx + 20f + shiftX, cy - 10f))
                    if (animKey == "mewing") {
                        drawLine(AppColors.Red, Offset(cx + 12f + shiftX, cy + 11f), Offset(cx + 24f + shiftX, cy + 1f - p * 7f), 3.4f, StrokeCap.Round)
                    }
                } else {
                    val head = Path().apply {
                        moveTo(cx - 40f, cy - 14f)
                        cubicTo(cx - 40f, cy - 58f, cx + 40f, cy - 58f, cx + 40f, cy - 14f)
                        lineTo(cx + 34f, cy + 14f)
                        lineTo(cx, cy + 36f)
                        lineTo(cx - 34f, cy + 14f)
                        close()
                    }
                    drawPath(head, Color(0xFF0A1220))
                    drawPath(head, Color.White, style = Stroke(2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(AppColors.Cyan, 3.2f, Offset(cx - 14f, cy - 12f))
                    drawCircle(AppColors.Cyan, 3.2f, Offset(cx + 14f, cy - 12f))
                    val jawGlow = Path().apply {
                        moveTo(cx - 30f, cy + 12f + p * 3f)
                        lineTo(cx, cy + 35f + p * 4f)
                        lineTo(cx + 30f, cy + 12f + p * 3f)
                    }
                    drawPath(jawGlow, AppColors.Red, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            } else {
                // Full-body animated athlete with breathing/rep halo
                val bodyDrop = if (animKey == "pushup" || animKey == "squat") p * 22f else 0f
                val headY = cy - 46f + bodyDrop
                drawCircle(AppColors.CheckGreen.copy(0.22f), 20f * glowPulse, Offset(cx, headY))
                drawCircle(Color.White, 14f, Offset(cx, headY), style = Stroke(2.8f))

                if (animKey == "pranayama") {
                    // Expanding breath ring
                    drawCircle(AppColors.Cyan.copy(0.32f), 28f + p * 38f, Offset(cx, cy + 6f), style = Stroke(3f))
                    drawLine(Color.White, Offset(cx, headY + 14f), Offset(cx, cy + 34f), 4f, StrokeCap.Round)
                    drawLine(AppColors.CheckGreen, Offset(cx, cy - 12f), Offset(cx - 28f, cy + 12f - p * 8f), 3.4f, StrokeCap.Round)
                    drawLine(AppColors.CheckGreen, Offset(cx, cy - 12f), Offset(cx + 28f, cy + 12f - p * 8f), 3.4f, StrokeCap.Round)
                    drawLine(Color.White, Offset(cx - 34f, cy + 44f), Offset(cx + 34f, cy + 44f), 4f, StrokeCap.Round)
                } else {
                    val shoulderY = headY + 20f
                    val hipY = cy + 18f + bodyDrop * 0.7f
                    drawLine(Color.White, Offset(cx, headY + 14f), Offset(cx, hipY), 4.2f, StrokeCap.Round)
                    val armSpread = if (animKey == "jumping_jack") 16f + p * 34f else 28f
                    val armLift = if (animKey == "jumping_jack") -p * 42f else p * 18f
                    drawLine(AppColors.Cyan, Offset(cx, shoulderY), Offset(cx - armSpread, shoulderY + 16f + armLift), 3.6f, StrokeCap.Round)
                    drawLine(AppColors.Cyan, Offset(cx, shoulderY), Offset(cx + armSpread, shoulderY + 16f + armLift), 3.6f, StrokeCap.Round)
                    val legSpread = if (animKey == "jumping_jack") 12f + p * 24f else 18f
                    drawLine(AppColors.CheckGreen, Offset(cx, hipY), Offset(cx - legSpread, cy + 64f), 3.8f, StrokeCap.Round)
                    drawLine(AppColors.CheckGreen, Offset(cx, hipY), Offset(cx + legSpread, cy + 64f), 3.8f, StrokeCap.Round)
                }
            }
        }
    }
}
