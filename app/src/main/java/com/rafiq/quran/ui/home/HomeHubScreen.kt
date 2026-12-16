package com.rafiq.quran.ui.home

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.data.PrayerTimes
import com.rafiq.quran.data.PrayerTimesHomeSupport
import com.rafiq.quran.data.PrayerTimesAvailability
import com.rafiq.quran.ui.theme.QuranPalette
import com.rafiq.quran.ui.theme.quranPalette
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// تُمرَّر البيانات إلى الرئيسية من المستودعات الحالية، ولا تُخزّن النصوص الدينية داخل عناصر الواجهة.
data class HomeAyah(val text: String, val surahName: String, val ayah: Int)
data class HomeDhikr(val text: String, val source: String?)
data class HomeLastRead(val surahName: String, val ayah: Int, val page: Int)
data class HomePrayer(val name: String, val time: String, val isNext: Boolean)
data class HomeNextPrayer(val name: String, val time: String, val remainingMillis: Long)

sealed interface HomeSection<out T> {
    data object Loading : HomeSection<Nothing>
    data object Unavailable : HomeSection<Nothing>
    data class Ready<T>(val value: T) : HomeSection<T>
}

private val HeroTop = Color(0xFF0F3026)
private val HeroBottom = Color(0xFF1D4A3A)
private val HeroGold = Color(0xFFD4B779)
private val Ivory = Color(0xFFF4EBDD)

private val HijriMonths = listOf(
    "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
    "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
)

/** التاريخ من الجهاز والمنطقة الزمنية المحلية؛ لا يُستخدم تاريخ ثابت داخل الواجهة. */
fun todayTexts(): Pair<String?, String> {
    val ar = Locale("ar")
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val today = java.time.LocalDate.now(java.time.ZoneId.systemDefault())
        val greg = today.dayOfMonth.toString() + " " +
            today.month.getDisplayName(java.time.format.TextStyle.FULL, ar) + " " +
            today.year + " م"
        val hijri = try {
            val h = java.time.chrono.HijrahDate.from(today)
            h.get(java.time.temporal.ChronoField.DAY_OF_MONTH).toString() + " " +
                HijriMonths[h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR) - 1] + " " +
                h.get(java.time.temporal.ChronoField.YEAR) + " هـ"
        } catch (_: Exception) {
            null
        }
        hijri to greg
    } else {
        val cal = Calendar.getInstance()
        val months = listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        null to (
            cal.get(Calendar.DAY_OF_MONTH).toString() + " " +
                months[cal.get(Calendar.MONTH)] + " " +
                cal.get(Calendar.YEAR) + " م"
            )
    }
}

fun formatCountdown(millis: Long): Triple<String, String, String> {
    val total = (millis / 1000).coerceAtLeast(0)
    return Triple(
        "%02d".format(total / 3600),
        "%02d".format((total % 3600) / 60),
        "%02d".format(total % 60)
    )
}

