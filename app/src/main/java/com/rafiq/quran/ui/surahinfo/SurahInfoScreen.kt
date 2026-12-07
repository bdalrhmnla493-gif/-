package com.rafiq.quran.ui.surahinfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette

// الحقول الأساسية تأتي من بيانات المشروع (mushaf-page-metadata.json / QuranRepository).
// الحقول الاختيارية (ترتيب النزول، سبب التسمية، النبذة) تُعرض فقط إذا توفر لها مصدر موثق،
// ولا يُولَّد لها أي محتوى هنا.
data class SurahInfo(
    val number: Int,
    val name: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val startPage: Int,
    val startJuz: Int,
    val revelationOrder: Int? = null,
    val nameReason: String? = null,
    val summary: String? = null,
    val sourceName: String? = null
)

sealed interface SurahInfoState {
    data object Loading : SurahInfoState
    data class Ready(val info: SurahInfo) : SurahInfoState
    data class Error(val message: String) : SurahInfoState
}

@Composable
fun SurahInfoScreen(
    state: SurahInfoState,
    onOpenSurah: (SurahInfo) -> Unit,
    onOpenTafsir: (SurahInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        when (state) {
            SurahInfoState.Loading -> Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), Alignment.Center) {
                CircularProgressIndicator(color = p.gold)
            }
            is SurahInfoState.Error -> Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), Alignment.Center) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
            }
            is SurahInfoState.Ready -> InfoContent(state.info, onOpenSurah, onOpenTafsir, modifier)
        }
    }
}

@Composable
private fun InfoContent(
    info: SurahInfo,
    onOpenSurah: (SurahInfo) -> Unit,
    onOpenTafsir: (SurahInfo) -> Unit,
    modifier: Modifier
) {
    val p = quranPalette()
    Column(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("سورة ${info.name}", style = MaterialTheme.typography.headlineSmall, color = p.text)

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = p.card,
            border = BorderStroke(1.dp, p.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoRow("رقم السورة", info.number.toString(), p)
                InfoRow("عدد الآيات", info.ayahCount.toString(), p)
                InfoRow("النوع", if (info.isMakki) "مكية" else "مدنية", p)
                InfoRow("صفحة البداية", info.startPage.toString(), p)
                InfoRow("الجزء", info.startJuz.toString(), p)
                info.revelationOrder?.let { InfoRow("ترتيب النزول", it.toString(), p) }
            }
        }

        info.nameReason?.takeIf { it.isNotBlank() }?.let {
            InfoSection("سبب التسمية", it, info.sourceName, p)
        }
        info.summary?.takeIf { it.isNotBlank() }?.let {
            InfoSection("نبذة عن السورة", it, info.sourceName, p)
        }

        Button(
            onClick = { onOpenSurah(info) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = p.green, contentColor = p.onGreen),
            border = if (p.dark) BorderStroke(1.dp, p.focus) else null,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("فتح السورة في المصحف")
        }
        OutlinedButton(
            onClick = { onOpenTafsir(info) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("التفسير")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, p: QuranPalette) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = p.muted,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = MaterialTheme.typography.titleMedium, color = p.text)
    }
}

@Composable
private fun InfoSection(title: String, body: String, source: String?, p: QuranPalette) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.border),
        modifier = Modifier.fillMaxWidth()
    ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = p.gold)
        Text(body, style = MaterialTheme.typography.bodyLarge, color = p.text)
        source?.takeIf { it.isNotBlank() }?.let {
            Text(
                "المصدر: $it",
                style = MaterialTheme.typography.labelMedium,
                color = p.muted
            )
        }
    }
    }
}
