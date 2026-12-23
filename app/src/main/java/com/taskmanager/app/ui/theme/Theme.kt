package com.taskmanager.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class TaskStatusColors(
    val pending: Color,
    val completed: Color,
    val inactive: Color,
    val danger: Color
)

val LocalTaskStatusColors = staticCompositionLocalOf {
    TaskStatusColors(
        pending = StatusPendingLight,
        completed = StatusCompletedLight,
        inactive = StatusInactiveLight,
        danger = StatusDanger
    )
}

private val LightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = Color.White,
    primaryContainer = OrangeContainerLight,
    onPrimaryContainer = OnOrangeContainerLight,
    secondary = OrangePrimaryDark,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    error = StatusDanger,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = OrangePrimaryNight,
    onPrimary = Color(0xFF2B1206),
    primaryContainer = OrangeContainerDark,
    onPrimaryContainer = OnOrangeContainerDark,
    secondary = OrangePrimaryNight,
    onSecondary = Color(0xFF2B1206),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    error = StatusDangerDark,
    onError = Color(0xFF2E0B0B)
)

@Composable
fun TaskManagerTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        TaskStatusColors(
            pending = StatusPendingDark,
            completed = StatusCompletedDark,
            inactive = StatusInactiveDark,
            danger = StatusDangerDark
        )
    } else {
        TaskStatusColors(
            pending = StatusPendingLight,
            completed = StatusCompletedLight,
            inactive = StatusInactiveLight,
            danger = StatusDanger
        )
    }

    CompositionLocalProvider(LocalTaskStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TaskManagerTypography,
            content = content
        )
    }
}
