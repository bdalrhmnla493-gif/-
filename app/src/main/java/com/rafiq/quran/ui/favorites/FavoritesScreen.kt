package com.rafiq.quran.ui.favorites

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
import androidx.compose.ui.unit.sp
import com.rafiq.quran.ui.theme.quranPalette

// نص الآية يُعرض كما هو من مصدر القرآن المعتمد ولا يُعدَّل. الملاحظة حقل شخصي منفصل.
data class FavoriteUiItem(
    val id: String,
    val reference: String,
    val location: String,
    val ayahText: String,
    val note: String,
    val colorArgb: Long?,
    val createdAt: Long
)

@Composable
fun FavoritesScreen(
    items: List<FavoriteUiItem>,
    onOpen: (FavoriteUiItem) -> Unit,
    onSaveNote: (FavoriteUiItem, String) -> Unit,
    onDelete: (FavoriteUiItem) -> Unit,
    onCopy: (FavoriteUiItem) -> Unit,
    onShare: (FavoriteUiItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var query by remember { mutableStateOf("") }
        var editing by remember { mutableStateOf<FavoriteUiItem?>(null) }
        var deleting by remember { mutableStateOf<FavoriteUiItem?>(null) }

        val shown = remember(query, items) {
            val q = query.trim()
            items.filter { q.isEmpty() || it.reference.contains(q) || it.note.contains(q) }
                .sortedByDescending { it.createdAt }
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
                    "الآيات المفضلة",
                    style = MaterialTheme.typography.titleLarge,
                    color = p.text,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث باسم السورة أو في ملاحظاتك", color = p.muted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.gold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            if (shown.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), Alignment.Center) {
                    Text(
                        if (items.isEmpty()) "لا توجد آيات مفضلة بعد" else "لا توجد نتائج",
                        color = p.muted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { f ->
                        Surface(
                            onClick = { onOpen(f) },
                            shape = RoundedCornerShape(18.dp),
                            color = p.card,
                            border = BorderStroke(1.dp, p.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    f.colorArgb?.let {
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(it)))
                                    }
                                    Text(
                                        f.reference,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = p.gold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                if (f.location.isNotBlank()) {
                                    Text(
                                        f.location,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.muted,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    f.ayahText,
                                    style = MaterialTheme.typography.titleLarge.copy(lineHeight = 38.sp),
                                    color = p.text
                                )
                                if (f.note.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = p.chip) {
                                        Text(f.note, style = MaterialTheme.typography.bodyMedium,
                                            color = p.text, modifier = Modifier.padding(10.dp).fillMaxWidth())
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { editing = f }) {
                                        Text(if (f.note.isBlank()) "إضافة ملاحظة" else "تعديل الملاحظة")
                                    }
                                    TextButton(onClick = { onCopy(f) }) { Text("نسخ") }
                                    TextButton(onClick = { onShare(f) }) { Text("مشاركة") }
                                    Spacer(Modifier.weight(1f))
                                    IconButton(onClick = { deleting = f }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Filled.Delete, contentDescription = "حذف من المفضلة", tint = p.muted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        editing?.let { f ->
            var text by remember(f.id) { mutableStateOf(f.note) }
            AlertDialog(
                onDismissRequest = { editing = null },
                title = { Text("ملاحظتك الشخصية") },
                text = { OutlinedTextField(value = text, onValueChange = { text = it }, minLines = 3) },
                confirmButton = {
                    TextButton(onClick = { onSaveNote(f, text.trim()); editing = null }) { Text("حفظ") }
                },
                dismissButton = { TextButton(onClick = { editing = null }) { Text("إلغاء") } }
            )
        }
        deleting?.let { f ->
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text("حذف من المفضلة") },
                text = { Text("هل تريد حذف ${f.reference} من المفضلة؟") },
                confirmButton = {
                    TextButton(onClick = { onDelete(f); deleting = null }) { Text("حذف") }
                },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text("إلغاء") } }
            )
        }
    }
}
