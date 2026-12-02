package com.rafiq.quran.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.data.PrayerTimes
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.TextStyle
import java.time.temporal.ChronoField
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// كل القيم تُمرَّر من بيانات المشروع الفعلية. لا نص ديني ولا أرقام مكتوبة هنا.
data class HomeAyah(val text: String, val surahName: String, val ayah: Int)
data class HomeDhikr(val text: String, val source: String?)
data class HomeLastRead(val surahName: String, val ayah: Int, val page: Int)

/** صلاة واحدة كما تأتي من PrayerTimes: الاسم والوقت HH:mm. */
data class HomePrayer(val name: String, val time: String, val isNext: Boolean)

/** الصلاة القادمة: الاسم والوقت والمتبقي بالمللي ثانية (من findNextPrayer). */
data class HomeNextPrayer(val name: String, val time: String, val remainingMillis: Long)

sealed interface HomeSection<out T> {
    data object Loading : HomeSection<Nothing>
    data object Unavailable : HomeSection<Nothing>
    data class Ready<T>(val value: T) : HomeSection<T>
}

private val HeroTop = Color(0xFF0E2A22)
private val HeroBottom = Color(0xFF1C4A3B)
private val HeroGold = Color(0xFFD4B87C)
private val Ivory = Color(0xFFF6F1E5)

private val HijriMonths = listOf(
    "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
    "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
)

/** التاريخ من الجهاز. على Android 24 و25 لا يتوفر java.time فيُعاد null للهجري ويُحسب الميلادي بـ Calendar. */
fun todayTexts(): Pair<String?, String> {
    val ar = Locale("ar")
    return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        val today = LocalDate.now(ZoneId.systemDefault())
        val greg = "${today.dayOfMonth} ${today.month.getDisplayName(TextStyle.FULL, ar)} ${today.year} م"
        val hijri = try {
            val h = HijrahDate.from(today)
            "${h.get(ChronoField.DAY_OF_MONTH)} ${HijriMonths[h.get(ChronoField.MONTH_OF_YEAR) - 1]} ${h.get(ChronoField.YEAR)} هـ"
        } catch (e: Exception) {
            null
        }
        hijri to greg
    } else {
        val cal = java.util.Calendar.getInstance()
        val months = listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        null to "${cal.get(java.util.Calendar.DAY_OF_MONTH)} ${months[cal.get(java.util.Calendar.MONTH)]} ${cal.get(java.util.Calendar.YEAR)} م"
    }
}

fun formatCountdown(millis: Long): Triple<String, String, String> {
    val total = (millis / 1000).coerceAtLeast(0)
    return Triple("%02d".format(total / 3600), "%02d".format((total % 3600) / 60), "%02d".format(total % 60))
}

/**
 * نفس ترتيب وحساب الصلاة القادمة في PrayerPage.kt.
 * دالة findNextPrayer هناك خاصة بملفها، لذلك لا يمكن استدعاؤها من RafiqApp دون تعديل PrayerPage.
 */
fun findHomeNextPrayer(times: PrayerTimes, nowMillis: Long): HomeNextPrayer? {
    val timeZone = TimeZone.getTimeZone(times.timezone)
    val candidates = listOf(
        "الفجر" to times.fajr,
        "الظهر" to times.dhuhr,
        "العصر" to times.asr,
        "المغرب" to times.maghrib,
        "العشاء" to times.isha
    )
    for ((name, time) in candidates) {
        val pieces = time.split(":")
        if (pieces.size != 2) continue
        val hour = pieces[0].toIntOrNull() ?: continue
        val minute = pieces[1].toIntOrNull() ?: continue
        val candidate = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis > nowMillis) {
            return HomeNextPrayer(name, time, candidate.timeInMillis - nowMillis)
        }
    }
    val fajr = times.fajr.split(":")
    if (fajr.size != 2) return null
    val fajrHour = fajr[0].toIntOrNull() ?: return null
    val fajrMinute = fajr[1].toIntOrNull() ?: return null
    val nextFajr = Calendar.getInstance(timeZone).apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, fajrHour)
        set(Calendar.MINUTE, fajrMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return HomeNextPrayer("الفجر", times.fajr, nextFajr.timeInMillis - nowMillis)
}

