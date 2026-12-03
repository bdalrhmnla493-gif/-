package com.rafiq.quran.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class QuranPalette(
    val bg: Color,
    val bgDeep: Color,
    val card: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val gold: Color,
    val goldBright: Color,
    val green: Color,
    val onGreen: Color,
    val chip: Color,
    val dark: Boolean
)

private val LightPalette = QuranPalette(
    bg = Color(0xFFF4EBD7), bgDeep = Color(0xFFE6D6B4),
    card = Color(0xFFFCF6E8), border = Color(0xFFD6BF92),
    text = Color(0xFF2B2118), muted = Color(0xFF6A5844),
    gold = Color(0xFF8C6A27), goldBright = Color(0xFFB58A3C),
    green = Color(0xFF3A2B1E), onGreen = Color(0xFFFCF6E8),
    chip = Color(0xFFF1E3C4), dark = false
)

private val DarkPalette = QuranPalette(
    bg = Color(0xFF1A1511), bgDeep = Color(0xFF120E0B),
    card = Color(0xFF27201A), border = Color(0xFF4B3B28),
    text = Color(0xFFF1E6D0), muted = Color(0xFFB8A88E),
    gold = Color(0xFFD4AC5A), goldBright = Color(0xFFE3BE6E),
    green = Color(0xFFE3C58A), onGreen = Color(0xFF1A1511),
    chip = Color(0xFF322920), dark = true
)

/** يتبع مظهر التطبيق الفعلي (من «المزيد») وليس مظهر الهاتف. */
@Composable
fun quranPalette(): QuranPalette =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) DarkPalette else LightPalette

/**
 * يغلّف شاشات قسم القرآن فقط (لا يغلّف القارئ). يعيد تعريف ألوان Material داخله
 * فتتبع الشاشات التي تقرأ MaterialTheme.colorScheme الهوية الجديدة.
 */
@Composable
fun QuranTheme(content: @Composable () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) darkColorScheme(
        primary = p.gold, onPrimary = p.bg,
        primaryContainer = p.chip, onPrimaryContainer = p.text,
        secondary = p.goldBright, onSecondary = p.bg,
        background = p.bg, onBackground = p.text,
        surface = p.card, onSurface = p.text,
        surfaceVariant = p.chip, onSurfaceVariant = p.muted,
        outline = p.border, outlineVariant = p.border
    ) else lightColorScheme(
        primary = p.green, onPrimary = p.onGreen,
        primaryContainer = p.chip, onPrimaryContainer = p.text,
        secondary = p.goldBright, onSecondary = p.text,
        background = p.bg, onBackground = p.text,
        surface = p.card, onSurface = p.text,
        surfaceVariant = p.chip, onSurfaceVariant = p.muted,
        outline = p.border, outlineVariant = p.border
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}
