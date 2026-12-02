package com.izaya.lybraria.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NavyDarkPrimary,
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF1E3A63),
    onPrimaryContainer = Color(0xFFD9E4F5),
    secondary = AmberDarkSecondary,
    onSecondary = Color(0xFF3D2504),
    secondaryContainer = Color(0xFF5A3908),
    onSecondaryContainer = AmberContainer,
    tertiary = Color(0xFF83D5D0),
    background = DarkBg,
    onBackground = Color(0xFFE8EAED),
    surface = DarkSurface,
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFBFC7D5),
    outline = Color(0xFF3B475E),
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    background = ParchmentBg,
    onBackground = Color(0xFF1A1C1E),
    surface = SurfaceWhite,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF494D54),
    outline = OutlineSubtle,
)

@Composable
fun LybrariaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
