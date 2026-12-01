package com.rafiq.quran.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette
import kotlin.math.roundToInt

enum class MushafTheme(val label: String, val hint: String) {
    SYSTEM("حسب الجهاز", "يتبع مظهر هاتفك"),
    PAPER_LIGHT("ورقي فاتح", "خلفية ورقية فاتحة"),
    PAPER_WARM("ورقي دافئ", "درجة دافئة مريحة للعين"),
    DARK("داكن", "للقراءة ليلًا")
}

enum class MushafNavMode(val label: String, val hint: String) {
    VERTICAL("تمرير رأسي مستمر", "الصفحات متتابعة، تسحب لأعلى وأسفل"),
    HORIZONTAL("تقليب أفقي", "صفحة بعد صفحة بالسحب")
}

enum class MushafPagesLayout(val label: String, val hint: String) {
    SINGLE("صفحة واحدة", "في كل الأوضاع"),
    DOUBLE("صفحتان متجاورتان", "عند تدوير الهاتف أفقيًا")
}

enum class MushafFlipDirection(val label: String) {
    RTL("من اليمين إلى اليسار"),
    LTR("من اليسار إلى اليمين")
}

data class MushafSettings(
    val theme: MushafTheme,
    val showFrame: Boolean,
    val navMode: MushafNavMode,
    val pagesLayout: MushafPagesLayout,
    val fullscreen: Boolean,
    val keepScreenOn: Boolean,
    val autoFlip: Boolean,
    val autoFlipSeconds: Int,
    val flipDirection: MushafFlipDirection
)

/** واجهة فقط: تُحفظ القيم عبر onChange في نفس مخزن الإعدادات الحالي دون فقد القيم القديمة. */
@Composable
fun MushafSettingsScreen(
    settings: MushafSettings,
    verticalAvailable: Boolean,
    onChange: (MushafSettings) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    var confirmReset by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("إعدادات المصحف", style = MaterialTheme.typography.headlineSmall, color = p.text)

            SettingsCard("مظهر القراءة", p) {
                MushafTheme.entries.forEach { t ->
                    OptionRow(t.label, t.hint, settings.theme == t, true, p) { onChange(settings.copy(theme = t)) }
                }
                SwitchRow("إظهار إطار الصفحة", settings.showFrame, p) { onChange(settings.copy(showFrame = it)) }
            }

            SettingsCard("طريقة التنقل", p) {
                MushafNavMode.entries.forEach { m ->
                    val enabled = m != MushafNavMode.VERTICAL || verticalAvailable
                    OptionRow(
                        m.label,
                        if (enabled) m.hint else "قريبًا",
                        settings.navMode == m, enabled, p
                    ) { onChange(settings.copy(navMode = m)) }
                }
            }

            SettingsCard("طريقة عرض الصفحات", p) {
                MushafPagesLayout.entries.forEach { l ->
                    OptionRow(l.label, l.hint, settings.pagesLayout == l, true, p) {
                        onChange(settings.copy(pagesLayout = l))
                    }
                }
            }

            SettingsCard("تجربة القراءة", p) {
                SwitchRow("وضع القراءة بملء الشاشة", settings.fullscreen, p) { onChange(settings.copy(fullscreen = it)) }
                SwitchRow("إبقاء الشاشة مضاءة", settings.keepScreenOn, p) { onChange(settings.copy(keepScreenOn = it)) }
            }

            SettingsCard("التقليب التلقائي", p) {
                SwitchRow("تشغيل التقليب التلقائي", settings.autoFlip, p) { onChange(settings.copy(autoFlip = it)) }
                if (settings.autoFlip) {
                    Text(
                        "المدة بين الصفحات: ${settings.autoFlipSeconds} ثانية",
                        style = MaterialTheme.typography.bodyMedium, color = p.text
                    )
                    Slider(
                        value = settings.autoFlipSeconds.toFloat(),
                        onValueChange = { onChange(settings.copy(autoFlipSeconds = it.roundToInt())) },
                        valueRange = 5f..120f
                    )
                    MushafFlipDirection.entries.forEach { d ->
                        OptionRow(d.label, null, settings.flipDirection == d, true, p) {
                            onChange(settings.copy(flipDirection = d))
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("إعادة الإعدادات الافتراضية") }
        }

        if (confirmReset) {
            AlertDialog(
                onDismissRequest = { confirmReset = false },
                title = { Text("إعادة الإعدادات الافتراضية") },
                text = { Text("ستعود كل إعدادات المصحف إلى قيمها الأصلية. هل تريد المتابعة؟") },
                confirmButton = {
                    TextButton(onClick = { confirmReset = false; onResetDefaults() }) { Text("إعادة") }
                },
                dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("إلغاء") } }
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, p: QuranPalette, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp), color = p.card,
        border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = p.gold)
            content()
        }
    }
}

@Composable
private fun OptionRow(
    label: String, hint: String?, selected: Boolean, enabled: Boolean,
    p: QuranPalette, onClick: () -> Unit
) {
    Surface(
        onClick = onClick, enabled = enabled,
        shape = RoundedCornerShape(14.dp), color = if (selected) p.chip else p.card,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) p.gold else p.border),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).alpha(if (enabled) 1f else 0.5f)
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RadioButton(selected = selected, onClick = null)
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyLarge, color = p.text)
                hint?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = p.muted) }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, p: QuranPalette, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = p.text, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
