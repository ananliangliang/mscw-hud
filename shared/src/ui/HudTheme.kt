package io.github.ananliangliang.mscwhud.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val darkColorScheme = darkColorScheme(
    surface = Color(0xFF141519),
    surfaceContainer = Color(0xFF1A1D24),
    surfaceContainerHigh = Color(0xFF2B2E35),
    outlineVariant = Color(0xFF434A56),
)

private val lightColorScheme = lightColorScheme(
    surface = Color(0xFFF4F6FA),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFE8EDF5),
    outlineVariant = Color(0xFFCDD5E2),
    onSurface = Color(0xFF1A2130),
    onSurfaceVariant = Color(0xFF4A5568),
)

internal data class HudColors(
    val progressTrack: Color,
    val hp: Color,
    val mp: Color,
    val exp: Color,
    val levelBackground: Color,
    val onLevelBackground: Color,
    val live: Color,
)

private val darkHudColors = HudColors(
    progressTrack = Color(0xFF323641),
    hp = Color(0xFFF07C73),
    mp = Color(0xFF599DFF),
    exp = Color(0xFF36D888),
    levelBackground = Color(0xFF382D21),
    onLevelBackground = Color(0xFFFFCB88),
    live = Color(0xFFFF6372),
)

private val lightHudColors = HudColors(
    progressTrack = Color(0xFFE1E6EE),
    hp = Color(0xFFBC423B),
    mp = Color(0xFF2766BC),
    exp = Color(0xFF188151),
    levelBackground = Color(0xFFFFECD4),
    onLevelBackground = Color(0xFF744512),
    live = Color(0xFFAE2945),
)

internal val LocalHudColors = staticCompositionLocalOf { darkHudColors }

@Composable
internal fun HudTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colorScheme = if (dark) darkColorScheme else lightColorScheme
    val hudColors = if (dark) darkHudColors else lightHudColors

    CompositionLocalProvider(LocalHudColors provides hudColors) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
