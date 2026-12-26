package com.bermuda.app.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bermuda.app.core.model.FontChoice
import com.bermuda.app.core.model.ThemeMode

val VoidBlack = Color(0xFF090D10)
val DeepForest = Color(0xFF0F1B1D)
val OceanNight = Color(0xFF102029)
val CalmSlate = Color(0xFF1C2930)
val SoftMist = Color(0xFFEAF2F0)
val MutedFog = Color(0xFF9FB0B4)

val LightCanvas = Color(0xFFF2F6F5)
val LightSurface = Color(0xFFFFFFFF)
val LightInk = Color(0xFF122124)

fun fontFamilyFor(choice: FontChoice): FontFamily = when (choice) {
    FontChoice.SANS -> FontFamily.SansSerif
    FontChoice.SERIF -> FontFamily.Serif
    FontChoice.MONOSPACE -> FontFamily.Monospace
    FontChoice.CURSIVE -> FontFamily.Cursive
}

private fun buildTypography(fontFamily: FontFamily): Typography = Typography(
    displayLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Light, fontSize = 56.sp, lineHeight = 64.sp),
    headlineLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
)

@Composable
fun BermudaTheme(
    themeMode: ThemeMode,
    accentColorHex: Long,
    fontChoice: FontChoice,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accent = Color(accentColorHex)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF071210),
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = SoftMist,
            secondary = Color(0xFF5FA8B8),
            onSecondary = VoidBlack,
            background = VoidBlack,
            onBackground = SoftMist,
            surface = DeepForest,
            onSurface = SoftMist,
            surfaceVariant = CalmSlate,
            onSurfaceVariant = MutedFog,
            outline = Color(0xFF2B3F46),
            error = Color(0xFFE57373)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.16f),
            onPrimaryContainer = LightInk,
            secondary = Color(0xFF2A6F82),
            onSecondary = Color.White,
            background = LightCanvas,
            onBackground = LightInk,
            surface = LightSurface,
            onSurface = LightInk,
            surfaceVariant = Color(0xFFE3ECEA),
            onSurfaceVariant = Color(0xFF4F666B),
            outline = Color(0xFFC2D2CF),
            error = Color(0xFFB71C1C)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildTypography(fontFamilyFor(fontChoice)),
        content = content
    )
}
