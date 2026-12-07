package com.rafiq.quran.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.ui.theme.GeometricDivider
import com.rafiq.quran.ui.theme.OrnamentTitle
import com.rafiq.quran.ui.theme.OrnamentalCard
import com.rafiq.quran.ui.theme.QuranArchHeader
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

data class LastReading(
    val surahName: String,
    val ayah: Int,
    val page: Int,
    val juz: Int,
    val ayahText: String? = null
)

data class HubCounts(val surahs: Int, val juz: Int, val pages: Int)

data class HubAyah(
    val surahNumber: Int,
    val text: String,
    val surahName: String,
    val ayah: Int
)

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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (state) {
                    HubState.Loading -> LinearProgressIndicator(
                        Modifier.fillMaxWidth(),
                        color = p.gold,
                        trackColor = p.chip
                    )
                    is HubState.Error -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = state.onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("إعادة المحاولة")
                        }
                    }
                    is HubState.Ready -> {
                        ContinueCard(p, state.last, state.counts.pages, onContinue, onOpenMushaf, onSurahIndex)
                        ayahOfDay?.let { AyahCard(p, it, onAyahOpen, onAyahCopy) }

                        OrnamentTitle("الوصول السريع")
                        QuickAccess(
                            p = p,
                            counts = state.counts,
                            onSurahIndex = onSurahIndex,
                            onJuzIndex = onJuzIndex,
                            onPageIndex = onPageIndex,
                            onPageBookmarks = onPageBookmarks,
                            onAyahBookmarks = onAyahBookmarks,
                            onFavorites = onFavorites
                        )

                        OrnamentTitle("مزايا قادمة")
                        UpcomingFeatures(p)
                        Text(
                            "تُفعَّل هذه الأقسام بعد اعتماد مصادرها وحقوق استخدامها وتجهيز بياناتها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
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
    p: QuranPalette,
    last: LastReading?,
    pages: Int,
    onContinue: () -> Unit,
    onOpenMushaf: () -> Unit,
    onIndex: () -> Unit
) {
    OrnamentalCard(padding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (last == null) {
                Text("ابدأ القراءة", style = MaterialTheme.typography.headlineSmall, color = p.text)
                Text(
                    "افتح المصحف من الصفحة الأولى.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.muted
                )
                PrimaryButton(
                    p,
                    "فتح المصحف",
                    onOpenMushaf,
                    showPlay = false,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(shape = RoundedCornerShape(50), color = p.chip) {
                    Text(
                        "متابعة القراءة",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.gold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text("سورة ${last.surahName}", style = MaterialTheme.typography.headlineSmall, color = p.text)
                Text(
                    "الصفحة ${last.page} • الجزء ${last.juz} • الآية ${last.ayah}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.muted
                )
                last.ayahText?.takeIf { it.isNotBlank() }?.let {
                    GeometricDivider()
                    Text(
                        "﴿ $it ﴾",
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 40.sp),
                        color = p.text,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pages > 0) {
                    LinearProgressIndicator(
                        progress = { (last.page.toFloat() / pages).coerceIn(0f, 1f) },
                        color = p.gold,
                        trackColor = p.chip,
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                    Text(
                        "موضعك في المصحف: صفحة ${last.page} من $pages",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.muted
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrimaryButton(
                        p,
                        "متابعة القراءة",
                        onContinue,
                        showPlay = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onIndex,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("الفهرس", color = p.text)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryButton(
    p: QuranPalette,
    text: String,
    onClick: () -> Unit,
    showPlay: Boolean,
    modifier: Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = if (p.dark) androidx.compose.foundation.BorderStroke(1.dp, p.focus) else null,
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
private fun AyahCard(
    p: QuranPalette,
    ayah: HubAyah,
    onOpen: (() -> Unit)?,
    onCopy: (() -> Unit)?
) {
    OrnamentalCard(padding = 18.dp) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("آية اليوم", style = MaterialTheme.typography.titleSmall, color = p.gold)
            Spacer(Modifier.height(8.dp))
            Text(
                "﴿ ${ayah.text} ﴾",
                style = MaterialTheme.typography.titleLarge.copy(lineHeight = 42.sp),
                color = p.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${ayah.surahName} : ${ayah.ayah}",
                style = MaterialTheme.typography.bodyMedium,
                color = p.muted
            )
            if (onOpen != null || onCopy != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onOpen != null) {
                        TextButton(onClick = onOpen, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("فتح في المصحف", color = p.gold)
                        }
                    }
                    if (onCopy != null) {
                        TextButton(onClick = onCopy, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("نسخ", color = p.gold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccess(
    p: QuranPalette,
    counts: HubCounts,
    onSurahIndex: () -> Unit,
    onJuzIndex: () -> Unit,
    onPageIndex: () -> Unit,
    onPageBookmarks: () -> Unit,
    onAyahBookmarks: () -> Unit,
    onFavorites: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            onClick = onSurahIndex,
            shape = RoundedCornerShape(20.dp),
            color = p.card,
            border = androidx.compose.foundation.BorderStroke(1.dp, p.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 78.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccessIcon(p, Icons.AutoMirrored.Filled.MenuBook)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("فهرس السور", style = MaterialTheme.typography.titleMedium, color = p.text)
                    Text("${counts.surahs} سورة • تصفّح واختر موضع القراءة", style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
                Text("فتح", style = MaterialTheme.typography.labelLarge, color = p.gold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactAccessCard(
                p, "الأجزاء", "${counts.juz} جزءًا", Icons.Filled.ViewModule,
                Modifier.weight(1f), onJuzIndex
            )
            CompactAccessCard(
                p, "الصفحات", "${counts.pages} صفحة", Icons.Filled.Description,
                Modifier.weight(1f), onPageIndex
            )
        }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = p.card,
            border = androidx.compose.foundation.BorderStroke(1.dp, p.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text(
                    "محفوظاتك",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.gold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
                SavedActionRow(p, "علامات الصفحات", "مواضع محفوظة في المصحف", Icons.Filled.Bookmark, onPageBookmarks)
                HorizontalDivider(color = p.border.copy(alpha = 0.45f))
                SavedActionRow(p, "علامات الآيات", "علاماتك وألوانها", Icons.Filled.BookmarkAdded, onAyahBookmarks)
                HorizontalDivider(color = p.border.copy(alpha = 0.45f))
                SavedActionRow(p, "الآيات المفضلة", "مع ملاحظاتك الشخصية", Icons.Filled.Favorite, onFavorites)
            }
        }
    }
}

@Composable
private fun CompactAccessCard(
    p: QuranPalette,
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = androidx.compose.foundation.BorderStroke(1.dp, p.border),
        modifier = modifier.heightIn(min = 104.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccessIcon(p, icon)
            Text(title, style = MaterialTheme.typography.titleMedium, color = p.text)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
    }
}

@Composable
private fun SavedActionRow(
    p: QuranPalette,
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = p.card,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = p.gold, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, color = p.text)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            Text("فتح", style = MaterialTheme.typography.labelMedium, color = p.gold)
        }
    }
}

@Composable
private fun AccessIcon(p: QuranPalette, icon: ImageVector) {
    Surface(
        shape = CircleShape,
        color = p.chip,
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = p.gold, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
private fun UpcomingFeatures(p: QuranPalette) {
    val titles = listOf(
        "التلاوات الصوتية",
        "التفسير ومعاني الكلمات",
        "ورد اليوم",
        "ختماتي",
        "رحلتي مع القرآن",
        "جلسة قرآنية"
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = androidx.compose.foundation.BorderStroke(1.dp, p.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            titles.forEachIndexed { index, title ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 42.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.weight(1f))
                    Text("قريبًا", style = MaterialTheme.typography.labelSmall, color = p.gold)
                }
                if (index != titles.lastIndex) HorizontalDivider(color = p.border.copy(alpha = 0.35f))
            }
        }
    }
}
