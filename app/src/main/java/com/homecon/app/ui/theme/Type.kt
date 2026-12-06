package com.homecon.app.ui.theme

import android.annotation.SuppressLint
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@SuppressLint("DiscouragedApi")
@Composable
fun rememberAmericanaBtFontFamily(): FontFamily {
    val context = LocalContext.current
    // Usa res/font/americana_bt.ttf(.otf) si existe; Serif como respaldo seguro.
    return remember(context) {
        val fontResId = context.resources.getIdentifier(
            "americana_bt",
            "font",
            context.packageName,
        )
        if (fontResId != 0) FontFamily(Font(fontResId)) else FontFamily.Serif
    }
}

fun topBarBrandTextStyle(
    fontFamily: FontFamily,
    isPrimaryBrandTitle: Boolean = true,
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = if (isPrimaryBrandTitle) 30.sp else 22.sp,
    lineHeight = if (isPrimaryBrandTitle) 34.sp else 26.sp,
    letterSpacing = 0.8.sp,
    shadow = Shadow(
        color = Color(0xB3000000),
        offset = Offset(2f, 3f),
        blurRadius = 5f,
    ),
)

val HomEconTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)
