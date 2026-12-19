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

private val LightColorScheme = lightColorScheme(
    primary = WhatsAppDeepGreen,
    onPrimary = Color.White,
    primaryContainer = BrandForestSoft,
    onPrimaryContainer = BrandForestDark,
    secondary = BrandGoldDark,
    onSecondary = Color.White,
    secondaryContainer = BrandGoldSoft,
    onSecondaryContainer = BrandForestDark,
    tertiary = BrandForestMid,
    onTertiary = Color.White,
    background = SurfaceLight,
    onBackground = InkPrimary,
    surface = SurfaceContainerLowest,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = OutlineSubtle,
    outlineVariant = SurfaceContainerHigh,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedSoft,
    onErrorContainer = DangerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4FB8A8),
    onPrimary = BrandForestDark,
    primaryContainer = WhatsAppDeepGreen,
    onPrimaryContainer = BrandForestMist,
    secondary = BrandGold,
    onSecondary = BrandForestDark,
    secondaryContainer = Color(0xFF493A18),
    onSecondaryContainer = BrandGoldSoft,
    tertiary = Color(0xFF7AD0C2),
    onTertiary = BrandForestDark,
    background = DarkSurface,
    onBackground = DarkInkPrimary,
    surface = DarkSurfaceContainer,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurfaceContainer,
    surfaceContainer = DarkSurfaceContainerHigh,
    surfaceContainerHigh = Color(0xFF283631),
    outline = DarkOutline,
    outlineVariant = DarkSurfaceContainerHigh,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val FnrShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FnrEnterpriseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FnrShapes,
        content = content
    )
}
