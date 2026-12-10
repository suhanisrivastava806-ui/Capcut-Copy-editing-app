package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class StudioPalette(
    val trackVideo: Color = TrackVideoColor,
    val trackPip: Color = TrackPipColor,
    val trackAudio: Color = TrackAudioColor,
    val trackSubtitle: Color = TrackSubtitleColor,
    val trackFx: Color = TrackFxColor,
    val keyframe: Color = KeyframeGold,
    val timelineBg: Color = StudioBg,
    val timelineLane: Color = StudioSurface
)

val LocalStudioPalette = staticCompositionLocalOf { StudioPalette() }

private val StudioDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnElectricCyan,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = Color(0xFFB2F5FF),
    secondary = CinemaAmber,
    onSecondary = Color(0xFF281900),
    secondaryContainer = CinemaAmberContainer,
    onSecondaryContainer = Color(0xFFFFDFA0),
    tertiary = NeonCoral,
    onTertiary = Color(0xFF3F0005),
    tertiaryContainer = NeonCoralContainer,
    onTertiaryContainer = Color(0xFFFFDAD6),
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHighest,
    outline = StudioOutline,
    outlineVariant = Color(0xFF1F2433)
)

private val StudioLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB3ECFF),
    onPrimaryContainer = Color(0xFF001F25),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDDA8),
    onSecondaryContainer = Color(0xFF271700),
    tertiary = LightTertiary,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = Color(0xFF10131C),
    surface = LightSurface,
    onSurface = Color(0xFF10131C),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF4B5568),
    outline = Color(0xFFD2DAE8)
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CutStudioTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> StudioDarkColorScheme
        else -> StudioLightColorScheme
    }

    val studioPalette = if (darkTheme) {
        StudioPalette(
            timelineBg = colorScheme.background,
            timelineLane = colorScheme.surface
        )
    } else {
        StudioPalette(
            timelineBg = Color(0xFF131722),
            timelineLane = Color(0xFF1C2232)
        )
    }

    CompositionLocalProvider(LocalStudioPalette provides studioPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudioTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}
