package com.chakribarta.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CanvasCharcoal = Color(0xFF101015)
val CardDark = Color(0xFF1B1B24)
val CardElevated = Color(0xFF232230)
val SoftBorder = Color(0xFF343247)
val TextOffWhite = Color(0xFFF4EFE9)
val TextMuted = Color(0xFFC2BDCE)
val AccentLavender = Color(0xFFB29BFF)
val LavenderSurface = Color(0xFF221F33)
val LavenderBorder = Color(0xFF473F6B)
val DemoBadgeBg = Color(0xFF332615)
val DemoBadgeBorder = Color(0xFF6B4E23)
val DemoBadgeText = Color(0xFFF5C97B)

private val ChakriBartaDarkScheme = darkColorScheme(
    primary = AccentLavender,
    onPrimary = CanvasCharcoal,
    secondary = Color(0xFF8E7AD6),
    onSecondary = CanvasCharcoal,
    background = CanvasCharcoal,
    onBackground = TextOffWhite,
    surface = CardDark,
    onSurface = TextOffWhite,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextMuted,
    outline = SoftBorder,
    outlineVariant = SoftBorder,
    error = Color(0xFFF28B82),
    onError = CanvasCharcoal
)

private val ChakriBartaTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        color = TextOffWhite
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        color = TextOffWhite
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextOffWhite
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Normal,
        color = TextMuted
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = TextMuted
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun ChakriBartaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChakriBartaDarkScheme,
        typography = ChakriBartaTypography,
        content = content
    )
}
