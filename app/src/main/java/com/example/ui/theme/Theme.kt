package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SoulDarkColorScheme = darkColorScheme(
    primary = SoulCrimson,
    onPrimary = SoulWhite,
    primaryContainer = SoulCrimsonDeep,
    onPrimaryContainer = SoulWhite,
    secondary = SoulCrimsonGlow,
    onSecondary = SoulObsidian,
    secondaryContainer = SoulSurfaceElevated,
    onSecondaryContainer = SoulWhite,
    tertiary = SoulWhatsAppGreen,
    onTertiary = SoulObsidian,
    background = SoulObsidian,
    onBackground = SoulWhite,
    surface = SoulCarbon,
    onSurface = SoulWhite,
    surfaceVariant = SoulSurface,
    onSurfaceVariant = SoulSilver,
    surfaceContainerLowest = SoulObsidian,
    surfaceContainerLow = SoulCarbon,
    surfaceContainer = SoulSurface,
    surfaceContainerHigh = SoulSurfaceElevated,
    surfaceContainerHighest = SoulSurfaceBright,
    outline = SoulOutline,
    outlineVariant = SoulDivider,
    error = SoulDanger,
    onError = SoulObsidian,
    errorContainer = SoulDangerBg,
    onErrorContainer = SoulDanger,
)

private val SoulShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SoulTopUpTheme(
    isSinhala: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SoulDarkColorScheme,
        typography = buildSoulTypography(isSinhala = isSinhala),
        shapes = SoulShapes,
        content = content,
    )
}
