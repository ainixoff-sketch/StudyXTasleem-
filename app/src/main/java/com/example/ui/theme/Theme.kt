package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TasleemDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF003844),
    onPrimaryContainer = Color(0xFF9AF3FF),
    secondary = NeonEmerald,
    onSecondary = Color(0xFF002116),
    secondaryContainer = Color(0xFF083828),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = CyberGold,
    onTertiary = Color(0xFF281800),
    tertiaryContainer = Color(0xFF3E2804),
    onTertiaryContainer = Color(0xFFFDE68A),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = Color(0xFF22304D),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1A2438),
    error = CrimsonAlert,
    onError = Color(0xFF2B000A),
    errorContainer = Color(0xFF4C0D1D),
    onErrorContainer = Color(0xFFFFD9DF)
)

private val TasleemLightColorScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = BrandPurpleSoft,
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = RoyalBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF10B981),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    background = SheetLavenderBg,
    onBackground = LightTextPrimary,
    surface = LightCloudSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCloudCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightCloudBg,
    surfaceContainerLow = LightCloudSurface,
    surfaceContainer = LightCloudCard,
    surfaceContainerHigh = LightCloudCardElevated,
    surfaceContainerHighest = Color(0xFFE0E7FF),
    outline = LightCloudBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337)
)

val TasleemShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TasleemTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) TasleemDarkColorScheme else TasleemLightColorScheme,
        typography = TasleemTypography,
        shapes = TasleemShapes,
        content = content
    )
}