/** تحديد الصلاة القادمة وفق المنطقة الزمنية المرفقة مع بيانات المواقيت. */
fun findHomeNextPrayer(times: PrayerTimes, nowMillis: Long): HomeNextPrayer? {
    val next = PrayerTimesHomeSupport.findNextPrayer(times, nowMillis) ?: return null
    return HomeNextPrayer(next.name, next.time, next.remainingMillis)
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
    prayerSourceLabel: String?,
    prayerDataStatus: String?,
    prayerDataState: PrayerTimesAvailability,
    prayerErrorMessage: String?,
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
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(p.bg),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HomeHero(
                    hijriText = hijriText,
                    gregorianText = gregorianText,
                    locationLabel = locationLabel,
                    onNotifications = onNotifications,
                    onSettings = onSettings
                )
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrayerSummaryCard(
                        palette = p,
                        nextPrayer = nextPrayer,
                        prayers = prayers,
                        loading = prayerLoading,
                        sourceLabel = prayerSourceLabel,
                        dataStatus = prayerDataStatus,
                        dataState = prayerDataState,
                        errorMessage = prayerErrorMessage,
                        locationLabel = locationLabel,
                        onClick = onPrayerCard
                    )
                    QuranJourneyCard(
                        palette = p,
                        lastRead = lastRead,
                        onContinue = if (lastRead == null) onOpenQuran else onContinue,
                        onIndex = onOpenQuran
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(Modifier.weight(1f)) {
                            AyahCard(palette = p, state = ayah, onRefresh = onRefreshAyah)
                        }
                        Box(Modifier.weight(1f)) {
                            DhikrCard(
                                palette = p,
                                state = dhikr,
                                onOpenAzkar = onOpenAzkar,
                                onCopy = onCopyDhikr
                            )
                        }
                    }
                    TimeBasedAdhkarCard(palette = p, onOpenAzkar = onOpenAzkar)
                    ToolsSection(
                        palette = p,
                        onOpenQuran = onOpenQuran,
                        onOpenAzkar = onOpenAzkar,
                        onOpenTasbeeh = onOpenTasbeeh
                    )
                    VerifiedContentStatusCard(palette = p)
                    RafiqAssistantCard(palette = p, onSettings = onSettings)
                    Text(
                        "القرآن والبيانات المحلية المتاحة تستمر دون اتصال. تحديث المواقيت والبيانات الخارجية يحتاج إلى الإنترنت.",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHero(
    hijriText: String?,
    gregorianText: String,
    locationLabel: String?,
    onNotifications: () -> Unit,
    onSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(222.dp)
            .background(Brush.verticalGradient(listOf(HeroTop, HeroBottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val skyline = Color(0xFFF3E4C7).copy(alpha = 0.13f)
            val baseY = h * 0.98f

            // هندسة مسجد زخرفية خفيفة، مرسومة محليًا دون صورة غير موثقة الترخيص.
            drawRect(skyline, Offset(w * 0.18f, baseY - h * 0.20f), Size(w * 0.64f, h * 0.20f))
            drawCircle(skyline, w * 0.095f, Offset(w * 0.50f, baseY - h * 0.20f))
            drawCircle(HeroTop, w * 0.095f, Offset(w * 0.50f, baseY - h * 0.26f))
            drawCircle(skyline, w * 0.055f, Offset(w * 0.31f, baseY - h * 0.16f))
            drawCircle(skyline, w * 0.055f, Offset(w * 0.69f, baseY - h * 0.16f))

            listOf(0.22f, 0.78f).forEach { x ->
                val mx = w * x
                drawRoundRect(
                    skyline,
                    Offset(mx - 5.dp.toPx(), baseY - h * 0.56f),
                    Size(10.dp.toPx(), h * 0.56f),
                    CornerRadius(5.dp.toPx())
                )
                drawCircle(skyline, 6.dp.toPx(), Offset(mx, baseY - h * 0.58f))
                drawLine(
                    HeroGold.copy(alpha = 0.42f),
                    Offset(mx, baseY - h * 0.65f),
                    Offset(mx, baseY - h * 0.58f),
                    1.dp.toPx()
                )
            }

            // نجوم صغيرة وهلال زخرفي.
            listOf(0.08f to 0.28f, 0.16f to 0.12f, 0.62f to 0.20f, 0.90f to 0.30f).forEach { (x, y) ->
                drawCircle(HeroGold.copy(alpha = 0.58f), 1.5.dp.toPx(), Offset(w * x, h * y))
            }
            val cx = w * 0.82f
            val cy = h * 0.29f
            drawCircle(HeroGold.copy(alpha = 0.92f), 17.dp.toPx(), Offset(cx, cy))
            drawCircle(HeroTop, 15.dp.toPx(), Offset(cx + 8.dp.toPx(), cy - 4.dp.toPx()))
        }

        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, HeroGold),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Mosque,
                            contentDescription = "شعار رفيق القرآن",
                            tint = HeroGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column {
                    Text(
                        "رفيق القرآن",
                        style = MaterialTheme.typography.titleLarge,
                        color = Ivory,
                        fontWeight = FontWeight.Bold
                    )
                    Text("رفيقك في يومك", style = MaterialTheme.typography.labelMedium, color = HeroGold)
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Filled.NightsStay,
                    contentDescription = null,
                    tint = HeroGold,
                    modifier = Modifier.size(30.dp)
                )
                HeroIconButton(Icons.Filled.Notifications, "الإشعارات", onNotifications)
                HeroIconButton(Icons.Filled.Settings, "الإعدادات", onSettings)
            }
            Spacer(Modifier.height(26.dp))
            Text(
                "السلام عليكم",
                style = MaterialTheme.typography.headlineMedium,
                color = Ivory,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(5.dp))
            val dates = listOfNotNull(gregorianText, hijriText).joinToString("  •  ")
            Text(
                dates,
                style = MaterialTheme.typography.labelMedium,
                color = Ivory.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            if (!locationLabel.isNullOrBlank()) {
                Text(
                    locationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = HeroGold,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(42.dp)) {
        Icon(icon, contentDescription = description, tint = Ivory, modifier = Modifier.size(25.dp))
    }
}

@Composable
private fun HomeCard(
    palette: QuranPalette,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun PrayerSummaryCard(
    palette: QuranPalette,
    nextPrayer: HomeNextPrayer?,
    prayers: List<HomePrayer>,
    loading: Boolean,
    sourceLabel: String?,
    dataStatus: String?,
    dataState: PrayerTimesAvailability,
    errorMessage: String?,
    locationLabel: String?,
    onClick: () -> Unit
) {
    HomeCard(palette) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("الصلاة القادمة", color = palette.green, style = MaterialTheme.typography.labelLarge)
            if (nextPrayer != null) {
                Text(
                    nextPrayer.name,
                    color = palette.green,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                val time = formatCountdown(nextPrayer.remainingMillis)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (palette.dark) palette.chip else Color(0xFFF3E7CF)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null, tint = palette.gold)
                        Text(
                            time.first + ":" + time.second + ":" + time.third,
                            color = palette.text,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text("متبقي", color = palette.muted, style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                Text(
                    if (loading) "جارٍ تحميل المواقيت…" else "حدد مدينتك لعرض مواقيت الصلاة",
                    color = palette.text,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                if (!loading && !locationLabel.isNullOrBlank()) {
                    Text("لا تتوفر بيانات صالحة لهذا اليوم حاليًا.", color = palette.muted, style = MaterialTheme.typography.bodySmall)
                }
                if (loading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(0.72f),
                        color = palette.green
                    )
                }
            }
        }

        HorizontalDivider(color = palette.border.copy(alpha = 0.55f))

        val names = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            names.forEach { name ->
                val prayer = prayers.firstOrNull { it.name == name }
                val selected = prayer?.isNext == true
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) palette.selected else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, palette.green.copy(alpha = 0.5f)) else null,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            prayerIcon(name),
                            contentDescription = if (selected) "الصلاة القادمة: " + name else name,
                            tint = if (selected) palette.green else palette.gold,
                            modifier = Modifier.size(23.dp)
                        )
                        Text(
                            name,
                            color = palette.text,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            prayer?.time ?: "—",
                            color = if (selected) palette.green else palette.muted,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                        if (selected) {
                            Text("القادمة", color = palette.green, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Text(
            when (dataState) {
                PrayerTimesAvailability.FRESH -> "Fresh • تم جلب المواقيت من المصدر."
                PrayerTimesAvailability.CACHED -> "Cached • بيانات مخزنة وليست تحديثًا مباشرًا."
                PrayerTimesAvailability.UNAVAILABLE -> "Unavailable • لا توجد بيانات صالحة حاليًا."
            },
            color = palette.muted,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (prayers.isNotEmpty()) {
            sourceLabel?.let {
                Text(
                    it,
                    color = palette.muted,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        dataStatus?.let {
            Text(
                it,
                color = palette.muted,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        errorMessage?.let {
            Text(
                it,
                color = palette.gold,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.green,
                contentColor = palette.onGreen
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("عرض مواقيت الصلاة كاملة")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(17.dp))
        }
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
private fun QuranJourneyCard(
    palette: QuranPalette,
    lastRead: HomeLastRead?,
    onContinue: () -> Unit,
    onIndex: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1.2f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "رحلتك مع القرآن",
                    color = palette.green,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("أكمل من حيث وصلت", color = palette.muted, style = MaterialTheme.typography.bodyMedium)
                if (lastRead != null) {
                    Text(
                        "آخر موضع محفوظ: " + lastRead.surahName +
                            " • الآية " + lastRead.ayah + " • الصفحة " + lastRead.page,
                        color = palette.text,
                        style = MaterialTheme.typography.labelSmall
                    )
                } else {
                    Text(
                        "لم يتم حفظ موضع قراءة بعد",
                        color = palette.muted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.green,
                        contentColor = palette.onGreen
                    ),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 7.dp),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Text(if (lastRead == null) "ابدأ القراءة" else "متابعة القراءة")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.ArrowBack, null, modifier = Modifier.size(15.dp))
                }
                TextButton(onClick = onIndex, contentPadding = PaddingValues(0.dp)) {
                    Text("فتح فهرس القرآن", color = palette.green, style = MaterialTheme.typography.labelMedium)
                }
            }
            Box(
                modifier = Modifier.weight(0.85f).height(134.dp),
                contentAlignment = Alignment.Center
            ) {
                MushafIllustration(palette)
            }
        }
    }
}

@Composable
private fun MushafIllustration(palette: QuranPalette) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val page = Color(0xFFFFF8E9)
        val pageEdge = Color(0xFFC8AE7E)
        val stand = Color(0xFF79502D)
        val cx = w / 2f
        val top = h * 0.18f
        val bottom = h * 0.64f
        val middle = cx

        // حامل خشبي مبسط أسفل المصحف.
        val standPath = Path().apply {
            moveTo(w * 0.08f, h * 0.70f)
            lineTo(w * 0.91f, h * 0.70f)
            lineTo(w * 0.78f, h * 0.78f)
            lineTo(w * 0.22f, h * 0.78f)
            close()
        }
        drawPath(standPath, stand)
        drawLine(stand, Offset(w * 0.27f, h * 0.76f), Offset(w * 0.43f, h * 0.98f), 5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(stand, Offset(w * 0.73f, h * 0.76f), Offset(w * 0.57f, h * 0.98f), 5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(stand.copy(alpha = 0.75f), Offset(w * 0.23f, h * 0.70f), Offset(w * 0.77f, h * 0.70f), 2.dp.toPx())

        val leftPage = Path().apply {
            moveTo(middle, top + h * 0.08f)
            quadraticTo(w * 0.29f, top - h * 0.04f, w * 0.08f, top + h * 0.05f)
            lineTo(w * 0.17f, bottom)
            quadraticTo(w * 0.36f, bottom - h * 0.04f, middle, bottom + h * 0.02f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(middle, top + h * 0.08f)
            quadraticTo(w * 0.71f, top - h * 0.04f, w * 0.92f, top + h * 0.05f)
            lineTo(w * 0.83f, bottom)
            quadraticTo(w * 0.64f, bottom - h * 0.04f, middle, bottom + h * 0.02f)
            close()
        }
        drawPath(leftPage, page)
        drawPath(rightPage, page)
        drawPath(leftPage, pageEdge, style = Stroke(1.dp.toPx()))
        drawPath(rightPage, pageEdge, style = Stroke(1.dp.toPx()))
        drawLine(pageEdge, Offset(middle, top + h * 0.08f), Offset(middle, bottom + h * 0.02f), 1.2.dp.toPx())

        // زخرفة هامشية مجردة فقط؛ لا يُنشأ نص قرآني داخل الرسم.
        repeat(4) { index ->
            val y = top + h * (0.17f + index * 0.075f)
            drawLine(pageEdge.copy(alpha = 0.52f), Offset(w * 0.20f, y), Offset(w * 0.43f, y), 0.8.dp.toPx())
            drawLine(pageEdge.copy(alpha = 0.52f), Offset(w * 0.57f, y), Offset(w * 0.80f, y), 0.8.dp.toPx())
        }
    }
}

@Composable
private fun AyahCard(
    palette: QuranPalette,
    state: HomeSection<HomeAyah>,
    onRefresh: () -> Unit
) {
    HomeCard(palette, modifier = Modifier.heightIn(min = 170.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "آية اليوم",
                color = palette.green,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRefresh, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Filled.Refresh, contentDescription = "تحديث آية اليوم", tint = palette.gold)
            }
        }
        when (state) {
            HomeSection.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = palette.green)
            HomeSection.Unavailable -> Text(
                "لا تتوفر آية اليوم حاليًا. حاول مجددًا لاحقًا.",
                color = palette.muted,
                style = MaterialTheme.typography.bodySmall
            )
            is HomeSection.Ready -> {
                Text(
                    "﴿ " + state.value.text + " ﴾",
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 30.sp),
                    color = palette.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    state.value.surahName + " • الآية " + state.value.ayah,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "التفسير غير متاح حتى يتوفر مصدر موثق",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DhikrCard(
    palette: QuranPalette,
    state: HomeSection<HomeDhikr>,
    onOpenAzkar: () -> Unit,
    onCopy: (HomeDhikr) -> Unit
) {
    HomeCard(palette, modifier = Modifier.heightIn(min = 170.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "ذكر اليوم",
                color = palette.green,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Filled.Spa, contentDescription = null, tint = palette.gold)
        }
        when (state) {
            HomeSection.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = palette.green)
            HomeSection.Unavailable -> Text(
                "لا يتوفر ذكر موثق للعرض حاليًا.",
                color = palette.muted,
                style = MaterialTheme.typography.bodySmall
            )
            is HomeSection.Ready -> {
                Text(
                    state.value.text,
                    color = palette.text,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                state.value.source?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        "المصدر: " + it,
                        color = palette.muted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { onCopy(state.value) }) {
                        Text("نسخ", color = palette.green, style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = onOpenAzkar) {
                        Text("كل الأذكار", color = palette.green, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        if (state !is HomeSection.Ready) {
            TextButton(onClick = onOpenAzkar, contentPadding = PaddingValues(0.dp)) {
                Text("عرض الأذكار", color = palette.green, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun TimeBasedAdhkarCard(palette: QuranPalette, onOpenAzkar: () -> Unit) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val group = when (hour) {
        in 4..11 -> "أذكار الصباح"
        in 15..21 -> "أذكار المساء"
        else -> "الأذكار اليومية"
    }
    Surface(
        onClick = onOpenAzkar,
        shape = RoundedCornerShape(20.dp),
        color = if (palette.dark) palette.green else HeroBottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.NightsStay, contentDescription = null, tint = HeroGold, modifier = Modifier.size(32.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("أذكار حسب الوقت", color = Ivory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(group, color = HeroGold, style = MaterialTheme.typography.bodyMedium)
            }
            Text("عرض الأذكار", color = Ivory, style = MaterialTheme.typography.labelMedium)
            Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = Ivory, modifier = Modifier.size(16.dp))
        }
    }
}

private data class HomeTool(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val enabled: Boolean,
    val onClick: (() -> Unit)?
)

@Composable
private fun ToolsSection(
    palette: QuranPalette,
    onOpenQuran: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenTasbeeh: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.weight(1f).height(1.dp).background(palette.border.copy(alpha = 0.6f)))
            Text("أدوات المسلم", style = MaterialTheme.typography.titleLarge, color = palette.green, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).height(1.dp).background(palette.border.copy(alpha = 0.6f)))
        }
        val tools = listOf(
            HomeTool("المصحف", "قراءة وفهرس", Icons.AutoMirrored.Filled.MenuBook, true, onOpenQuran),
            HomeTool("التلاوات", "غير متاحة حاليًا", Icons.Filled.Headphones, false, null),
            HomeTool("القبلة", "غير متاحة حاليًا", Icons.Filled.Explore, false, null),
            HomeTool("التقويم الهجري", "غير متاح حاليًا", Icons.Filled.CalendarMonth, false, null),
            HomeTool("المسبحة", "ذكر وعدّاد", Icons.Filled.Spa, true, onOpenTasbeeh),
            HomeTool("المحفوظات", "غير متاحة من الرئيسية", Icons.Filled.BookmarkBorder, false, null)
        )
        tools.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    ToolCard(palette, item, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ToolCard(palette: QuranPalette, item: HomeTool, modifier: Modifier = Modifier) {
    Surface(
        onClick = item.onClick ?: {},
        enabled = item.enabled && item.onClick != null,
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.6f)),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 104.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                item.icon,
                contentDescription = item.title,
                tint = if (item.enabled) palette.green else palette.disabledText,
                modifier = Modifier.size(28.dp)
            )
            Text(item.title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(item.subtitle, color = palette.muted, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun VerifiedContentStatusCard(palette: QuranPalette) {
    HomeCard(palette) {
        Text(
            "المحتوى اليومي الموثق",
            color = palette.green,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "الحديث والدعاء والفائدة الإيمانية لا تظهر حتى تتوفر نصوص ومراجع موثوقة داخل التطبيق.",
            color = palette.muted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun RafiqAssistantCard(palette: QuranPalette, onSettings: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (palette.dark) palette.chip else Color(0xFFE8EBD3),
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = CircleShape, color = palette.green, modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Spa, contentDescription = "مساعد رفيق", tint = Ivory, modifier = Modifier.size(25.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("مساعد رفيق", color = palette.green, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "يمكنك تخصيص تجربتك وتفضيلاتك من الإعدادات.",
                    color = palette.text,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onSettings) {
                Text("الإعدادات", color = palette.green)
            }
        }
    }
}

