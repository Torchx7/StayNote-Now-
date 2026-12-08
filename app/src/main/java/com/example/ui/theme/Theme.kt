package com.example.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.R
import com.example.model.AppearanceSettings

@Immutable
data class StarNotePalette(
    val themeId: String,
    val primary: Color,
    val background: Color,
    val surface: Color,
    val text: Color,
    val useStrayKidsWallpaper: Boolean,
    val wallpaperOverlayAlpha: Float,
    val cardOpacity: Float,
    val isDarkSurface: Boolean
)

val LocalStarNotePalette = staticCompositionLocalOf {
    StarNotePalette(
        themeId = "stray_kids",
        primary = Color(0xFF2563EB),
        background = Color(0xFF0F172A),
        surface = Color(0xFFFAF8FF),
        text = Color(0xFF0F172A),
        useStrayKidsWallpaper = true,
        wallpaperOverlayAlpha = 0.28f,
        cardOpacity = 0.88f,
        isDarkSurface = false
    )
}

private val StarNoteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun StarNoteTheme(
    appearance: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    val primary = appearance.primaryColorArgb.toComposeColor()
    val background = appearance.backgroundColorArgb.toComposeColor()
    val baseSurface = appearance.surfaceColorArgb.toComposeColor()
    val text = appearance.textColorArgb.toComposeColor()
    val isDarkSurface = baseSurface.isDark()
    val onPrimary = if (primary.isDark()) Color.White else Color(0xFF0F172A)
    val surfaceWithOpacity = baseSurface.copy(alpha = appearance.cardOpacity.toFloat().coerceIn(0.3f, 1f))
    val secondary = CoralRoseAccent

    val colorScheme = if (isDarkSurface) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.24f),
            onPrimaryContainer = Color.White,
            secondary = secondary,
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = secondary.copy(alpha = 0.22f),
            onSecondaryContainer = Color.White,
            background = background,
            onBackground = Color.White,
            surface = surfaceWithOpacity,
            onSurface = text,
            surfaceVariant = baseSurface.copy(alpha = 0.85f),
            onSurfaceVariant = text.copy(alpha = 0.78f),
            outline = text.copy(alpha = 0.22f)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.16f),
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = secondary.copy(alpha = 0.16f),
            onSecondaryContainer = Color(0xFF881337),
            background = background,
            onBackground = if (appearance.useStrayKidsWallpaper) Color.White else text,
            surface = surfaceWithOpacity,
            onSurface = text,
            surfaceVariant = baseSurface.copy(alpha = 0.78f),
            onSurfaceVariant = text.copy(alpha = 0.72f),
            outline = text.copy(alpha = 0.18f)
        )
    }

    val palette = StarNotePalette(
        themeId = appearance.themeId,
        primary = primary,
        background = background,
        surface = surfaceWithOpacity,
        text = text,
        useStrayKidsWallpaper = appearance.useStrayKidsWallpaper,
        wallpaperOverlayAlpha = appearance.wallpaperOverlayAlpha.toFloat().coerceIn(0f, 1f),
        cardOpacity = appearance.cardOpacity.toFloat().coerceIn(0.3f, 1f),
        isDarkSurface = isDarkSurface
    )

    CompositionLocalProvider(LocalStarNotePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typographyForFont(appearance.fontKey),
            shapes = StarNoteShapes,
            content = content
        )
    }
}

@Composable
fun StarNoteBackgroundBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalStarNotePalette.current
    Box(modifier = modifier.fillMaxSize()) {
        if (palette.useStrayKidsWallpaper) {
            Image(
                painter = painterResource(id = R.drawable.bg_theme_stray_kids),
                contentDescription = stringResource(R.string.stray_kids_wallpaper_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.background.copy(alpha = (palette.wallpaperOverlayAlpha + 0.18f).coerceIn(0.1f, 0.92f)),
                                palette.background.copy(alpha = palette.wallpaperOverlayAlpha.coerceIn(0.05f, 0.88f)),
                                palette.background.copy(alpha = (palette.wallpaperOverlayAlpha + 0.22f).coerceIn(0.15f, 0.94f))
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.background,
                                palette.background.copy(alpha = 0.96f),
                                palette.primary.copy(alpha = 0.14f)
                            )
                        )
                    )
            )
        }
        content()
    }
}
