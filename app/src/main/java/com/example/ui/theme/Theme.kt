package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ShowroomColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianOnGold,
    primaryContainer = ChampagneGoldMuted,
    onPrimaryContainer = WarmIvory,
    secondary = TerracottaAccent,
    onSecondary = WarmIvory,
    secondaryContainer = ObsidianSurfaceHighest,
    onSecondaryContainer = WarmIvory,
    tertiary = SageEmerald,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = WarmIvory,
    surface = ObsidianSurface,
    onSurface = WarmIvory,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = StoneGray,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianHairline,
    outlineVariant = MutedSlate,
    error = CrimsonError,
    onError = ObsidianBg
)

private val ShowroomShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TileAtelierTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = ShowroomColorScheme,
        typography = TileAtelierTypography,
        shapes = ShowroomShapes,
        content = content
    )
}
