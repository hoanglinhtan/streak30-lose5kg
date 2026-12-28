package com.streak30.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FlameOrange = Color(0xFFEA580C)
val FlameOrangeLight = Color(0xFFFB923C)
val FlameContainerLight = Color(0xFFFFEDD5)
val FlameContainerDark = Color(0xFF7C2D12)

val SuccessGreen = Color(0xFF16A34A)
val SuccessGreenLight = Color(0xFF4ADE80)
val AmberPartial = Color(0xFFD97706)
val MissedRed = Color(0xFFDC2626)

private val LightColors = lightColorScheme(
    primary = FlameOrange,
    onPrimary = Color.White,
    primaryContainer = FlameContainerLight,
    onPrimaryContainer = Color(0xFF431407),
    secondary = SuccessGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF14532D),
    background = Color(0xFFFFFBF7),
    onBackground = Color(0xFF1C1917),
    surface = Color.White,
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFF5F0EB),
    onSurfaceVariant = Color(0xFF57534E),
    outline = Color(0xFFD6D3D1),
    error = MissedRed
)

private val DarkColors = darkColorScheme(
    primary = FlameOrangeLight,
    onPrimary = Color(0xFF431407),
    primaryContainer = FlameContainerDark,
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = SuccessGreenLight,
    onSecondary = Color(0xFF052E16),
    secondaryContainer = Color(0xFF14532D),
    onSecondaryContainer = Color(0xFFDCFCE7),
    background = Color(0xFF12100E),
    onBackground = Color(0xFFFAFAF9),
    surface = Color(0xFF1C1917),
    onSurface = Color(0xFFFAFAF9),
    surfaceVariant = Color(0xFF292524),
    onSurfaceVariant = Color(0xFFA8A29E),
    outline = Color(0xFF44403C),
    error = Color(0xFFF87171)
)

@Composable
fun Streak30Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
