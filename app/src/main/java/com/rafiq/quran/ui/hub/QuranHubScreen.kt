package com.rafiq.quran.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

// كل القيم تُمرَّر من بيانات المشروع. لا نص قرآني ولا أرقام مكتوبة هنا.
// ayahText: نص آخر آية محفوظة كما هو من QuranRepository (يُقتطع بصريًا فقط بنقاط).
data class LastReading(
    val surahName: String,
    val ayah: Int,
    val page: Int,
    val juz: Int,
    val ayahText: String? = null
)

data class HubCounts(val surahs: Int, val juz: Int, val pages: Int)

sealed interface HubState {
    data object Loading : HubState
    data class Ready(val last: LastReading?, val counts: HubCounts) : HubState
    data class Error(val message: String, val onRetry: () -> Unit) : HubState
}

private val HeroTop = Color(0xFF0E2A22)
private val HeroBottom = Color(0xFF1C4A3B)
private val HeroGold = Color(0xFFD4B87C)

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
    headerImage: Painter? = null,
    bookImage: Painter? = null
) {
    val p = quranPalette()
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (dark) Brush.verticalGradient(listOf(Color(0xFF111A15), Color(0xFF111A15)))
    else Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFF3EAD3)))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState())) {
            Hero(headerImage, onSearch, onSettings)
            Column(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (state) {
                    HubState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    is HubState.Error -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = state.onRetry) { Text("إعادة المحاولة") }
                    }
                    is HubState.Ready -> {
                        ContinueCard(p, dark, state.last, bookImage, onContinue, onOpenMushaf)
                        Tiles(
                            p, dark,
                            listOf(
                                Tile("فهرس السور", "${state.counts.surahs} سورة", Icons.AutoMirrored.Filled.MenuBook, onSurahIndex),
                                Tile("الأجزاء", "${state.counts.juz} جزءًا", Icons.Filled.ViewModule, onJuzIndex),
                                Tile("الصفحات", "${state.counts.pages} صفحة", Icons.Filled.Description, onPageIndex),
                                Tile("علامات الصفحات", "مواضعك", Icons.Filled.Bookmark, onPageBookmarks),
                                Tile("علامات الآيات", "أسماء وألوان", Icons.Filled.BookmarkAdded, onAyahBookmarks),
                                Tile("المفضلة", "مع ملاحظاتك", Icons.Filled.Favorite, onFavorites),
                                Tile("البحث", "بحث محلي", Icons.Filled.Search, onSearch),
                                Tile("التلاوات", "قريبًا", Icons.Filled.Headphones, null),
                                Tile("التفسير", "قريبًا", Icons.Filled.AutoStories, null)
                            )
                        )
                        val last = state.last
                        if (last != null && state.counts.pages > 0) {
                            PositionCard(p, dark, last.page, state.counts.pages)
                        }
                        Text(
                            "التلاوات والتفسير تُفعَّل بعد اعتماد مصادرها وحقوق استخدامها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Hero(image: Painter?, onSearch: () -> Unit, onSettings: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(230.dp)
            .background(Brush.verticalGradient(listOf(HeroTop, HeroBottom)))
    ) {
        if (image != null) {
            Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.55f)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Transparent, HeroTop.copy(alpha = 0.85f)))
                )
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            listOf(0.10f to 0.12f, 0.30f to 0.07f, 0.72f to 0.10f, 0.90f to 0.20f, 0.45f to 0.04f).forEach { (x, y) ->
                drawCircle(HeroGold.copy(alpha = 0.7f), radius = 1.5.dp.toPx(), center = Offset(w * x, h * y))
            }
            // هلال
            val c = Offset(w * 0.17f, h * 0.24f)
            val outer = Path().apply { addOval(Rect(c, 17.dp.toPx())) }
            val inner = Path().apply {
                addOval(Rect(Offset(c.x + 8.dp.toPx(), c.y - 3.dp.toPx()), 14.dp.toPx()))
            }
            drawPath(Path.combine(PathOperation.Difference, outer, inner), HeroGold.copy(alpha = 0.9f))
            // قوس مدبّب
            val ax = w / 2
            val half = 74.dp.toPx()
            val arch = Path().apply {
                moveTo(ax - half, h * 0.52f)
                quadraticTo(ax - half, h * 0.14f, ax, h * 0.05f)
                quadraticTo(ax + half, h * 0.14f, ax + half, h * 0.52f)
            }
            drawPath(arch, HeroGold.copy(alpha = 0.75f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
        }
        Icon(
            Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = HeroGold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 52.dp).size(38.dp)
        )
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("القرآن الكريم", style = MaterialTheme.typography.headlineLarge, color = Color(0xFFF6F1E5))
            Spacer(Modifier.height(4.dp))
            Text("نور لحياتك .. راحة لروحك", style = MaterialTheme.typography.bodyMedium, color = HeroGold)
        }
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HeroButton(Icons.Filled.Search, "بحث في القرآن", onSearch)
            HeroButton(Icons.Filled.Settings, "إعدادات المصحف", onSettings)
        }
    }
}

