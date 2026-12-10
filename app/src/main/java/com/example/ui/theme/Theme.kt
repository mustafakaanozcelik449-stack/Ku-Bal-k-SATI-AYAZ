package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = LagoonTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCBECEE),
    onPrimaryContainer = DeepLagoon,
    secondary = SunlitTerracotta,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE2CF),
    onSecondaryContainer = WarmCedar,
    tertiary = LeafEmerald,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD4F1E1),
    onTertiaryContainer = DeepForestInk,
    background = WarmCream,
    onBackground = DeepForestInk,
    surface = WarmCream,
    onSurface = DeepForestInk,
    surfaceVariant = SandSurface,
    onSurfaceVariant = MutedSageInk,
    error = AlertCrimson,
    onError = Color.White,
    outline = Color(0xFFD4CBB8)
)

private val DarkColors = darkColorScheme(
    primary = BioAquaGlow,
    onPrimary = Color(0xFF062527),
    primaryContainer = DeepLagoon,
    onPrimaryContainer = Color(0xFFBDEFEF),
    secondary = LanternGold,
    onSecondary = Color(0xFF2D1B06),
    secondaryContainer = WarmCedar,
    onSecondaryContainer = Color(0xFFFFE5B8),
    tertiary = SoftLeafLight,
    onTertiary = Color(0xFF0A2A1A),
    background = TwilightNight,
    onBackground = Color(0xFFEAF3EE),
    surface = TwilightSurface,
    onSurface = Color(0xFFEAF3EE),
    surfaceVariant = TwilightCard,
    onSurfaceVariant = Color(0xFFACC1B7),
    error = Color(0xFFFF7B6B),
    onError = Color(0xFF3A0A05),
    outline = Color(0xFF395046)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun KusAkvaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
