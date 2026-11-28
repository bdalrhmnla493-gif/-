package com.rafiq.quran.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class QuranPalette(
    val card: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val gold: Color,
    val green: Color,
    val onGreen: Color,
    val chip: Color
)

/** يتبع مظهر التطبيق الفعلي (من «المزيد») وليس مظهر الهاتف. */
@Composable
fun quranPalette(): QuranPalette {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (dark) QuranPalette(
        card = Color(0xFF18241D), border = Color(0xFF2A3B31),
        text = Color(0xFFEFE9DA), muted = Color(0xFFA9B4A9),
        gold = Color(0xFFD4B87C), green = Color(0xFF8FB39A),
        onGreen = Color(0xFFF6F1E5), chip = Color(0xFF22332B)
    ) else QuranPalette(
        card = Color(0xFFFFFDF7), border = Color(0xFFE8E0CC),
        text = Color(0xFF2B3A31), muted = Color(0xFF6B756A),
        gold = Color(0xFFB89A60), green = Color(0xFF153D32),
        onGreen = Color(0xFFF6F1E5), chip = Color(0xFFEFE8D6)
    )
}
