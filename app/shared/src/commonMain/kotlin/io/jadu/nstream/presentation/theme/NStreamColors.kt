package io.jadu.nstream.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

object NStreamColors {
    val DeepBlack = Color(0xFF050505)
    val Background = Color(0xFF131313)
    val SurfaceLowest = Color(0xFF0E0E0E)
    val SurfaceLow = Color(0xFF1C1B1B)
    val Surface = Color(0xFF201F1F)
    val SurfaceHigh = Color(0xFF2A2A2A)
    val SurfaceHighest = Color(0xFF353534)

    val ActionRed = Color(0xFFE50914)
    val ActionRedPressed = Color(0xFFC0000C)
    val PrimarySoft = Color(0xFFFFB4AA)

    val TextPrimary = Color(0xFFE5E2E1)
    val TextSecondary = Color(0xFFC8C6C6)
    val TextMuted = Color(0xFFB3B3B3)

    val Outline = Color(0xFFAF8782)
    val OutlineSubtle = Color(0xFF5E3F3B)

    val Error = Color(0xFFFFB4AB)
    val ErrorContainer = Color(0xFF93000A)
}

val NStreamDarkColorScheme =
    darkColorScheme(
        primary = NStreamColors.ActionRed,
        onPrimary = Color.White,
        primaryContainer = NStreamColors.ActionRed,
        onPrimaryContainer = Color.White,
        inversePrimary = NStreamColors.ActionRedPressed,
        secondary = NStreamColors.TextSecondary,
        onSecondary = Color(0xFF303030),
        secondaryContainer = Color(0xFF474747),
        onSecondaryContainer = NStreamColors.TextMuted,
        tertiary = Color(0xFFC7C6C6),
        onTertiary = Color(0xFF2F3131),
        tertiaryContainer = Color(0xFF717272),
        onTertiaryContainer = Color(0xFFF9F8F8),
        background = NStreamColors.Background,
        onBackground = NStreamColors.TextPrimary,
        surface = NStreamColors.Background,
        onSurface = NStreamColors.TextPrimary,
        surfaceVariant = NStreamColors.SurfaceHighest,
        onSurfaceVariant = Color(0xFFE9BCB6),
        surfaceContainerLowest = NStreamColors.SurfaceLowest,
        surfaceContainerLow = NStreamColors.SurfaceLow,
        surfaceContainer = NStreamColors.Surface,
        surfaceContainerHigh = NStreamColors.SurfaceHigh,
        surfaceContainerHighest = NStreamColors.SurfaceHighest,
        outline = NStreamColors.Outline,
        outlineVariant = NStreamColors.OutlineSubtle,
        error = NStreamColors.Error,
        onError = Color(0xFF690005),
        errorContainer = NStreamColors.ErrorContainer,
        onErrorContainer = Color(0xFFFFDAD6),
        inverseSurface = NStreamColors.TextPrimary,
        inverseOnSurface = Color(0xFF313030),
        surfaceTint = NStreamColors.PrimarySoft,
    )
