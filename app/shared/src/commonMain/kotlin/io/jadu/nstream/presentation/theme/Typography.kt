package io.jadu.nstream.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import nstream.app.shared.generated.resources.Res
import nstream.app.shared.generated.resources.inter_regular
import nstream.app.shared.generated.resources.montserrat_regular
import org.jetbrains.compose.resources.Font

object NStreamFontFamilies {
    val Headline: FontFamily
        @Composable
        get() =
            FontFamily(
                Font(Res.font.montserrat_regular, weight = FontWeight.Normal),
                Font(Res.font.montserrat_regular, weight = FontWeight.SemiBold),
                Font(Res.font.montserrat_regular, weight = FontWeight.Bold),
                Font(Res.font.montserrat_regular, weight = FontWeight.ExtraBold),
            )

    val Body: FontFamily
        @Composable
        get() =
            FontFamily(
                Font(Res.font.inter_regular, weight = FontWeight.Normal),
                Font(Res.font.inter_regular, weight = FontWeight.Medium),
                Font(Res.font.inter_regular, weight = FontWeight.SemiBold),
                Font(Res.font.inter_regular, weight = FontWeight.Bold),
            )
}

@Composable
fun nStreamTypography(): Typography {
    val headlineFont = NStreamFontFamilies.Headline
    val bodyFont = NStreamFontFamilies.Body

    return Typography(
        displayLarge =
            TextStyle(
                fontFamily = headlineFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 48.sp,
                lineHeight = 56.sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = headlineFont,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = headlineFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = headlineFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = headlineFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                lineHeight = 28.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
    )
}
