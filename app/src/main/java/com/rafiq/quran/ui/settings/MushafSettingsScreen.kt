package com.rafiq.quran.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

private val HeaderTop = Color(0xFF0E2A22)
private val HeaderBottom = Color(0xFF1C4A3B)
private val Ivory = Color(0xFFF6F1E5)
private val GoldSoft = Color(0xFFD4B87C)

/** واجهة فقط: كل تغيير يُحفظ فورًا عبر الدوال الممرَّرة (MushafSettingsRepository). */
@Composable
fun MushafSettingsScreen(
    settings: MushafSettings,
    onBack: () -> Unit,
    onTheme: (MushafReaderTheme) -> Unit,
    onFrame: (Boolean) -> Unit,
    onFlipAxis: (MushafFlipAxis) -> Unit,
    onTwoPages: (Boolean) -> Unit,
    onFullscreen: (Boolean) -> Unit,
    onKeepScreenOn: (Boolean) -> Unit,
    onAutoFlip: (Boolean) -> Unit,
    onAutoFlipSeconds: (Int) -> Unit,
    onAutoFlipNext: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    var confirmReset by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            Header(onBack)
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Section("مظهر القراءة", "اختر النمط المناسب لراحة عينيك", p) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MushafReaderTheme.entries.forEach { t ->
                            ThemeCard(t, settings.theme == t, p, Modifier.weight(1f)) { onTheme(t) }
                        }
                    }
                    ToggleRow(Icons.Filled.Description, "إظهار إطار الصفحة", "إطار حول صفحة المصحف",
                        settings.showFrame, p, onFrame)
                }

                Section("طريقة التنقل", "اختر طريقة تصفح الصفحات", p) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SelectCard("التقليب الأفقي", "صفحة تلو الأخرى", Icons.Filled.SwapHoriz,
                            settings.flipAxis == MushafFlipAxis.HORIZONTAL, true, p, Modifier.weight(1f)
                        ) { onFlipAxis(MushafFlipAxis.HORIZONTAL) }
                        SelectCard("السحب الرأسي", "صفحة بصفحة بالسحب لأعلى وأسفل", Icons.Filled.SwapVert,
                            settings.flipAxis == MushafFlipAxis.VERTICAL, true, p, Modifier.weight(1f)
                        ) { onFlipAxis(MushafFlipAxis.VERTICAL) }
                    }
                    SelectCard("التمرير الرأسي المستمر", "قريبًا", Icons.Filled.SwapVert,
                        false, false, p, Modifier.fillMaxWidth()) { }
                }

                Section("طريقة عرض الصفحات", "تنطبق في الوضع الأفقي للهاتف", p) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SelectCard("صفحتان متجاورتان", "في الوضع الأفقي", Icons.Filled.AutoStories,
                            settings.twoPages, true, p, Modifier.weight(1f)) { onTwoPages(true) }
                        SelectCard("صفحة واحدة", "في كل الأوضاع", Icons.Filled.Description,
                            !settings.twoPages, true, p, Modifier.weight(1f)) { onTwoPages(false) }
                    }
                }

                Section("تجربة القراءة", "تحكم في تجربة القراءة الإضافية", p) {
                    ToggleRow(Icons.Filled.Fullscreen, "وضع القراءة بملء الشاشة",
                        "يبدأ المصحف بدون شريط الأدوات", settings.fullscreen, p, onFullscreen)
                    ToggleRow(Icons.Filled.LightMode, "إبقاء الشاشة مضاءة أثناء القراءة",
                        "لراحة أكبر", settings.keepScreenOn, p, onKeepScreenOn)
                }

                Section("التقليب التلقائي", "الانتقال التلقائي بين الصفحات", p) {
                    ToggleRow(Icons.Filled.Timer, "تفعيل التقليب التلقائي",
                        "لا يبدأ إلا بتفعيلك", settings.autoFlipEnabled, p, onAutoFlip)
                    if (settings.autoFlipEnabled) {
                        Text("المدة بين الصفحات", style = MaterialTheme.typography.titleSmall, color = p.text)
                        val options = remember(settings.autoFlipSeconds) {
                            (listOf(10, 20, 30, 60) + settings.autoFlipSeconds).distinct().sorted()
                        }
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            options.forEach { s ->
                                FilterChip(
                                    selected = settings.autoFlipSeconds == s,
                                    onClick = { onAutoFlipSeconds(s) },
                                    label = { Text("$s ثانية") }
                                )
                            }
                        }
                        Text("اتجاه التقليب", style = MaterialTheme.typography.titleSmall, color = p.text)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = settings.autoFlipNext, onClick = { onAutoFlipNext(true) },
                                label = { Text("للصفحة التالية") })
                            FilterChip(selected = !settings.autoFlipNext, onClick = { onAutoFlipNext(false) },
                                label = { Text("للصفحة السابقة") })
                        }
                    }
                }

                OutlinedButton(
                    onClick = { confirmReset = true },
                    border = BorderStroke(1.dp, p.gold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text("إعادة الإعدادات الافتراضية", color = p.text) }
                Spacer(Modifier.height(8.dp))
            }
        }

        if (confirmReset) {
            AlertDialog(
                onDismissRequest = { confirmReset = false },
                title = { Text("إعادة الإعدادات الافتراضية") },
                text = { Text("ستعود إعدادات المصحف إلى قيمها الأصلية. لن تتأثر علاماتك ولا مفضلتك ولا موضع قراءتك.") },
                confirmButton = { TextButton(onClick = { confirmReset = false; onResetDefaults() }) { Text("إعادة") } },
                dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("إلغاء") } }
            )
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(150.dp)
            .background(Brush.verticalGradient(listOf(HeaderTop, HeaderBottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val ax = size.width / 2
            val half = 70.dp.toPx()
            val arch = Path().apply {
                moveTo(ax - half, size.height * 0.55f)
                quadraticTo(ax - half, size.height * 0.16f, ax, size.height * 0.05f)
                quadraticTo(ax + half, size.height * 0.16f, ax + half, size.height * 0.55f)
            }
            drawPath(arch, GoldSoft.copy(alpha = 0.6f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(GoldSoft.copy(alpha = 0.7f), 1.5.dp.toPx(), Offset(size.width * 0.15f, size.height * 0.2f))
            drawCircle(GoldSoft.copy(alpha = 0.7f), 1.5.dp.toPx(), Offset(size.width * 0.85f, size.height * 0.3f))
        }
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Ivory)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("إعدادات المصحف", style = MaterialTheme.typography.headlineSmall, color = Ivory)
            Text("خصص تجربة قراءتك حسب رغبتك", style = MaterialTheme.typography.bodyMedium, color = GoldSoft)
        }
    }
}

