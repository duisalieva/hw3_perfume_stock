package com.example.perfumestockmanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ColorTokens.primaryDark,
    secondary = AntiqueGold,
    tertiary = Sage,
    background = DarkSurface,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = Espresso,
    onBackground = CreamText,
    onSurface = CreamText
)

private val LightColorScheme = lightColorScheme(
    primary = Wine,
    secondary = AntiqueGold,
    tertiary = Sage,
    background = Ivory,
    surface = Ivory,
    surfaceVariant = WarmSurface,
    onPrimary = Ivory,
    onBackground = Espresso,
    onSurface = Espresso
)

private object ColorTokens {
    val primaryDark = WineLight
}

@Composable
fun PerfumeStockManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
