package com.rafiq.quran.ui.bookmarks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rafiq.quran.ui.theme.quranPalette

// نموذج عرض فقط. التخزين يبقى كما هو في DataStore، ولا يُنشأ هنا أي نص قرآني.
data class BookmarkUiItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val colorArgb: Long?,
    val colorLabel: String?,
    val createdAt: Long
)

@Composable
fun BookmarksScreen(
    title: String,
    items: List<BookmarkUiItem>,
    onOpen: (BookmarkUiItem) -> Unit,
    onRename: (BookmarkUiItem, String) -> Unit,
    onDelete: (BookmarkUiItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var query by remember { mutableStateOf("") }
        var newestFirst by remember { mutableStateOf(true) }
        var renaming by remember { mutableStateOf<BookmarkUiItem?>(null) }
        var deleting by remember { mutableStateOf<BookmarkUiItem?>(null) }

        val shown = remember(query, newestFirst, items) {
            val q = query.trim()
            items.filter { q.isEmpty() || it.name.contains(q) || it.subtitle.contains(q) }
                .let { l -> if (newestFirst) l.sortedByDescending { it.createdAt } else l.sortedBy { it.createdAt } }
        }

        Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة إلى مركز القرآن", tint = p.gold)
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = p.text,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث في العلامات", color = p.muted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.gold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Row(
                Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = newestFirst, onClick = { newestFirst = true }, label = { Text("الأحدث") })
                FilterChip(selected = !newestFirst, onClick = { newestFirst = false }, label = { Text("الأقدم") })
                Spacer(Modifier.weight(1f))
                Text("${shown.size} علامة", style = MaterialTheme.typography.labelMedium, color = p.muted)
            }
            Spacer(Modifier.height(8.dp))

            if (shown.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), Alignment.Center) {
                    Text(
                        if (items.isEmpty()) "لا توجد علامات محفوظة بعد" else "لا توجد نتائج",
                        color = p.muted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.id }) { b ->
                        Surface(
                            onClick = { onOpen(b) },
                            shape = RoundedCornerShape(16.dp),
                            color = p.card,
                            border = BorderStroke(1.dp, p.border),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                        ) {
                            Row(
                                Modifier.padding(start = 14.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                b.colorArgb?.let {
                                    Box(Modifier.size(14.dp).clip(CircleShape).background(Color(it)))
                                }
                                Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                                    Text(
                                        b.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = p.text,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    Text(
                                        listOfNotNull(b.subtitle, b.colorLabel).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = p.muted
                                    )
                                }
                                IconButton(onClick = { renaming = b }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل اسم العلامة", tint = p.muted)
                                }
                                IconButton(onClick = { deleting = b }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف العلامة", tint = p.muted)
                                }
                            }
                        }
                    }
                }
            }
        }

        renaming?.let { b ->
            var text by remember(b.id) { mutableStateOf(b.name) }
            AlertDialog(
                onDismissRequest = { renaming = null },
                title = { Text("تعديل اسم العلامة") },
                text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
                confirmButton = {
                    TextButton(onClick = { onRename(b, text.trim()); renaming = null }) { Text("حفظ") }
                },
                dismissButton = { TextButton(onClick = { renaming = null }) { Text("إلغاء") } }
            )
        }
        deleting?.let { b ->
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text("حذف العلامة") },
                text = { Text("هل تريد حذف «${b.name}»؟") },
                confirmButton = {
                    TextButton(onClick = { onDelete(b); deleting = null }) { Text("حذف") }
                },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text("إلغاء") } }
            )
        }
    }
}
