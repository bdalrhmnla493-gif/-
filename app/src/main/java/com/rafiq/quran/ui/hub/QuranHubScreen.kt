package com.rafiq.quran.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

data class LastReading(val surahName: String, val ayah: Int, val page: Int, val juz: Int)
data class HubCounts(val surahs: Int, val juz: Int, val pages: Int)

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
    modifier: Modifier = Modifier
) {
    val palette = quranPalette()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val pageBackground = MaterialTheme.colorScheme.background

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(pageBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            HubHeader(palette, onSearch, onSettings)

            when (state) {
                HubState.Loading -> LoadingState(palette)
                is HubState.Error -> ErrorState(state, palette)
                is HubState.Ready -> {
                    ContinueCard(
                        last = state.last,
                        onContinue = onContinue,
                        onOpenMushaf = onOpenMushaf,
                        isDark = isDark
                    )

                    SectionHeading("الوصول السريع", "اختصارات قسم القرآن")
                    ShortcutGrid(
                        palette = palette,
                        items = listOf(
                            Shortcut("فهرس السور", Icons.AutoMirrored.Filled.List, onSurahIndex),
                            Shortcut("فهرس الأجزاء", Icons.Filled.DateRange, onJuzIndex),
                            Shortcut("فهرس الصفحات", Icons.Filled.AutoStories, onPageIndex),
                            Shortcut("البحث في القرآن", Icons.Filled.Search, onSearch),
                            Shortcut("علامات الصفحات", Icons.Filled.Star, onPageBookmarks),
                            Shortcut("علامات الآيات", Icons.Filled.Bookmark, onAyahBookmarks),
                            Shortcut("الآيات المفضلة", Icons.Filled.Favorite, onFavorites)
                        )
                    )

                    ReadingPositionCard(
                        last = state.last,
                        counts = state.counts,
                        palette = palette
                    )

                    ComingSoonSection(palette)
                }
            }
        }
    }
}

@Composable
private fun HubHeader(
    palette: QuranPalette,
    onSearch: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                "القرآن الكريم",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
            Text(
                "مركز القراءة والمتابعة",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted
            )
            Spacer(Modifier.height(3.dp))
            HorizontalDivider(
                Modifier.width(42.dp),
                thickness = 2.dp,
                color = palette.gold
            )
        }
        HeaderAction(
            icon = Icons.Filled.Search,
            description = "البحث في القرآن",
            palette = palette,
            onClick = onSearch
        )
        Spacer(Modifier.width(8.dp))
        HeaderAction(
            icon = Icons.Filled.Settings,
            description = "إعدادات المصحف",
            palette = palette,
            onClick = onSettings
        )
    }
}

@Composable
private fun HeaderAction(
    icon: ImageVector,
    description: String,
    palette: QuranPalette,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.size(46.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = palette.green)
        }
    }
}

@Composable
private fun ContinueCard(
    last: LastReading?,
    onContinue: () -> Unit,
    onOpenMushaf: () -> Unit,
    isDark: Boolean
) {
    val deepGreen = if (isDark) Color(0xFF20382D) else Color(0xFF153D32)
    val cream = Color(0xFFF7F2E6)
    val softText = Color(0xFFE4E9DF)
    val gold = Color(0xFFD7BC83)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = deepGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (last == null) "ابدأ رحلتك مع القرآن" else "متابعة آخر قراءة",
                        color = gold,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (last == null) "افتح المصحف وابدأ من حيث تريد" else "سورة ${last.surahName}",
                        color = cream,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (last != null) {
                        Text(
                            "الآية ${last.ayah}  •  الصفحة ${last.page}  •  الجزء ${last.juz}",
                            color = softText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = gold,
                            modifier = Modifier.size(29.dp)
                        )
                    }
                }
            }

            Button(
                onClick = if (last == null) onOpenMushaf else onContinue,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cream,
                    contentColor = deepGreen
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) {
                Icon(
                    if (last == null) Icons.Filled.MenuBook else Icons.Filled.PlayArrow,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (last == null) "فتح المصحف" else "متابعة القراءة",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class Shortcut(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun ShortcutGrid(
    palette: QuranPalette,
    items: List<Shortcut>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    ShortcutCard(
                        shortcut = item,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    shortcut: Shortcut,
    palette: QuranPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = shortcut.onClick,
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 104.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(palette.chip, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    shortcut.icon,
                    contentDescription = null,
                    tint = palette.green,
                    modifier = Modifier.size(23.dp)
                )
            }
            Text(
                shortcut.title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.text,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReadingPositionCard(
    last: LastReading?,
    counts: HubCounts,
    palette: QuranPalette
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "تقدم القراءة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.text
                    )
                    Text(
                        if (last == null) "سيظهر موضعك هنا بعد بدء القراءة" else "موضعك الحالي في صفحات المصحف",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                }
                Icon(
                    Icons.Filled.AutoStories,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(28.dp)
                )
            }

            if (last != null && counts.pages > 0) {
                val progress = (last.page.toFloat() / counts.pages.toFloat()).coerceIn(0f, 1f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "الصفحة ${last.page} من ${counts.pages}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.text,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "الجزء ${last.juz}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.muted
                    )
                }
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = palette.green,
                    trackColor = palette.chip
                )
            }

            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CountItem(counts.surahs, "سورة", palette)
                CountItem(counts.juz, "جزءًا", palette)
                CountItem(counts.pages, "صفحة", palette)
            }
        }
    }
}

@Composable
private fun CountItem(value: Int, label: String, palette: QuranPalette) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = palette.green
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted
        )
    }
}

@Composable
private fun ComingSoonSection(palette: QuranPalette) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeading("قيد التجهيز", "ستُتاح هذه الأقسام بعد اعتماد مصادرها")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ComingSoonCard(
                title = "التلاوات الصوتية",
                icon = Icons.Filled.PlayArrow,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
            ComingSoonCard(
                title = "التفسير ومعاني الكلمات",
                icon = Icons.Filled.MenuBook,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ComingSoonCard(
    title: String,
    icon: ImageVector,
    palette: QuranPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.chip.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.heightIn(min = 78.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = palette.muted)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.muted,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "قيد التجهيز",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }
        }
    }
}

@Composable
private fun LoadingState(palette: QuranPalette) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(color = palette.green)
        Text("جاري تحميل بيانات القرآن...", color = palette.muted)
    }
}

@Composable
private fun ErrorState(state: HubState.Error, palette: QuranPalette) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(state.message, color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = state.onRetry) {
                Text("إعادة المحاولة")
            }
        }
    }
}
