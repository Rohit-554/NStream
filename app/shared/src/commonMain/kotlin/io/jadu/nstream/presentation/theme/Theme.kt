package io.jadu.nstream.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

@Composable
fun NStreamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) NStreamDarkColorScheme else NStreamDarkColorScheme

    CompositionLocalProvider(LocalNStreamSpacings provides NStreamSpacings()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = nStreamTypography(),
            shapes = NStreamShapes,
            content = content,
        )
    }
}

object NStreamTheme {
    val spacings: NStreamSpacings
        @Composable
        @ReadOnlyComposable
        get() = LocalNStreamSpacings.current
}

private val NStreamShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(16.dp),
    )
