package com.ssccomeback.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Liquid Glass — Obsidian Aurora Design System (SSC Comeback v4):
 * - Deep midnight obsidian base (#05070D) with subtle cyan/indigo aurora depth.
 * - Translucent frosted glass surfaces with crisp specular rims.
 * - Electric Ice Cyan (#38BDF8) + Emerald Aurora (#10B981) signature accents,
 *   paired with Signal Coral (#FF4557) strictly for live timers & urgent alarms.
 * - Clean Sans-Serif for Bangla/English readability; Monospace for precision clocks.
 */
object AppColors {
    val Bg = Color(0xFF05070D)
    val BgDeep = Color(0xFF030509)
    val AuroraCyan = Color(0xFF0C2B3B)
    val AuroraIndigo = Color(0xFF1A1438)
    val AuroraEmerald = Color(0xFF0B2E28)

    val NavBar = Color(0xED080D17)        // Frosted dark obsidian nav bar
    val Card = Color(0x1CFFFFFF)          // Translucent liquid glass surface
    val CardElevated = Color(0x28FFFFFF)  // Elevated frosted glass
    val CardSolid = Color(0xF50B111E)     // Opaque frosted glass for dialogs & sheets
    val Hairline = Color(0x2BFFFFFF)      // Subtle specular glass border
    val HairlineStrong = Color(0x4DFFFFFF)

    val White = Color(0xFFF8FAFC)
    val Cyan = Color(0xFF38BDF8)          // Signature Liquid Glass primary glow
    val CyanSoft = Color(0x2638BDF8)
    val Red = Color(0xFFFF4557)           // Focal alarm / urgent / recording pulse
    val RedSoft = Color(0x26FF4557)
    val Violet = Color(0xFFA78BFA)
    val VioletSoft = Color(0x24A78BFA)
    val Amber = Color(0xFFFBBF24)
    val AmberSoft = Color(0x22FBBF24)
    val Success = Color(0xFFE2E8F0)
    val CheckGreen = Color(0xFF10B981)    // Forest emerald completion
    val CheckGreenSoft = Color(0x2410B981)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF8A9AB0)
}

object AppType {
    val Mono = FontFamily.Monospace
    val Sans = FontFamily.SansSerif
    val Display = FontFamily.SansSerif

    val CyanGlow = Shadow(
        color = Color(0xAA38BDF8),
        offset = Offset(0f, 0f),
        blurRadius = 18f
    )
    val EmeraldGlow = Shadow(
        color = Color(0xAA10B981),
        offset = Offset(0f, 0f),
        blurRadius = 16f
    )
    val RedGlow = Shadow(
        color = Color(0xAAFF4557),
        offset = Offset(0f, 0f),
        blurRadius = 16f
    )
    val SubtleGlassGlow = Shadow(
        color = Color(0x6638BDF8),
        offset = Offset(0f, 0f),
        blurRadius = 10f
    )
}

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = AppType.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.6.sp,
        color = AppColors.TextPrimary,
        shadow = AppType.CyanGlow
    ),
    titleLarge = TextStyle(
        fontFamily = AppType.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.45.sp,
        color = AppColors.TextPrimary,
        shadow = AppType.SubtleGlassGlow
    ),
    titleMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.25.sp,
        color = AppColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
        color = AppColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
        color = AppColors.TextMuted
    )
)

private val LiquidGlassScheme = darkColorScheme(
    primary = AppColors.Cyan,
    onPrimary = Color(0xFF04131D),
    secondary = AppColors.Red,
    onSecondary = Color.White,
    tertiary = AppColors.CheckGreen,
    background = AppColors.Bg,
    surface = AppColors.CardSolid,
    surfaceVariant = Color(0xFF161E2E),
    onBackground = AppColors.TextPrimary,
    onSurface = AppColors.TextPrimary,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.Hairline,
    error = AppColors.Red
)

@Composable
fun SSCComebackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiquidGlassScheme,
        typography = AppTypography,
        content = content
    )
}
