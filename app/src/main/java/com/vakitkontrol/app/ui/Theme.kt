package com.vakitkontrol.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.vakitkontrol.app.R
import com.vakitkontrol.app.data.Prefs

/** Seçilebilir yazı tipleri. Hepsi uygulamanın içinde (res/font), internet gerekmez. "bold" kalın başlıklar için. */
class FontOption(val id: String, val label: String?, val labelKey: String?, val family: FontFamily)

private fun fam(regular: Int, bold: Int = regular) = FontFamily(
    Font(regular, FontWeight.Normal), Font(regular, FontWeight.Medium),
    Font(bold, FontWeight.SemiBold), Font(bold, FontWeight.Bold),
)

val FontOptions: List<FontOption> = listOf(
    FontOption("basma", "UKIJ Basma", null, fam(R.font.ukij_basma, R.font.ukij_es_bold)),
    FontOption("es", "UKIJ Esliye", null, fam(R.font.ukij_es, R.font.ukij_es_bold)),
    FontOption("elipbe", "UKIJ Elipbe", null, fam(R.font.ukij_elipbe, R.font.ukij_es_bold)),
    FontOption("bom", "UKIJ Bom", null, fam(R.font.ukij_bom)),
    FontOption("chik", "UKIJ Chiwer Kesme", null, fam(R.font.ukij_chik)),
    FontOption("diy", "UKIJ Diwani Yantu", null, fam(R.font.ukij_diy)),
    FontOption("sys", null, "fontSys", FontFamily.Default),
)

fun fontFamilyOf(id: String): FontFamily = (FontOptions.firstOrNull { it.id == id } ?: FontOptions[0]).family

/** Hazır vurgu renkleri: (ton, doygunluk) */
val AccentPresets: List<Pair<Float, Float>> = listOf(
    187f to 0.75f, // turkuaz
    225f to 0.62f, // çivit
    340f to 0.68f, // gül
    142f to 0.50f, // yeşil
    24f to 0.82f,  // turuncu
    268f to 0.55f, // mor
    205f to 0.78f, // gök mavisi
    45f to 0.80f,  // altın
)

/** Sayaç çalışırken / alarmlarda kullanılan sıcak renk ve başarı rengi (tema renginden bağımsız). */
data class ExtraColors(val run: Color, val good: Color)

val LocalExtra = staticCompositionLocalOf { ExtraColors(Color(0xFFD9560F), Color(0xFF2F8A52)) }

private fun hsl(h: Float, s: Float, l: Float): Color = Color.hsl(((h % 360f) + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))

