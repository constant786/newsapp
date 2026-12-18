package com.chakribarta.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BrandTeal = Color(0xFF0F4C5C)
val BrandTealDark = Color(0xFF0A3642)
val SurfaceBg = Color(0xFFF4F6F9)
val CardWhite = Color(0xFFFFFFFF)
val InkPrimary = Color(0xFF111827)
val InkSecondary = Color(0xFF4B5563)
val DemoBadgeBg = Color(0xFFFEF3C7)
val DemoBadgeText = Color(0xFF92400E)
val TypeBadgeBg = Color(0xFFE0F2FE)
val TypeBadgeText = Color(0xFF0C4A6E)

private val ChakriBartaColorScheme = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color.White,
    secondary = Color(0xFF2B6CB0),
    onSecondary = Color.White,
    background = SurfaceBg,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFEEF2F6),
    onSurfaceVariant = InkSecondary,
    error = Color(0xFFB91C1C),
    onError = Color.White
)

private val ChakriBartaTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 35.sp,
        fontWeight = FontWeight.Bold,
        color = InkPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 17.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Normal,
        color = InkPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = InkSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    )
)

@Composable
fun ChakriBartaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChakriBartaColorScheme,
        typography = ChakriBartaTypography,
        content = content
    )
}
