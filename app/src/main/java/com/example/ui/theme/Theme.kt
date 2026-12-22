package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MercaoLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySurface,
    onPrimaryContainer = NavyPrimary,
    secondary = AmberBrand,
    onSecondary = NavyPrimary,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = AmberTextDark,
    tertiary = FreshGreen,
    onTertiary = Color.White,
    tertiaryContainer = FreshGreenSoft,
    onTertiaryContainer = Color(0xFF135C32),
    background = AppBg,
    onBackground = TextBody,
    surface = CardWhite,
    onSurface = TextBody,
    surfaceVariant = InputBg,
    onSurfaceVariant = TextMuted,
    outline = Color(0xFFCED5E2),
    outlineVariant = BorderSubtle,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedSoft,
    onErrorContainer = AlertRed
)

val MercaoListoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MercaoListoTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MercaoLightColorScheme,
        typography = MercaoListoTypography,
        shapes = MercaoListoShapes,
        content = content
    )
}