@Composable
fun HomeHubScreen(
    hijriText: String?,
    gregorianText: String,
    locationLabel: String?,
    temperatureLabel: String?,
    nextPrayer: HomeNextPrayer?,
    prayers: List<HomePrayer>,
    prayerLoading: Boolean,
    lastRead: HomeLastRead?,
    ayah: HomeSection<HomeAyah>,
    dhikr: HomeSection<HomeDhikr>,
    onNotifications: () -> Unit,
    onSettings: () -> Unit,
    onPrayerCard: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinue: () -> Unit,
    onRefreshAyah: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onCopyDhikr: (HomeDhikr) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = quranPalette()
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (dark) Brush.verticalGradient(listOf(Color(0xFF111A15), Color(0xFF111A15)))
    else Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFF3EAD3)))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState())) {
            Hero(locationLabel, temperatureLabel, onNotifications, onSettings)
            Column(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NextPrayerCard(p, dark, nextPrayer, prayerLoading, hijriText, gregorianText, onPrayerCard)
                PrayersStrip(p, dark, prayers, prayerLoading)
                QuranCard(p, dark, lastRead, onOpenQuran, onContinue)
                AyahCard(p, ayah, onRefreshAyah)
                DhikrCard(p, dark, dhikr, onOpenAzkar, onCopyDhikr)
                QuickFeatures(
                    p, dark,
                    listOf(
                        Feature("السبحة", Icons.Filled.Spa, onOpenTasbeeh),
                        Feature("الأذكار", Icons.AutoMirrored.Filled.MenuBook, onOpenAzkar),
                        Feature("القبلة", Icons.Filled.Explore, null),
                        Feature("ختمتي", Icons.Filled.Timeline, null),
                        Feature("تدبر آية", Icons.Filled.Visibility, null),
                        Feature("مشغل القرآن", Icons.Filled.PlayCircle, null)
                    )
                )
                SoonCard(p, "سلسلة الاستمرار والإنجازات")
                Text(
                    "القرآن والسبحة والبحث تعمل دون إنترنت. مواقيت الصلاة والطقس تحتاج اتصالًا.",
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun Hero(location: String?, temperature: String?, onNotifications: () -> Unit, onSettings: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(250.dp)
            .background(Brush.verticalGradient(listOf(HeroTop, HeroBottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            listOf(0.12f to 0.10f, 0.32f to 0.06f, 0.70f to 0.09f, 0.90f to 0.18f, 0.50f to 0.03f).forEach { (x, y) ->
                drawCircle(HeroGold.copy(alpha = 0.7f), radius = 1.5.dp.toPx(), center = Offset(w * x, h * y))
            }
            // هلال
            val c = Offset(w * 0.82f, h * 0.22f)
            val outer = Path().apply { addOval(Rect(c, 16.dp.toPx())) }
            val inner = Path().apply { addOval(Rect(Offset(c.x + 7.dp.toPx(), c.y - 3.dp.toPx()), 13.dp.toPx())) }
            drawPath(Path.combine(PathOperation.Difference, outer, inner), HeroGold.copy(alpha = 0.9f))
            // مسجد: قبة ومئذنتان
            val baseY = h * 0.97f
            val cx = w / 2
            val skyline = Color(0xFFF6F1E5).copy(alpha = 0.10f)
            drawRect(skyline, Offset(cx - 86.dp.toPx(), baseY - 34.dp.toPx()), androidx.compose.ui.geometry.Size(172.dp.toPx(), 34.dp.toPx()))
            drawCircle(skyline, 40.dp.toPx(), Offset(cx, baseY - 34.dp.toPx()))
            listOf(cx - 112.dp.toPx(), cx + 100.dp.toPx()).forEach { mx ->
                drawRect(skyline, Offset(mx, baseY - 94.dp.toPx()), androidx.compose.ui.geometry.Size(12.dp.toPx(), 94.dp.toPx()))
                drawCircle(skyline, 8.dp.toPx(), Offset(mx + 6.dp.toPx(), baseY - 98.dp.toPx()))
            }
            drawLine(HeroGold.copy(alpha = 0.5f), Offset(w * 0.28f, h * 0.27f), Offset(w * 0.72f, h * 0.27f),
                strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
        }
        Column(
            Modifier.align(Alignment.TopCenter).padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("رفيق القرآن", style = MaterialTheme.typography.headlineLarge, color = Ivory)
            Spacer(Modifier.height(4.dp))
            Text("نور في قلبك .. وطمأنينة في حياتك", style = MaterialTheme.typography.bodyMedium, color = HeroGold)
        }
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HeroButton(Icons.Filled.Notifications, "الإشعارات", onNotifications)
            HeroButton(Icons.Filled.Settings, "الإعدادات", onSettings)
        }
        if (location != null || temperature != null) {
            Surface(
                shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.25f),
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Cloud, contentDescription = null, tint = HeroGold, modifier = Modifier.size(16.dp))
                    Text(
                        listOfNotNull(location, temperature).joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium, color = Ivory,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = CircleShape, color = Color.Transparent,
        border = BorderStroke(1.dp, HeroGold), modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = Ivory)
        }
    }
}

@Composable
private fun GoldChip(text: String, p: QuranPalette, dark: Boolean) {
    Surface(shape = RoundedCornerShape(50), color = if (dark) p.chip else HeroBottom) {
        Text(
            text, style = MaterialTheme.typography.labelLarge,
            color = if (dark) p.gold else Ivory,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SoftCard(p: QuranPalette, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = p.card, border = BorderStroke(1.dp, p.border),
            shadowElevation = 2.dp, modifier = modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), content = content)
        }
    } else {
        Surface(shape = shape, color = p.card, border = BorderStroke(1.dp, p.border),
            shadowElevation = 2.dp, modifier = modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
private fun NextPrayerCard(
    p: QuranPalette, dark: Boolean, next: HomeNextPrayer?, loading: Boolean,
    hijri: String?, greg: String, onClick: () -> Unit
) {
    SoftCard(p, onClick = onClick) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            GoldChip("الصلاة القادمة", p, dark)
            Spacer(Modifier.height(10.dp))
            when {
                next != null -> {
                    Text("صلاة ${next.name}", style = MaterialTheme.typography.headlineSmall, color = p.text)
                    Text("في ${next.time}", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                    Spacer(Modifier.height(8.dp))
                    val (h, m, s) = formatCountdown(next.remainingMillis)
                    Surface(shape = RoundedCornerShape(18.dp), color = if (dark) p.chip else HeroBottom) {
                        Row(
                            Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CountdownUnit(s, "ثانية", dark, p)
                            Text(":", color = if (dark) p.gold else Ivory, style = MaterialTheme.typography.headlineSmall)
                            CountdownUnit(m, "دقيقة", dark, p)
                            Text(":", color = if (dark) p.gold else Ivory, style = MaterialTheme.typography.headlineSmall)
                            CountdownUnit(h, "ساعة", dark, p)
                        }
                    }
                }
                loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.gold)
                else -> Text(
                    "مواقيت الصلاة غير متاحة الآن. اختر موقعك واتصل بالإنترنت لتحميلها.",
                    style = MaterialTheme.typography.bodyMedium, color = p.muted, textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = p.border)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text(greg, style = MaterialTheme.typography.bodyMedium, color = p.text)
                if (hijri != null) Text(hijri, style = MaterialTheme.typography.bodyMedium, color = p.text)
            }
        }
    }
}

@Composable
private fun CountdownUnit(value: String, label: String, dark: Boolean, p: QuranPalette) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = if (dark) p.text else Ivory)
        Text(label, style = MaterialTheme.typography.labelSmall, color = HeroGold)
    }
}

