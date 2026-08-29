package io.jadu.nstream.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NStreamSpacings(
    val unit: Dp = 4.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 32.dp,
    val gutter: Dp = 12.dp,
    val marginMobile: Dp = 16.dp,
    val marginTablet: Dp = 32.dp,
    val bottomSafeArea: Dp = 44.dp,
    val modalPadding: Dp = 24.dp,
)

val LocalNStreamSpacings =
    staticCompositionLocalOf {
        NStreamSpacings()
    }