@Composable
private fun HeroButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, HeroGold),
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = Color(0xFFF6F1E5))
        }
    }
}

@Composable
private fun ContinueCard(
    p: QuranPalette, dark: Boolean, last: LastReading?, bookImage: Painter?,
    onContinue: () -> Unit, onOpenMushaf: () -> Unit
) {
    val buttonBg = if (dark) p.gold else p.green
    val buttonFg = if (dark) Color(0xFF14231B) else p.onGreen
    Surface(
        shape = RoundedCornerShape(24.dp), color = p.card,
        border = BorderStroke(1.dp, p.border), shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (last == null) {
                    Text("ابدأ القراءة", style = MaterialTheme.typography.titleLarge, color = p.text)
                    Button(
                        onClick = onOpenMushaf, shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonBg, contentColor = buttonFg),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("فتح المصحف") }
                } else {
                    Surface(shape = RoundedCornerShape(50), color = p.chip) {
                        Text(
                            "آخر قراءة", style = MaterialTheme.typography.labelMedium, color = p.gold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text("سورة ${last.surahName}", style = MaterialTheme.typography.titleLarge, color = p.text)
                    Text(
                        "الآية رقم ${last.ayah} • صفحة ${last.page} • الجزء ${last.juz}",
                        style = MaterialTheme.typography.bodySmall, color = p.muted
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.weight(1f), color = p.gold.copy(alpha = 0.6f))
                        Text("  ◆  ", color = p.gold, style = MaterialTheme.typography.labelSmall)
                        HorizontalDivider(Modifier.weight(1f), color = p.gold.copy(alpha = 0.6f))
                    }
                    last.ayahText?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            "﴿ $it ﴾", style = MaterialTheme.typography.bodyLarge, color = p.text,
                            maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Button(
                        onClick = onContinue, shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonBg, contentColor = buttonFg),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("متابعة القراءة") }
                }
            }
            BookArt(bookImage, p)
        }
    }
}

@Composable
private fun BookArt(image: Painter?, p: QuranPalette) {
    val shape = RoundedCornerShape(16.dp)
    if (image != null) {
        Image(image, null, Modifier.size(width = 104.dp, height = 150.dp).clip(shape), contentScale = ContentScale.Crop)
    } else {
        Surface(shape = shape, color = p.chip, modifier = Modifier.size(width = 84.dp, height = 150.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = p.gold, modifier = Modifier.size(44.dp))
            }
        }
    }
}

private data class Tile(val title: String, val subtitle: String?, val icon: ImageVector, val onClick: (() -> Unit)?)

@Composable
private fun Tiles(p: QuranPalette, dark: Boolean, items: List<Tile>) {
    val accent = if (dark) p.gold else p.green
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    Surface(
                        onClick = t.onClick ?: {},
                        enabled = t.onClick != null,
                        shape = RoundedCornerShape(18.dp), color = p.card,
                        border = BorderStroke(1.dp, p.border), shadowElevation = 1.dp,
                        modifier = Modifier.weight(1f).heightIn(min = 108.dp)
                            .alpha(if (t.onClick == null) 0.55f else 1f)
                    ) {
                        Column(
                            Modifier.padding(10.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
                        ) {
                            Icon(t.icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
                            Text(
                                t.title, style = MaterialTheme.typography.labelLarge, color = p.text,
                                textAlign = TextAlign.Center, maxLines = 2
                            )
                            t.subtitle?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = p.muted, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun PositionCard(p: QuranPalette, dark: Boolean, page: Int, pages: Int) {
    val accent = if (dark) p.gold else p.green
    val fraction = (page.toFloat() / pages).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(22.dp), color = p.card,
        border = BorderStroke(1.dp, p.border), shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 6.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(p.border, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                    drawArc(accent, -90f, 360f * fraction, false, Offset(inset, inset), arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = p.text)
            }
            Column {
                Text("موضعك في المصحف", style = MaterialTheme.typography.titleSmall, color = p.text)
                Text("صفحة $page من $pages", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
    }
}
