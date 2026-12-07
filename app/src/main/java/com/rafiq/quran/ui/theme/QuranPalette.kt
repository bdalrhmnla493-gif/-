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
    val elevated: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val gold: Color,
    val goldBright: Color,
    val brandGold: Color,
    val green: Color,
    val onGreen: Color,
    val onGold: Color,
    val chip: Color,
    val selected: Color,
    val disabled: Color,
    val disabledText: Color,
    val focus: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val dark: Boolean
)

/**
 * A semantic Quran palette built around the approved brand references:
 * Ivory #F4EBDD, Emerald #173D32, Muted Gold #B59659 and Charcoal #292923.
 *
 * Text colors are intentionally darker/lighter tonal variants where the exact
 * brand token would not meet WCAG contrast on the relevant surface.
 */
internal fun quranPaletteFor(dark: Boolean): QuranPalette = if (dark) {
    QuranPalette(
        bg = Color(0xFF1A1E1B),
        bgDeep = Color(0xFF141714),
        card = Color(0xFF292923),
        elevated = Color(0xFF30342E),
        border = Color(0xFF82765D),
        text = Color(0xFFF4EBDD),
        muted = Color(0xFFC5D0C6),
        gold = Color(0xFFD8BD84),
        goldBright = Color(0xFFB59659),
        brandGold = Color(0xFFB59659),
        green = Color(0xFF173D32),
        onGreen = Color(0xFFF4EBDD),
        onGold = Color(0xFF292923),
        chip = Color(0xFF333C34),
        selected = Color(0xFF34483B),
        disabled = Color(0xFF303630),
        disabledText = Color(0xFF99A398),
        focus = Color(0xFFB59659),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        dark = true
    )
} else {
    QuranPalette(
        bg = Color(0xFFF4EBDD),
        bgDeep = Color(0xFFECE2D0),
        card = Color(0xFFFFFCF5),
        elevated = Color(0xFFFFFFFF),
        border = Color(0xFF81612F),
        text = Color(0xFF292923),
        muted = Color(0xFF545850),
        gold = Color(0xFF775A2D),
        goldBright = Color(0xFFB59659),
        brandGold = Color(0xFFB59659),
        green = Color(0xFF173D32),
        onGreen = Color(0xFFF4EBDD),
        onGold = Color(0xFF292923),
        chip = Color(0xFFE7DCC7),
        selected = Color(0xFFD7E4DA),
        disabled = Color(0xFFEAE5D9),
        disabledText = Color(0xFF5D625B),
        focus = Color(0xFF173D32),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        dark = false
    )
}

/** يتبع مظهر التطبيق الفعلي (من «المزيد») وليس مظهر الهاتف. */
@Composable
fun quranPalette(): QuranPalette =
    quranPaletteFor(MaterialTheme.colorScheme.background.luminance() < 0.5f)

/**
 * يغلّف شاشات قسم القرآن فقط (لا يغلّف القارئ). يعيد تعريف أدوار Material
 * الأساسية حتى لا ترث عناصر القرآن ألوانًا افتراضية غير متوافقة مع هويته.
 */
@Composable
fun QuranTheme(content: @Composable () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val p = quranPaletteFor(dark)
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes

    val scheme = if (dark) {
        darkColorScheme(
            primary = p.green,
            onPrimary = p.onGreen,
            primaryContainer = p.selected,
            onPrimaryContainer = p.text,
            inversePrimary = p.brandGold,
            secondary = p.brandGold,
            onSecondary = p.onGold,
            secondaryContainer = p.chip,
            onSecondaryContainer = p.text,
            tertiary = p.goldBright,
            onTertiary = p.onGold,
            tertiaryContainer = p.selected,
            onTertiaryContainer = p.text,
            background = p.bg,
            onBackground = p.text,
            surface = p.card,
            onSurface = p.text,
            surfaceVariant = p.chip,
            onSurfaceVariant = p.muted,
            surfaceTint = p.green,
            inverseSurface = p.text,
            inverseOnSurface = p.bg,
            error = p.error,
            onError = p.onError,
            errorContainer = p.errorContainer,
            onErrorContainer = p.onErrorContainer,
            outline = p.focus,
            outlineVariant = p.border,
            scrim = Color(0x99000000)
        )
    } else {
        lightColorScheme(
            primary = p.green,
            onPrimary = p.onGreen,
            primaryContainer = p.selected,
            onPrimaryContainer = p.text,
            inversePrimary = Color(0xFFB8D1BE),
            secondary = p.brandGold,
            onSecondary = p.onGold,
            secondaryContainer = p.chip,
            onSecondaryContainer = p.text,
            tertiary = p.goldBright,
            onTertiary = p.onGold,
            tertiaryContainer = p.selected,
            onTertiaryContainer = p.text,
            background = p.bg,
            onBackground = p.text,
            surface = p.card,
            onSurface = p.text,
            surfaceVariant = p.chip,
            onSurfaceVariant = p.muted,
            surfaceTint = p.green,
            inverseSurface = p.text,
            inverseOnSurface = p.bg,
            error = p.error,
            onError = p.onError,
            errorContainer = p.errorContainer,
            onErrorContainer = p.onErrorContainer,
            outline = p.focus,
            outlineVariant = p.border,
            scrim = Color(0x99000000)
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}