fun buildScheme(dark: Boolean, amoled: Boolean, h: Float, s: Float): ColorScheme {
    val run = if (dark) hsl(22f, 0.95f, 0.62f) else hsl(20f, 0.85f, 0.42f)
    return if (!dark) {
        lightColorScheme(
            primary = hsl(h, s, 0.32f), onPrimary = Color.White,
            primaryContainer = hsl(h, s * 0.65f, 0.89f), onPrimaryContainer = hsl(h, s, 0.14f),
            secondary = hsl(h, s * 0.5f, 0.38f), onSecondary = Color.White,
            secondaryContainer = hsl(h, s * 0.4f, 0.90f), onSecondaryContainer = hsl(h, s * 0.6f, 0.15f),
            tertiary = run, onTertiary = Color.White,
            background = hsl(h, 0.20f, 0.955f), onBackground = hsl(h, 0.30f, 0.12f),
            surface = hsl(h, 0.22f, 0.975f), onSurface = hsl(h, 0.30f, 0.12f),
            surfaceVariant = hsl(h, 0.18f, 0.90f), onSurfaceVariant = hsl(h, 0.14f, 0.36f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = hsl(h, 0.22f, 0.97f),
            surfaceContainer = hsl(h, 0.22f, 0.985f),
            surfaceContainerHigh = hsl(h, 0.20f, 0.92f),
            surfaceContainerHighest = hsl(h, 0.20f, 0.89f),
            outline = hsl(h, 0.10f, 0.50f), outlineVariant = hsl(h, 0.16f, 0.80f),
            error = Color(0xFFB3261E), onError = Color.White,
        )
    } else {
        darkColorScheme(
            primary = hsl(h, s, 0.70f), onPrimary = hsl(h, 0.5f, 0.10f),
            primaryContainer = hsl(h, s * 0.55f, 0.24f), onPrimaryContainer = hsl(h, 0.6f, 0.88f),
            secondary = hsl(h, s * 0.5f, 0.74f), onSecondary = hsl(h, 0.4f, 0.12f),
            secondaryContainer = hsl(h, s * 0.35f, 0.22f), onSecondaryContainer = hsl(h, 0.5f, 0.88f),
            tertiary = run, onTertiary = Color(0xFF2B1000),
            background = if (amoled) Color.Black else hsl(h, 0.25f, 0.07f), onBackground = hsl(h, 0.20f, 0.92f),
            surface = if (amoled) hsl(h, 0.15f, 0.04f) else hsl(h, 0.22f, 0.09f), onSurface = hsl(h, 0.20f, 0.92f),
            surfaceVariant = hsl(h, 0.20f, 0.20f), onSurfaceVariant = hsl(h, 0.14f, 0.74f),
            surfaceContainerLowest = if (amoled) Color.Black else hsl(h, 0.25f, 0.06f),
            surfaceContainerLow = if (amoled) hsl(h, 0.15f, 0.06f) else hsl(h, 0.22f, 0.10f),
            surfaceContainer = if (amoled) hsl(h, 0.15f, 0.08f) else hsl(h, 0.22f, 0.12f),
            surfaceContainerHigh = if (amoled) hsl(h, 0.15f, 0.12f) else hsl(h, 0.22f, 0.16f),
            surfaceContainerHighest = if (amoled) hsl(h, 0.15f, 0.16f) else hsl(h, 0.22f, 0.20f),
            outline = hsl(h, 0.10f, 0.50f), outlineVariant = hsl(h, 0.14f, 0.26f),
            error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
        )
    }
}

private fun typography(family: FontFamily, scale: Float): Typography {
    val d = Typography()
    fun TextStyle.f(): TextStyle = copy(
        fontFamily = family,
        fontSize = fontSize * scale,
        lineHeight = lineHeight * scale,
    )
    return Typography(
        displayLarge = d.displayLarge.f(), displayMedium = d.displayMedium.f(), displaySmall = d.displaySmall.f(),
        headlineLarge = d.headlineLarge.f(), headlineMedium = d.headlineMedium.f(), headlineSmall = d.headlineSmall.f(),
        titleLarge = d.titleLarge.f(), titleMedium = d.titleMedium.f(), titleSmall = d.titleSmall.f(),
        bodyLarge = d.bodyLarge.f(), bodyMedium = d.bodyMedium.f(), bodySmall = d.bodySmall.f(),
        labelLarge = d.labelLarge.f(), labelMedium = d.labelMedium.f(), labelSmall = d.labelSmall.f(),
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

fun isDark(p: Prefs, system: Boolean): Boolean = when (p.themeMode) {
    1 -> false
    2 -> true
    else -> system
}

@Composable
fun AppTheme(prefs: Prefs, content: @Composable () -> Unit) {
    val dark = isDark(prefs, isSystemInDarkTheme())
    val scheme = remember(dark, prefs.amoled, prefs.hue, prefs.sat) { buildScheme(dark, prefs.amoled, prefs.hue, prefs.sat) }
    val extra = remember(dark) {
        ExtraColors(run = if (dark) Color(0xFFFF8A4C) else Color(0xFFD9560F), good = if (dark) Color(0xFF6FD195) else Color(0xFF2F8A52))
    }
    val typo = remember(prefs.font, prefs.fontScale) { typography(fontFamilyOf(prefs.font), prefs.fontScale) }
    androidx.compose.runtime.CompositionLocalProvider(LocalExtra provides extra) {
        MaterialTheme(colorScheme = scheme, typography = typo, shapes = AppShapes, content = content)
    }
}
