package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AsDarkColorScheme = darkColorScheme(
    primary = AsScarlet,
    onPrimary = AsWhitePure,
    primaryContainer = AsActiveBg,
    onPrimaryContainer = AsWhitePure,
    secondary = AsWhitePrimary,
    onSecondary = AsBlackDeep,
    secondaryContainer = AsSurfaceHigh,
    onSecondaryContainer = AsWhitePrimary,
    tertiary = AsProfitGreen,
    onTertiary = AsBlackDeep,
    background = AsBlackDeep,
    onBackground = AsWhitePrimary,
    surface = AsSurfaceCard,
    onSurface = AsWhitePrimary,
    surfaceVariant = AsBlackPanelDark,
    onSurfaceVariant = AsTextSecondary,
    outline = AsBorderInput,
    outlineVariant = AsBorderSubtle,
    error = AsScarlet,
    onError = AsWhitePure
)

private val AsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ASBusinessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AsDarkColorScheme,
        typography = Typography,
        shapes = AsShapes,
        content = content
    )
}
