package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// CompositionLocal to track dark mode system-wide
val LocalDarkModeEnabled = staticCompositionLocalOf { false }

@Composable
fun animateColorScheme(targetColorScheme: ColorScheme): ColorScheme {
    val duration = 500 // 500ms smooth fade transition
    val primary = animateColorAsState(targetColorScheme.primary, animationSpec = tween(duration), label = "primary")
    val onPrimary = animateColorAsState(targetColorScheme.onPrimary, animationSpec = tween(duration), label = "onPrimary")
    val primaryContainer = animateColorAsState(targetColorScheme.primaryContainer, animationSpec = tween(duration), label = "primaryContainer")
    val onPrimaryContainer = animateColorAsState(targetColorScheme.onPrimaryContainer, animationSpec = tween(duration), label = "onPrimaryContainer")
    val secondary = animateColorAsState(targetColorScheme.secondary, animationSpec = tween(duration), label = "secondary")
    val onSecondary = animateColorAsState(targetColorScheme.onSecondary, animationSpec = tween(duration), label = "onSecondary")
    val secondaryContainer = animateColorAsState(targetColorScheme.secondaryContainer, animationSpec = tween(duration), label = "secondaryContainer")
    val onSecondaryContainer = animateColorAsState(targetColorScheme.onSecondaryContainer, animationSpec = tween(duration), label = "onSecondaryContainer")
    val tertiary = animateColorAsState(targetColorScheme.tertiary, animationSpec = tween(duration), label = "tertiary")
    val onTertiary = animateColorAsState(targetColorScheme.onTertiary, animationSpec = tween(duration), label = "onTertiary")
    val tertiaryContainer = animateColorAsState(targetColorScheme.tertiaryContainer, animationSpec = tween(duration), label = "tertiaryContainer")
    val onTertiaryContainer = animateColorAsState(targetColorScheme.onTertiaryContainer, animationSpec = tween(duration), label = "onTertiaryContainer")
    val background = animateColorAsState(targetColorScheme.background, animationSpec = tween(duration), label = "background")
    val onBackground = animateColorAsState(targetColorScheme.onBackground, animationSpec = tween(duration), label = "onBackground")
    val surface = animateColorAsState(targetColorScheme.surface, animationSpec = tween(duration), label = "surface")
    val onSurface = animateColorAsState(targetColorScheme.onSurface, animationSpec = tween(duration), label = "onSurface")
    val surfaceVariant = animateColorAsState(targetColorScheme.surfaceVariant, animationSpec = tween(duration), label = "surfaceVariant")
    val onSurfaceVariant = animateColorAsState(targetColorScheme.onSurfaceVariant, animationSpec = tween(duration), label = "onSurfaceVariant")
    val error = animateColorAsState(targetColorScheme.error, animationSpec = tween(duration), label = "error")
    val onError = animateColorAsState(targetColorScheme.onError, animationSpec = tween(duration), label = "onError")
    val errorContainer = animateColorAsState(targetColorScheme.errorContainer, animationSpec = tween(duration), label = "errorContainer")
    val onErrorContainer = animateColorAsState(targetColorScheme.onErrorContainer, animationSpec = tween(duration), label = "onErrorContainer")
    val outline = animateColorAsState(targetColorScheme.outline, animationSpec = tween(duration), label = "outline")
    val outlineVariant = animateColorAsState(targetColorScheme.outlineVariant, animationSpec = tween(duration), label = "outlineVariant")
    val scrim = animateColorAsState(targetColorScheme.scrim, animationSpec = tween(duration), label = "scrim")

    return targetColorScheme.copy(
        primary = primary.value,
        onPrimary = onPrimary.value,
        primaryContainer = primaryContainer.value,
        onPrimaryContainer = onPrimaryContainer.value,
        secondary = secondary.value,
        onSecondary = onSecondary.value,
        secondaryContainer = secondaryContainer.value,
        onSecondaryContainer = onSecondaryContainer.value,
        tertiary = tertiary.value,
        onTertiary = onTertiary.value,
        tertiaryContainer = tertiaryContainer.value,
        onTertiaryContainer = onTertiaryContainer.value,
        background = background.value,
        onBackground = onBackground.value,
        surface = surface.value,
        onSurface = onSurface.value,
        surfaceVariant = surfaceVariant.value,
        onSurfaceVariant = onSurfaceVariant.value,
        error = error.value,
        onError = onError.value,
        errorContainer = errorContainer.value,
        onErrorContainer = onErrorContainer.value,
        outline = outline.value,
        outlineVariant = outlineVariant.value,
        scrim = scrim.value
    )
}

