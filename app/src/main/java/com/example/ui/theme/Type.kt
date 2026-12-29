package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

private val EnglishFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

private val UrduNastaliqFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold),
    Font(R.font.noto_nastaliq_urdu, FontWeight.ExtraBold)
)

fun madadTypography(isUrdu: Boolean): Typography {
    val activeFamily = if (isUrdu) UrduNastaliqFontFamily else EnglishFontFamily
    fun ls(enSp: Float) = if (isUrdu) 0.sp else enSp.sp
    return Typography(
        displayLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isUrdu) 44.sp else 57.sp,
            lineHeight = if (isUrdu) 68.sp else 64.sp,
            letterSpacing = ls(-0.25f)
        ),
        displayMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isUrdu) 36.sp else 45.sp,
            lineHeight = if (isUrdu) 56.sp else 52.sp,
            letterSpacing = 0.sp
        ),
        displaySmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isUrdu) 30.sp else 36.sp,
            lineHeight = if (isUrdu) 48.sp else 44.sp,
            letterSpacing = 0.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isUrdu) 26.sp else 32.sp,
            lineHeight = if (isUrdu) 46.sp else 40.sp,
            letterSpacing = ls(-0.4f)
        ),
        headlineMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isUrdu) 22.sp else 26.sp,
            lineHeight = if (isUrdu) 40.sp else 33.sp,
            letterSpacing = ls(-0.3f)
        ),
        headlineSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 19.sp else 22.sp,
            lineHeight = if (isUrdu) 35.sp else 29.sp,
            letterSpacing = ls(-0.2f)
        ),
        titleLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 18.sp else 21.sp,
            lineHeight = if (isUrdu) 33.sp else 28.sp,
            letterSpacing = ls(-0.2f)
        ),
        titleMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 16.sp else 17.sp,
            lineHeight = if (isUrdu) 30.sp else 24.sp,
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 14.5.sp else 15.sp,
            lineHeight = if (isUrdu) 26.sp else 21.sp,
            letterSpacing = 0.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 15.sp else 16.sp,
            lineHeight = if (isUrdu) 30.sp else 24.sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 14.sp else 15.sp,
            lineHeight = if (isUrdu) 27.sp else 22.sp,
            letterSpacing = 0.sp
        ),
        bodySmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 13.sp else 13.5.sp,
            lineHeight = if (isUrdu) 24.sp else 19.sp,
            letterSpacing = 0.sp
        ),
        labelLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 14.sp else 15.sp,
            lineHeight = if (isUrdu) 25.sp else 21.sp,
            letterSpacing = 0.sp
        ),
        labelMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 13.sp else 13.5.sp,
            lineHeight = if (isUrdu) 22.sp else 18.sp,
            letterSpacing = 0.sp
        ),
        labelSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = if (isUrdu) 20.sp else 16.sp,
            letterSpacing = 0.sp
        )
    )
}
