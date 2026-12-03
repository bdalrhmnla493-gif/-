package com.rafiq.quran.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.ui.theme.GeometricDivider
import com.rafiq.quran.ui.theme.OrnamentTitle
import com.rafiq.quran.ui.theme.OrnamentalCard
import com.rafiq.quran.ui.theme.QuranArchHeader
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

// كل القيم تُمرَّر من بيانات المشروع. لا نص قرآني ولا أرقام مكتوبة هنا.
data class LastReading(
    val surahName: String,
    val ayah: Int,
    val page: Int,
    val juz: Int,
    val ayahText: String? = null
)

data class HubCounts(val surahs: Int, val juz: Int, val pages: Int)

data class HubAyah(val text: String, val surahName: String, val ayah: Int)

sealed interface HubState {
    data object Loading : HubState
    data class Ready(val last: LastReading?, val counts: HubCounts) : HubState
    data class Error(val message: String, val onRetry: () -> Unit) : HubState
}

@Composable
fun QuranHubScreen(
    state: HubState,
    onContinue: () -> Unit,
    onOpenMushaf: () -> Unit,
    onSearch: () -> Unit,
    onSurahIndex: () -> Unit,
    onJuzIndex: () -> Unit,
    onPageIndex: () -> Unit,
    onPageBookmarks: () -> Unit,
    onAyahBookmarks: () -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    ayahOfDay: HubAyah? = null,
    onAyahOpen: (() -> Unit)? = null,
    onAyahCopy: (() -> Unit)? = null
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(p.bg, p.bgDeep)))
                .verticalScroll(rememberScrollState())
        ) {
            QuranArchHeader(
                title = "القرآن الكريم",
                subtitle = "نور دربك .. ورفيق رحلتك",
                onIndex = onSurahIndex,
                onSearch = onSearch,
                onSettings = onSettings
            )
            Column(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (state) {
                    HubState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.gold)
                    is HubState.Error -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = state.onRetry) { Text("إعادة المحاولة") }
                    }
                    is HubState.Ready -> {
                        ContinueCard(p, state.last, state.counts.pages, onContinue, onOpenMushaf, onSurahIndex)
                        SearchBar(p, onSearch)
                        ayahOfDay?.let { AyahCard(p, it, onAyahOpen, onAyahCopy) }

                        OrnamentTitle("الوصول السريع")
                        Tiles(
                            p,
                            listOf(
                                Tile("فهرس السور", "${state.counts.surahs} سورة", Icons.AutoMirrored.Filled.MenuBook, onSurahIndex),
                                Tile("الأجزاء", "${state.counts.juz} جزءًا", Icons.Filled.ViewModule, onJuzIndex),
                                Tile("الصفحات", "${state.counts.pages} صفحة", Icons.Filled.Description, onPageIndex),
                                Tile("علامات الصفحات", "مواضعك", Icons.Filled.Bookmark, onPageBookmarks),
                                Tile("علامات الآيات", "أسماء وألوان", Icons.Filled.BookmarkAdded, onAyahBookmarks),
                                Tile("المفضلة", "مع ملاحظاتك", Icons.Filled.Favorite, onFavorites)
                            )
                        )

                        OrnamentTitle("قريبًا")
                        SoonGrid(
                            p,
                            listOf(
                                "التلاوات الصوتية", "التفسير ومعاني الكلمات",
                                "ورد اليوم", "ختماتي",
                                "رحلتي مع القرآن", "جلسة قرآنية"
                            )
                        )
                        Text(
                            "تُفعَّل هذه الأقسام بعد اعتماد مصادرها وحقوق استخدامها وتجهيز بياناتها.",
                            style = MaterialTheme.typography.bodySmall, color = p.muted,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueCard(
    p: QuranPalette, last: LastReading?, pages: Int,
    onContinue: () -> Unit, onOpenMushaf: () -> Unit, onIndex: () -> Unit
) {
    OrnamentalCard(padding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (last == null) {
                Text("ابدأ القراءة", style = MaterialTheme.typography.headlineSmall, color = p.text)
                Text("افتح المصحف من الصفحة الأولى.", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                PrimaryButton(p, "فتح المصحف", onOpenMushaf, showPlay = false, modifier = Modifier.fillMaxWidth())
            } else {
                Surface(shape = RoundedCornerShape(50), color = p.chip) {
                    Text(
                        "متابعة القراءة", style = MaterialTheme.typography.labelMedium, color = p.gold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text("سورة ${last.surahName}", style = MaterialTheme.typography.headlineSmall, color = p.text)
                Text(
                    "الصفحة ${last.page} • الجزء ${last.juz} • الآية ${last.ayah}",
                    style = MaterialTheme.typography.bodyMedium, color = p.muted
                )
                GeometricDivider()
                last.ayahText?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        "﴿ $it ﴾",
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 40.sp),
                        color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pages > 0) {
                    val fraction = (last.page.toFloat() / pages).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { fraction }, color = p.goldBright, trackColor = p.chip,
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                    Text(
                        "موضعك في المصحف: صفحة ${last.page} من $pages",
                        style = MaterialTheme.typography.labelMedium, color = p.muted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    PrimaryButton(p, "متابعة القراءة", onContinue, showPlay = true, modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onIndex, shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("الفهرس", color = p.text) }
                }
            }
        }
    }
}

@Composable
private fun PrimaryButton(p: QuranPalette, text: String, onClick: () -> Unit, showPlay: Boolean, modifier: Modifier) {
    Button(
        onClick = onClick, shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = p.green, contentColor = p.onGreen),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (showPlay) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
        }
        Text(text)
    }
}

@Composable
private fun SearchBar(p: QuranPalette, onSearch: () -> Unit) {
    OrnamentalCard(onClick = onSearch, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = p.gold)
            Text("ابحث عن سورة أو آية", color = p.muted)
        }
    }
}