@Composable
private fun Section(
    title: String, subtitle: String, p: QuranPalette,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp), color = p.card,
        border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = p.gold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            content()
        }
    }
}

@Composable
private fun ThemeCard(t: MushafReaderTheme, selected: Boolean, p: QuranPalette, modifier: Modifier, onClick: () -> Unit) {
    val brush = when (t) {
        MushafReaderTheme.SYSTEM -> Brush.horizontalGradient(listOf(Color(0xFFFFFCF5), Color(0xFF242D27)))
        MushafReaderTheme.PAPER -> Brush.horizontalGradient(listOf(Color(0xFFFFFCF5), Color(0xFFFFFCF5)))
        MushafReaderTheme.WARM -> Brush.horizontalGradient(listOf(Color(0xFFFFF2D8), Color(0xFFFFF2D8)))
        MushafReaderTheme.NIGHT -> Brush.horizontalGradient(listOf(Color(0xFF242D27), Color(0xFF242D27)))
    }
    Surface(
        onClick = onClick, shape = RoundedCornerShape(16.dp),
        color = if (selected) p.chip else p.card,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) p.gold else p.border),
        modifier = modifier.heightIn(min = 112.dp)
    ) {
        Column(
            Modifier.padding(8.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(width = 48.dp, height = 60.dp).clip(RoundedCornerShape(8.dp)).background(brush))
            Text(t.label, style = MaterialTheme.typography.labelSmall, color = p.text, textAlign = TextAlign.Center)
            if (selected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "محدد", tint = p.gold, modifier = Modifier.size(18.dp))
            } else {
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun SelectCard(
    title: String, hint: String, icon: ImageVector, selected: Boolean, enabled: Boolean,
    p: QuranPalette, modifier: Modifier, onClick: () -> Unit
) {
    Surface(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(18.dp),
        color = if (selected) p.chip else p.card,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) p.gold else p.border),
        modifier = modifier.heightIn(min = 96.dp).alpha(if (enabled) 1f else 0.5f)
    ) {
        Box {
            Column(
                Modifier.padding(14.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = p.gold, modifier = Modifier.size(28.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = p.text, textAlign = TextAlign.Center)
                Text(hint, style = MaterialTheme.typography.bodySmall, color = p.muted, textAlign = TextAlign.Center)
            }
            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle, contentDescription = "محدد", tint = p.gold,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector, title: String, hint: String, checked: Boolean,
    p: QuranPalette, onChecked: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = p.gold)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = p.text)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
