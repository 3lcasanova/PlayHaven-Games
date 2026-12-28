package com.casanova.playhaven.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CasaBg = Color(0xFF06070A)
val CasaSurface = Color(0xFF11131A)
val CasaCard = Color(0xFF181B25)
val CasaBorder = Color(0xFF282D3E)
val CasaAccent = Color(0xFF7C5CFF)
val CasaMint = Color(0xFF2CE5B5)
val CasaAmber = Color(0xFFFFB84D)
val CasaRose = Color(0xFFFF5C8A)
val CasaText = Color(0xFFF5F7FF)
val CasaMuted = Color(0xFF9AA3B8)

private val PlayHavenColorScheme = darkColorScheme(
    primary = CasaAccent,
    onPrimary = Color.White,
    secondary = CasaMint,
    onSecondary = Color(0xFF061611),
    tertiary = CasaAmber,
    background = CasaBg,
    onBackground = CasaText,
    surface = CasaSurface,
    onSurface = CasaText,
    surfaceVariant = CasaCard,
    onSurfaceVariant = CasaMuted,
    outline = CasaBorder
)

@Composable
fun PlayHavenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlayHavenColorScheme,
        content = content
    )
}
