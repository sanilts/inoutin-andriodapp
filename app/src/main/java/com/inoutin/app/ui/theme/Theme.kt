package com.inoutin.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.inoutin.app.R

/* inoutin brand: Hibiscus #F0306E, Ink #0E1024, Plus Jakarta Sans */
object Brand {
    val Hibiscus = Color(0xFFF0306E)
    val HibiscusButton = Color(0xFFE0245E)
    val HibiscusDark = Color(0xFFB3134A)
    val HibiscusSoft = Color(0xFFFFF0F5)
    val Ink = Color(0xFF0E1024)
    val Muted = Color(0xFF6B6F88)
    val Line = Color(0xFFE7E8EF)
    val Surface = Color(0xFFFAFAFC)
    val Green = Color(0xFF1F9D57)
    val Amber = Color(0xFFE8A317)
    val Star = Color(0xFFF0306E)
}

val Jakarta = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold),
    Font(R.font.jakarta_bold, FontWeight.SemiBold),
    Font(R.font.jakarta_regular, FontWeight.Medium),
)

private fun t(size: Int, weight: FontWeight, line: Int, spacing: Double = 0.0) =
    TextStyle(fontFamily = Jakarta, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

private val Type = Typography(
    displaySmall = t(34, FontWeight.ExtraBold, 40, -0.8),
    headlineLarge = t(30, FontWeight.ExtraBold, 36, -0.6),
    headlineMedium = t(26, FontWeight.ExtraBold, 32, -0.5),
    headlineSmall = t(22, FontWeight.ExtraBold, 28, -0.3),
    titleLarge = t(20, FontWeight.Bold, 26, -0.2),
    titleMedium = t(17, FontWeight.Bold, 23),
    titleSmall = t(15, FontWeight.Bold, 20),
    bodyLarge = t(16, FontWeight.Normal, 25),
    bodyMedium = t(15, FontWeight.Normal, 22),
    bodySmall = t(13, FontWeight.Normal, 18),
    labelLarge = t(15, FontWeight.Bold, 20),
    labelMedium = t(13, FontWeight.Bold, 18),
    labelSmall = t(11, FontWeight.Bold, 14, 0.4),
)

private val Light = lightColorScheme(
    primary = Brand.HibiscusButton, onPrimary = Color.White, primaryContainer = Brand.HibiscusSoft, onPrimaryContainer = Brand.HibiscusDark,
    secondary = Brand.Ink, onSecondary = Color.White, secondaryContainer = Color(0xFFF1F2F7), onSecondaryContainer = Brand.Ink,
    background = Color.White, onBackground = Brand.Ink, surface = Color.White, onSurface = Brand.Ink,
    surfaceVariant = Color(0xFFF4F4F8), onSurfaceVariant = Brand.Muted, outline = Brand.Line, outlineVariant = Brand.Line,
    error = Color(0xFFB42318), surfaceContainer = Color(0xFFF7F7FA), surfaceContainerHigh = Color(0xFFF1F2F7), surfaceContainerLow = Color(0xFFFAFAFC),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFFF5C8D), onPrimary = Color.White, primaryContainer = Color(0xFF4A1027), onPrimaryContainer = Color(0xFFFFD9E3),
    secondary = Color(0xFFE6E7F2), onSecondary = Brand.Ink, background = Color(0xFF0E1024), onBackground = Color(0xFFECEDF5),
    surface = Color(0xFF141733), onSurface = Color(0xFFECEDF5), surfaceVariant = Color(0xFF1C2042), onSurfaceVariant = Color(0xFFA9ACC4),
    outline = Color(0xFF2C3058), outlineVariant = Color(0xFF2C3058), surfaceContainer = Color(0xFF181B3A), surfaceContainerHigh = Color(0xFF1F2347),
    surfaceContainerLow = Color(0xFF12142D),
)

/** Soft brand gradient behind page headers, dark-mode aware */
@Composable
fun headerColors(): List<Color> = if (isSystemInDarkTheme())
    listOf(Color(0xFF2B1433), Color(0xFF1B1A3F), Color(0xFF0E1024))
else listOf(Color(0xFFFFE9F0), Color(0xFFF3ECFF), Color(0xFFFFFFFF))

@Composable
fun InoutinTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = Type, content = content)
}
