package com.rafiq.quran.ui.index

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
data class JuzIndexItem(
    val number: Int,
    val startSurahName: String,
    val startAyah: Int,
    val startPage: Int
)

data class PageIndexItem(
    val number: Int,
    val surahName: String,
    val juz: Int
)

enum class IndexTab(val label: String) { JUZ("الأجزاء"), PAGES("الصفحات") }

@Composable
fun JuzPageIndexScreen(
    juzList: List<JuzIndexItem>,
    pages: List<PageIndexItem>,
    currentPage: Int?,
    initialTab: IndexTab,
    onOpenJuz: (JuzIndexItem) -> Unit,
    onOpenPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var tab by remember(initialTab) { mutableStateOf(initialTab) }

        Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("فهرس القرآن", style = MaterialTheme.typography.titleLarge, color = p.text)
                Text("تنقّل بين الأجزاء وصفحات المصحف", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IndexTab.entries.forEach { t ->
                    FilterChip(
                        selected = tab == t,
                        onClick = { tab = t },
                        label = { Text(t.label) },
                        modifier = Modifier.heightIn(min = 40.dp)
                    )
                }
            }
            when (tab) {
                IndexTab.JUZ -> JuzList(juzList, p, onOpenJuz)
                IndexTab.PAGES -> PageList(pages, currentPage, p, onOpenPage)
            }
        }
    }
}

@Composable
private fun NumberBadge(text: String, p: QuranPalette, highlighted: Boolean = false) {
    Surface(
        shape = CircleShape,
        color = if (highlighted) p.green else p.chip,
        border = BorderStroke(1.dp, p.gold),
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = if (highlighted) p.onGreen else p.text
            )
        }
    }
}

@Composable
private fun JuzList(items: List<JuzIndexItem>, p: QuranPalette, onClick: (JuzIndexItem) -> Unit) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { Text("لا توجد بيانات", color = p.muted) }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.number }) { j ->
            Surface(
                onClick = { onClick(j) },
                shape = RoundedCornerShape(16.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.border),
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberBadge(j.number.toString(), p)
                    Column(Modifier.weight(1f)) {
                        Text("الجزء ${j.number}", style = MaterialTheme.typography.titleMedium, color = p.text)
                        Text(
                            "يبدأ من سورة ${j.startSurahName} • الآية ${j.startAyah}",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.muted
                        )
                    }
                    Text("ص ${j.startPage}", style = MaterialTheme.typography.labelMedium, color = p.muted)
                }
            }
        }
    }
}

@Composable
private fun PageList(
    items: List<PageIndexItem>,
    currentPage: Int?,
    p: QuranPalette,
    onOpenPage: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val shown = remember(query, items) {
        val n = query.trim().toIntOrNull()
        when {
            query.isBlank() -> items
            n != null -> items.filter { it.number == n }
            else -> emptyList()
        }
    }
    val listState = rememberLazyListState()

    // عند فتح التبويب بدون بحث، ننتقل إلى الصفحة الحالية.
    LaunchedEffect(currentPage, items.size) {
        if (query.isBlank() && currentPage != null) {
            val index = items.indexOfFirst { it.number == currentPage }
            if (index >= 0) listState.scrollToItem(index)
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        OutlinedTextField(
            value = query,
            onValueChange = { v -> query = v.filter { it.isDigit() }.take(3) },
            placeholder = { Text("اذهب إلى صفحة (١ – ${items.size})", color = p.muted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        if (shown.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("لا توجد نتائج", color = p.muted) }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shown, key = { it.number }) { pg ->
                    val isCurrent = pg.number == currentPage
                    Surface(
                        onClick = { onOpenPage(pg.number) },
                        shape = RoundedCornerShape(16.dp),
                        color = p.card,
                        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) p.gold else p.border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NumberBadge(pg.number.toString(), p, highlighted = isCurrent)
                            Column(Modifier.weight(1f)) {
                                Text(pg.surahName, style = MaterialTheme.typography.titleSmall, color = p.text)
                                Text("الجزء ${pg.juz}", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            }
                            if (isCurrent) {
                                Text("الصفحة الحالية", style = MaterialTheme.typography.labelMedium, color = p.gold)
                            }
                        }
                    }
                }
            }
        }
    }
}