private val LightColorScheme = lightColorScheme(
    primary = PrimarySageGreen,
    onPrimary = OnPrimarySage,
    primaryContainer = PrimaryContainerSage,
    onPrimaryContainer = OnPrimaryContainerSage,
    secondary = SecondaryTerracotta,
    onSecondary = OnSecondaryTerracotta,
    secondaryContainer = SecondaryContainerTerracotta,
    onSecondaryContainer = OnSecondaryContainerTerracotta,
    tertiary = AccentAmber,
    onTertiary = OnPrimarySage,
    tertiaryContainer = AccentContainerAmber,
    onTertiaryContainer = AccentAmber,
    background = BackgroundCream,
    onBackground = OnBackgroundDark,
    surface = SurfaceWhite,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = OnSurfaceVariantMuted,
    error = EmergencyRed,
    onError = OnEmergencyRed,
    errorContainer = EmergencyContainer,
    onErrorContainer = OnEmergencyContainer,
    outline = Outline,
    outlineVariant = OutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDarkSage,
    onPrimary = OnPrimarySage,
    primaryContainer = PrimaryContainerDarkSage,
    onPrimaryContainer = OnPrimaryContainerDarkSage,
    secondary = SecondaryDarkTerracotta,
    onSecondary = OnSecondaryTerracotta,
    secondaryContainer = SecondaryContainerDarkTerracotta,
    onSecondaryContainer = OnSecondaryContainerDarkTerracotta,
    tertiary = Color(0xFFE9B862),
    onTertiary = Color(0xFF3E2D00),
    tertiaryContainer = Color(0xFF523E16),
    onTertiaryContainer = Color(0xFFFFDF9E),
    background = BackgroundDarkSage,
    onBackground = OnBackgroundDarkSage,
    surface = SurfaceDarkSage,
    onSurface = OnSurfaceDarkSage,
    surfaceVariant = SurfaceContainerLowDarkSage,
    onSurfaceVariant = OnSurfaceVariantDarkSage,
    error = EmergencyRed,
    onError = OnEmergencyRed,
    errorContainer = EmergencyContainerDarkSage,
    onErrorContainer = OnEmergencyContainerDarkSage,
    outline = OutlineDarkSage,
    outlineVariant = OutlineVariantDarkSage
)

@Composable
fun SystemStatusBarConfig(darkIcons: Boolean) {
    val isDarkTheme = LocalDarkModeEnabled.current
    val actualDarkIcons = if (isDarkTheme) false else darkIcons

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = actualDarkIcons
            }
        }
    }
}

/**
 * A helper function to dynamically set the status bar icon colors (light vs dark)
 * based on the current theme state so that the time and battery indicators are always visible.
 *
 * If [useDarkIcons] is true, it will request dark icons on light backgrounds,
 * but will automatically adapt to light icons (darkIcons = false) if system-wide
 * dark mode is enabled.
 */
@Composable
fun DynamicStatusBarIcons(useDarkIcons: Boolean = !LocalDarkModeEnabled.current) {
    SystemStatusBarConfig(darkIcons = useDarkIcons)
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val targetColorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val colorScheme = animateColorScheme(targetColorScheme)

    CompositionLocalProvider(LocalDarkModeEnabled provides darkTheme) {
        SystemStatusBarConfig(darkIcons = !darkTheme)

        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
