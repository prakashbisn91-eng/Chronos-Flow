package com.chronosflow.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.chronosflow.app.model.AccentStyle

val DarkBg = Color(0xFF090D1A)
val DarkSurface = Color(0xFF12182B)
val DarkSurfaceVariant = Color(0xFF1B233D)

val LightBg = Color(0xFFF5F7FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9EEF8)

val EmeraldOk = Color(0xFF10B981)
val AmberWarn = Color(0xFFF59E0B)
val RoseHigh = Color(0xFFF43F5E)

fun accentPrimaryColor(accent: AccentStyle): Color = when (accent) {
    AccentStyle.COSMIC -> Color(0xFF6366F1)
    AccentStyle.EMERALD -> Color(0xFF10B981)
    AccentStyle.AMBER -> Color(0xFFF59E0B)
    AccentStyle.ROSE -> Color(0xFFF43F5E)
}

fun accentSecondaryColor(accent: AccentStyle): Color = when (accent) {
    AccentStyle.COSMIC -> Color(0xFF8B5CF6)
    AccentStyle.EMERALD -> Color(0xFF06B6D4)
    AccentStyle.AMBER -> Color(0xFFEF4444)
    AccentStyle.ROSE -> Color(0xFFA855F7)
}

@Composable
fun ChronosFlowTheme(
    darkTheme: Boolean,
    accent: AccentStyle,
    content: @Composable () -> Unit
) {
    val primary = accentPrimaryColor(accent)
    val secondary = accentSecondaryColor(accent)

    val colors = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = Color.White,
            background = DarkBg,
            onBackground = Color(0xFFF1F5F9),
            surface = DarkSurface,
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = Color(0xFF94A3B8)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = Color.White,
            background = LightBg,
            onBackground = Color(0xFF0F172A),
            surface = LightSurface,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = Color(0xFF475569)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
