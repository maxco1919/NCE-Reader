package com.xiaobu.nce.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val NceColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = CardWhite,
    primaryContainer = BrandBlueLight,
    onPrimaryContainer = BrandBlueDark,
    secondary = BrandAmber,
    onSecondary = CardWhite,
    secondaryContainer = BrandAmberLight,
    onSecondaryContainer = Color(0xFF6B3D00),
    tertiary = BrandGreen,
    tertiaryContainer = BrandGreenLight,
    onTertiaryContainer = Color(0xFF0B5C46),
    background = PageBg,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = SoftBg,
    onSurfaceVariant = InkSoft,
    outline = LineColor,
    outlineVariant = LineColor,
    error = ErrorRed,
    errorContainer = ErrorRedLight,
    onErrorContainer = ErrorRed
)

private val NceTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 15.sp)
)

@Composable
fun NceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NceColorScheme,
        typography = NceTypography,
        content = content
    )
}
