package com.rafiq.quran.ui.index

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

// كل القيم تأتي من QuranRepository / MushafPageRepository. لا بيانات مكتوبة هنا.
data class SurahIndexItem(
    val number: Int,
    val name: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val startPage: Int,
    val juz: Int
)

private enum class TypeFilter(val label: String) {
    ALL("الكل"), MAKKI("مكية"), MADANI("مدنية")
}

/** للبحث فقط: يزيل التشكيل والتطويل ويوحّد الألف. النص المعروض لا يتغير. */
private fun normalize(s: String): String = buildString {
    for (c in s) when {
        c in '\u064B'..'\u065F' || c == '\u0670' || c == '\u0640' -> Unit
        c in "أإآٱ" -> append('ا')
        c == 'ى' -> append('ي')
        c == 'ة' -> append('ه')
        else -> append(c)
    }
}

private fun ayahLabel(n: Int) = when {
    n == 1 -> "آية"
    n == 2 -> "آيتان"
    n in 3..10 -> "$n آيات"
    else -> "$n آية"
}

@Composable
fun SurahIndexScreen(
    surahs: List<SurahIndexItem>,
    onOpenSurah: (SurahIndexItem) -> Unit,
    onSurahInfo: (SurahIndexItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var query by remember { mutableStateOf("") }
        var filter by remember { mutableStateOf(TypeFilter.ALL) }

        val shown = remember(query, filter, surahs) {
            val q = normalize(query.trim())
            surahs.filter { s ->
                val typeOk = when (filter) {
                    TypeFilter.ALL -> true
                    TypeFilter.MAKKI -> s.isMakki
                    TypeFilter.MADANI -> !s.isMakki
                }
                val textOk = q.isEmpty() || normalize(s.name).contains(q) || s.number.toString() == q
                typeOk && textOk
            }
        }

        Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("فهرس السور", style = MaterialTheme.typography.titleLarge, color = p.text)
                Text("ابحث باسم السورة أو رقمها، أو تصفّح حسب نوعها", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث باسم السورة أو رقمها", color = p.muted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.gold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TypeFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) }
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "${shown.size} سورة",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.muted,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("لا توجد نتائج", color = p.muted)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.number }) { s ->
                        SurahRow(s, p, { onOpenSurah(s) }, { onSurahInfo(s) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRow(s: SurahIndexItem, p: QuranPalette, onOpen: () -> Unit, onInfo: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.border),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = p.chip,
                border = BorderStroke(1.dp, p.gold),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        s.number.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = p.text
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    s.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = p.text,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    "${if (s.isMakki) "مكية" else "مدنية"} • ${ayahLabel(s.ayahCount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted
                )
            }
            Text(
                "ص ${s.startPage} • ج ${s.juz}",
                style = MaterialTheme.typography.labelSmall,
                color = p.muted
            )
            IconButton(onClick = onInfo, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = "معلومات سورة ${s.name}",
                    tint = p.gold
                )
            }
        }
    }
}
