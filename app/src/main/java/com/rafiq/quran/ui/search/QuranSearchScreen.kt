package com.rafiq.quran.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

@Composable
fun QuranSearchScreen(
    query: String,
    state: SearchUiState,
    selectedIndex: Int,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSelect: (Int) -> Unit,
    onOpenResult: (SearchResultItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "العودة إلى مركز القرآن",
                        tint = p.gold
                    )
                }
                Text(
                    "البحث في القرآن الكريم",
                    style = MaterialTheme.typography.titleLarge,
                    color = p.text
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("ابحث في القرآن الكريم", color = p.muted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.gold) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = onClear) {
                            Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            when (state) {
                SearchUiState.Idle -> Centered("اكتب كلمة أو عبارة (حرفان على الأقل)", p)
                SearchUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = p.gold)
                }
                is SearchUiState.Error -> Centered(state.message, p)
                is SearchUiState.Success ->
                    if (state.results.isEmpty()) Centered("لا توجد نتائج", p)
                    else Results(state.results, selectedIndex, p, onSelect, onOpenResult)
            }
        }
    }
}

@Composable
private fun Centered(text: String, p: QuranPalette) {
    Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
        Text(text, color = p.muted)
    }
}

@Composable
private fun Results(
    results: List<SearchResultItem>,
    selectedIndex: Int,
    p: QuranPalette,
    onSelect: (Int) -> Unit,
    onOpenResult: (SearchResultItem) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        if (selectedIndex in results.indices) listState.animateScrollToItem(selectedIndex)
    }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "${selectedIndex + 1} من ${results.size} نتيجة",
            style = MaterialTheme.typography.labelLarge,
            color = p.muted,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = { onSelect(selectedIndex - 1) }, enabled = selectedIndex > 0) { Text("السابق") }
        TextButton(
            onClick = { onSelect(selectedIndex + 1) },
            enabled = selectedIndex < results.lastIndex
        ) { Text("التالي") }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(results, key = { _, r -> "${r.surahNumber}:${r.ayah}" }) { index, r ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index); onOpenResult(r) },
                shape = RoundedCornerShape(16.dp),
                color = p.card,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) p.gold else p.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${r.surahName} • الآية ${r.ayah}",
                            style = MaterialTheme.typography.titleSmall,
                            color = p.gold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "ص ${r.page} • ج ${r.juz}",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.muted
                        )
                    }
                    Text(
                        r.ayahText,
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 38.sp),
                        color = p.text
                    )
                }
            }
        }
    }
}