@Composable
private fun AyahCard(p: QuranPalette, ayah: HubAyah, onOpen: (() -> Unit)?, onCopy: (() -> Unit)?) {
    OrnamentalCard(padding = 18.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("آية اليوم", style = MaterialTheme.typography.titleSmall, color = p.gold)
            Spacer(Modifier.height(8.dp))
            Text(
                "﴿ ${ayah.text} ﴾",
                style = MaterialTheme.typography.titleLarge.copy(lineHeight = 42.sp),
                color = p.text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${ayah.surahName} : ${ayah.ayah}",
                style = MaterialTheme.typography.bodyMedium, color = p.muted
            )
            if (onOpen != null || onCopy != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onOpen != null) TextButton(onClick = onOpen) { Text("فتح في المصحف", color = p.gold) }
                    if (onCopy != null) TextButton(onClick = onCopy) { Text("نسخ", color = p.gold) }
                }
            }
        }
    }
}

private data class Tile(val title: String, val subtitle: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
private fun Tiles(p: QuranPalette, items: List<Tile>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    OrnamentalCard(Modifier.weight(1f), onClick = t.onClick, padding = 10.dp) {
                        Column(
                            Modifier.fillMaxWidth().heightIn(min = 92.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                        ) {
                            Surface(shape = CircleShape, color = p.chip, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(t.icon, contentDescription = null, tint = p.gold, modifier = Modifier.size(20.dp))
                                }
                            }
                            Text(
                                t.title, style = MaterialTheme.typography.labelLarge, color = p.text,
                                textAlign = TextAlign.Center, maxLines = 2
                            )
                            Text(t.subtitle, style = MaterialTheme.typography.bodySmall, color = p.muted)
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SoonGrid(p: QuranPalette, titles: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        titles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { title ->
                    OrnamentalCard(Modifier.weight(1f).alpha(0.7f), padding = 12.dp) {
                        Column(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalArrangement = Arrangement.Center) {
                            Text(title, style = MaterialTheme.typography.labelLarge, color = p.text, maxLines = 2)
                            Text("قريبًا", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        }
                    }
                }
                repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
