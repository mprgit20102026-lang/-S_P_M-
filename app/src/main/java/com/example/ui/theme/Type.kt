package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

fun buildAppTypography(
    isArabic: Boolean,
    scaleMultiplier: Float = 1f
): Typography {
    val bodyFamily = if (isArabic) CairoFontFamily else SpaceGroteskFontFamily
    val displayFamily = if (isArabic) CairoFontFamily else SpaceGroteskFontFamily
    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (36 * scaleMultiplier).sp,
            lineHeight = (44 * scaleMultiplier).sp,
            letterSpacing = if (isArabic) 0.sp else (-0.5).sp
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (28 * scaleMultiplier).sp,
            lineHeight = (36 * scaleMultiplier).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24 * scaleMultiplier).sp,
            lineHeight = (32 * scaleMultiplier).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20 * scaleMultiplier).sp,
            lineHeight = (28 * scaleMultiplier).sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * scaleMultiplier).sp,
            lineHeight = (26 * scaleMultiplier).sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16 * scaleMultiplier).sp,
            lineHeight = (22 * scaleMultiplier).sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * scaleMultiplier).sp,
            lineHeight = (20 * scaleMultiplier).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16 * scaleMultiplier).sp,
            lineHeight = (24 * scaleMultiplier).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * scaleMultiplier).sp,
            lineHeight = (21 * scaleMultiplier).sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * scaleMultiplier).sp,
            lineHeight = (18 * scaleMultiplier).sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14 * scaleMultiplier).sp,
            lineHeight = (20 * scaleMultiplier).sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12 * scaleMultiplier).sp,
            lineHeight = (16 * scaleMultiplier).sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11 * scaleMultiplier).sp,
            lineHeight = (14 * scaleMultiplier).sp
        )
    )
}