private fun prayerIcon(name: String): ImageVector = when (name) {
    "الفجر" -> Icons.Filled.WbTwilight
    "الظهر" -> Icons.Filled.WbSunny
    "العصر" -> Icons.Filled.WbSunny
    "المغرب" -> Icons.Filled.WbTwilight
    "العشاء" -> Icons.Filled.NightsStay
    else -> Icons.Filled.Mosque
}

@Composable
private fun PrayersStrip(p: QuranPalette, dark: Boolean, prayers: List<HomePrayer>, loading: Boolean) {
    SoftCard(p) {
        if (prayers.isEmpty()) {
            Text(
                if (loading) "جارٍ تحميل المواقيت…" else "المواقيت غير متاحة",
                color = p.muted, style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                prayers.forEach { pr ->
                    Column(
                        Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            prayerIcon(pr.name), contentDescription = null,
                            tint = if (pr.isNext) p.gold else p.muted, modifier = Modifier.size(26.dp)
                        )
                        Text(pr.name, style = MaterialTheme.typography.labelMedium,
                            color = if (pr.isNext) p.gold else p.text)
                        Text(pr.time, style = MaterialTheme.typography.bodySmall,
                            color = if (pr.isNext) p.gold else p.muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranCard(p: QuranPalette, dark: Boolean, last: HomeLastRead?, onOpen: () -> Unit, onContinue: () -> Unit) {
    val buttonBg = if (dark) p.gold else Ivory
    val buttonFg = if (dark) Color(0xFF14231B) else HeroBottom
    Surface(shape = RoundedCornerShape(26.dp), color = HeroBottom, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("القرآن الكريم", style = MaterialTheme.typography.headlineSmall, color = Ivory)
            Text("اقرأ وتأمّل .. واطمئن قلبك", style = MaterialTheme.typography.bodyMedium, color = Ivory.copy(alpha = 0.8f))
            if (last != null) {
                Text("آخر موضع: ${last.surahName} • الآية ${last.ayah} • صفحة ${last.page}",
                    style = MaterialTheme.typography.bodySmall, color = HeroGold)
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = if (last == null) onOpen else onContinue,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonBg, contentColor = buttonFg),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text(if (last == null) "ابدأ القراءة" else "متابعة القراءة") }
        }
    }
}

@Composable
private fun AyahCard(p: QuranPalette, state: HomeSection<HomeAyah>, onRefresh: () -> Unit) {
    SoftCard(p) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("آية عشوائية", style = MaterialTheme.typography.titleSmall, color = p.gold, modifier = Modifier.weight(1f))
            IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Refresh, contentDescription = "آية أخرى", tint = p.gold)
            }
        }
        when (state) {
            HomeSection.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.gold)
            HomeSection.Unavailable -> Text("بيانات الآيات غير متاحة حاليًا", color = p.muted)
            is HomeSection.Ready -> {
                Text(
                    "﴿ ${state.value.text} ﴾",
                    style = MaterialTheme.typography.titleLarge.copy(lineHeight = 42.sp),
                    color = p.text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text("${state.value.surahName} : ${state.value.ayah}",
                    style = MaterialTheme.typography.bodyMedium, color = p.muted,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DhikrCard(
    p: QuranPalette, dark: Boolean, state: HomeSection<HomeDhikr>,
    onOpenAzkar: () -> Unit, onCopy: (HomeDhikr) -> Unit
) {
    SoftCard(p) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            GoldChip("ذكر اليوم", p, dark)
            Spacer(Modifier.height(10.dp))
            when (state) {
                HomeSection.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.gold)
                HomeSection.Unavailable -> Text("قيد التجهيز", color = p.muted, style = MaterialTheme.typography.bodyMedium)
                is HomeSection.Ready -> {
                    Text(state.value.text, style = MaterialTheme.typography.headlineSmall,
                        color = p.text, textAlign = TextAlign.Center)
                    state.value.source?.takeIf { it.isNotBlank() }?.let {
                        Text("المصدر: $it", style = MaterialTheme.typography.labelMedium, color = p.muted)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onCopy(state.value) }) { Text("نسخ", color = p.gold) }
                        TextButton(onClick = onOpenAzkar) { Text("المزيد من الأذكار", color = p.gold) }
                    }
                }
            }
        }
    }
}

