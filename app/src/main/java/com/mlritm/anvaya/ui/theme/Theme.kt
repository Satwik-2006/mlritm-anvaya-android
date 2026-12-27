package com.mlritm.anvaya.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MlrPrimary = Color(0xFF0757B8)
val MlrPrimaryDark = Color(0xFF063B82)
val MlrPrimaryDeep = Color(0xFF062E6F)
val MlrBlue = Color(0xFF0D6EFD)
val MlrSky = Color(0xFFEAF4FF)
val MlrRed = Color(0xFFDC3545)
val MlrGreen = Color(0xFF0F9D68)
val MlrGold = Color(0xFFF5B301)
val MlrInk = Color(0xFF10233F)
val MlrMuted = Color(0xFF667085)
val MlrBorder = Color(0xFFE7EDF5)
val MlrBg = Color(0xFFEEF3FA)
val MlrCardBg = Color(0xFFFFFFFF)
val MlrInputBg = Color(0xFFF6FAFF)
val MlrInputBorder = Color(0xFFCBDBE9)
val MlrAlertBg = Color(0xFFFFF1F0)
val MlrAlertBorder = Color(0xFFF3BDBA)
val MlrAlertText = Color(0xFF8B2420)
val MlrFooterDark = Color(0xFF212529)

private val AnvayaColorScheme = lightColorScheme(
    primary = MlrPrimary,
    onPrimary = Color.White,
    primaryContainer = MlrSky,
    onPrimaryContainer = MlrPrimaryDeep,
    secondary = MlrGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAF7F2),
    onSecondaryContainer = Color(0xFF0D5F43),
    tertiary = MlrRed,
    onTertiary = Color.White,
    background = MlrBg,
    onBackground = MlrInk,
    surface = MlrCardBg,
    onSurface = MlrInk,
    surfaceVariant = Color(0xFFF2F6FC),
    onSurfaceVariant = MlrMuted,
    outline = MlrBorder,
    error = MlrRed,
    onError = Color.White
)

private val AnvayaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = MlrInk
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = MlrInk
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = MlrInk
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = MlrInk
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = MlrInk
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = MlrMuted
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun AnvayaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AnvayaColorScheme,
        typography = AnvayaTypography,
        content = content
    )
}