private data class Feature(val title: String, val icon: ImageVector, val onClick: (() -> Unit)?)

@Composable
private fun QuickFeatures(p: QuranPalette, dark: Boolean, items: List<Feature>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("الميزات السريعة", style = MaterialTheme.typography.titleMedium, color = p.text)
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { f ->
                    Surface(
                        onClick = f.onClick ?: {}, enabled = f.onClick != null,
                        shape = RoundedCornerShape(18.dp), color = p.card,
                        border = BorderStroke(1.dp, p.border), shadowElevation = 1.dp,
                        modifier = Modifier.weight(1f).heightIn(min = 96.dp)
                            .alpha(if (f.onClick == null) 0.55f else 1f)
                    ) {
                        Column(
                            Modifier.padding(10.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
                        ) {
                            Icon(f.icon, contentDescription = null,
                                tint = if (dark) p.gold else HeroBottom, modifier = Modifier.size(30.dp))
                            Text(f.title, style = MaterialTheme.typography.labelLarge, color = p.text,
                                textAlign = TextAlign.Center, maxLines = 2)
                            if (f.onClick == null) {
                                Text("قريبًا", style = MaterialTheme.typography.labelSmall, color = p.muted)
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
private fun SoonCard(p: QuranPalette, title: String) {
    Surface(
        shape = RoundedCornerShape(16.dp), color = p.chip,
        modifier = Modifier.fillMaxWidth().alpha(0.7f)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = p.text, modifier = Modifier.weight(1f))
            Text("قريبًا", style = MaterialTheme.typography.labelMedium, color = p.muted)
        }
    }
}
