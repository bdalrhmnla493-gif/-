package com.rafiq.quran

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rafiq.quran.data.CurrentWeather
import com.rafiq.quran.data.PrayerTimes
import com.rafiq.quran.data.PrayerWeatherRepository
import com.rafiq.quran.data.PrayerTimesHomeSupport
import com.rafiq.quran.data.PrayerTimesAvailability
import com.rafiq.quran.data.DailyAyahRecord
import com.rafiq.quran.data.DailyAyahContent
import com.rafiq.quran.data.QuranReferenceResolver
import com.rafiq.quran.data.QuranRepository
import com.rafiq.quran.data.QuranSearch
import com.rafiq.quran.data.MushafPageMetadata
import com.rafiq.quran.data.MushafPageRepository
import com.rafiq.quran.data.MushafBookmarkRepository
import com.rafiq.quran.data.MushafNamedPageBookmark
import com.rafiq.quran.data.MushafNamedPageBookmarkRepository
import com.rafiq.quran.data.QuranAyahBookmarkRepository
import com.rafiq.quran.data.QuranFavoriteRepository
import com.rafiq.quran.data.QuranFavoriteNote
import com.rafiq.quran.data.QuranFavoriteNoteRepository
import com.rafiq.quran.data.QuranSurah
import com.rafiq.quran.domain.TasbeehCounter
import com.rafiq.quran.ui.index.IndexTab
import com.rafiq.quran.ui.index.JuzIndexItem
import com.rafiq.quran.ui.index.JuzPageIndexScreen
import com.rafiq.quran.ui.index.PageIndexItem
import com.rafiq.quran.ui.index.SurahIndexItem
import com.rafiq.quran.ui.index.SurahIndexScreen
import com.rafiq.quran.ui.bookmarks.BookmarkUiItem
import com.rafiq.quran.ui.bookmarks.BookmarksScreen
import com.rafiq.quran.ui.favorites.FavoriteUiItem
import com.rafiq.quran.ui.favorites.FavoritesScreen
import com.rafiq.quran.ui.surahinfo.SurahInfoScreen
import com.rafiq.quran.ui.surahinfo.SurahInfoViewModel
import com.rafiq.quran.ui.search.QuranSearchScreen
import com.rafiq.quran.ui.search.SearchResultItem
import com.rafiq.quran.ui.search.SearchViewModel
import com.rafiq.quran.ui.search.SearchViewModelFactory
import com.rafiq.quran.ui.home.HomeAyah
import com.rafiq.quran.ui.home.HomeDhikr
import com.rafiq.quran.ui.home.HomeHubScreen
import com.rafiq.quran.ui.home.HomeLastRead
import com.rafiq.quran.ui.home.HomeNextPrayer
import com.rafiq.quran.ui.home.HomePrayer
import com.rafiq.quran.ui.home.HomeSection
import com.rafiq.quran.ui.home.findHomeNextPrayer
import com.rafiq.quran.ui.home.todayTexts
import com.rafiq.quran.ui.hub.HubAyah
import com.rafiq.quran.ui.hub.HubCounts
import com.rafiq.quran.ui.hub.HubState
import com.rafiq.quran.ui.hub.LastReading
import com.rafiq.quran.ui.hub.QuranHubScreen
import com.rafiq.quran.ui.settings.MushafFlipAxis
import com.rafiq.quran.ui.settings.MushafReaderTheme
import com.rafiq.quran.ui.settings.MushafSettings
import com.rafiq.quran.ui.settings.MushafSettingsRepository
import com.rafiq.quran.ui.settings.MushafSettingsScreen
import com.rafiq.quran.ui.theme.QuranTheme
import com.rafiq.quran.ui.theme.RafiqTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first

private val Context.rafiqDataStore by preferencesDataStore(name = "rafiq_preferences")
private val ThemeModeKey = stringPreferencesKey("theme_mode")
private val TasbeehCountKey = intPreferencesKey("tasbeeh_count")
private val TasbeehPhraseKey = stringPreferencesKey("tasbeeh_phrase")
private val LastReadSurahKey = intPreferencesKey("last_read_surah")
private val LastReadAyahKey = intPreferencesKey("last_read_ayah")
private val HomeAyahDateKey = stringPreferencesKey("home_ayah_date")
private val HomeAyahSurahKey = intPreferencesKey("home_ayah_surah")
private val HomeAyahNumberKey = intPreferencesKey("home_ayah_number")
private val SelectedLocationNameKey = stringPreferencesKey("selected_location_name")
private val SelectedGovernorateIdKey = stringPreferencesKey("selected_governorate_id")
private val SelectedLatitudeKey = stringPreferencesKey("selected_location_latitude")
private val SelectedLongitudeKey = stringPreferencesKey("selected_location_longitude")
private val PrayerTimesCacheKey = stringPreferencesKey("prayer_times_cache_v1")

private val dhikrPhrases = listOf(
    "سُبْحَانَ اللَّهِ",
    "الْحَمْدُ لِلَّهِ",
    "اللَّهُ أَكْبَرُ",
    "لَا إِلَهَ إِلَّا اللَّهُ",
    "أَسْتَغْفِرُ اللَّهَ"
)

private enum class AppTab(val title: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Filled.Home),
    QURAN("القرآن", Icons.Filled.MenuBook),
    ADHKAR("الأذكار", Icons.Filled.Spa),
    TASBEEH("السبحة", Icons.Filled.TouchApp),
    PRAYER("الصلاة", Icons.Filled.AccessTime),
    MORE("المزيد", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RafiqApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mushafSettingsRepository = remember(context) { MushafSettingsRepository(context) }
    val mushafSettings by mushafSettingsRepository.settings.collectAsState(
        initial = MushafSettings(
            theme = MushafReaderTheme.SYSTEM,
            showFrame = true,
            flipAxis = MushafFlipAxis.HORIZONTAL,
            twoPages = true,
            fullscreen = false,
            keepScreenOn = false,
            autoFlipEnabled = false,
            autoFlipSeconds = 10,
            autoFlipNext = true
        )
    )
    val preferences by context.rafiqDataStore.data.collectAsState(initial = emptyPreferences())
    val themeMode = preferences[ThemeModeKey] ?: "system"
    val darkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    RafiqTheme(darkTheme = darkTheme) {
        var tab by rememberSaveable { mutableStateOf(AppTab.HOME) }
        var readerFullScreen by rememberSaveable { mutableStateOf(false) }
        var surahs by remember { mutableStateOf<List<QuranSurah>?>(null) }
        var quranLoading by remember { mutableStateOf(false) }
        var quranError by remember { mutableStateOf<String?>(null) }
        var retryCount by remember { mutableIntStateOf(0) }
        var infoMessage by remember { mutableStateOf<String?>(null) }
        var homePageMetadata by remember { mutableStateOf<MushafPageMetadata?>(null) }

        val tasbeehCount = preferences[TasbeehCountKey] ?: 0
        val phrase = preferences[TasbeehPhraseKey] ?: dhikrPhrases.first()
        val savedSurah = preferences[LastReadSurahKey] ?: 0
        val savedAyah = preferences[LastReadAyahKey] ?: 1
        val savedHomeAyahDate = preferences[HomeAyahDateKey] ?: ""
        val savedHomeAyahSurah = preferences[HomeAyahSurahKey] ?: 0
        val savedHomeAyahNumber = preferences[HomeAyahNumberKey] ?: 0
        val deviceDateKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDate.now(ZoneId.systemDefault()).toString()
        } else {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }
        val cairoDayOfYear = Calendar.getInstance(
            TimeZone.getTimeZone("Africa/Cairo"),
            Locale("ar", "EG")
        ).get(Calendar.DAY_OF_YEAR)
        val dailyDhikr = dhikrPhrases[(cairoDayOfYear - 1) % dhikrPhrases.size]
        val savedLocationName = preferences[SelectedLocationNameKey] ?: ""
        val savedGovernorateId = preferences[SelectedGovernorateIdKey] ?: ""
        val selectedLatitude = preferences[SelectedLatitudeKey]?.toDoubleOrNull()
        val selectedLongitude = preferences[SelectedLongitudeKey]?.toDoubleOrNull()

        var prayerClockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(tab) {
            if (tab == AppTab.HOME || tab == AppTab.PRAYER) {
                while (true) {
                    prayerClockMillis = System.currentTimeMillis()
                    kotlinx.coroutines.delay(15_000)
                }
            }
        }
        val todayPrayerDateKey = PrayerTimesHomeSupport.dateKey(prayerClockMillis)
        val activePrayerLocationKey = if (selectedLatitude != null && selectedLongitude != null) {
            runCatching {
                PrayerTimesHomeSupport.locationKey(
                    savedLocationName,
                    savedGovernorateId,
                    selectedLatitude,
                    selectedLongitude
                )
            }.getOrNull()
        } else {
            null
        }

        var prayerTimes by remember { mutableStateOf<PrayerTimes?>(null) }
        var currentWeather by remember { mutableStateOf<CurrentWeather?>(null) }
        var prayerLoading by remember { mutableStateOf(false) }
        var prayerError by remember { mutableStateOf<String?>(null) }
        var prayerDataStatus by remember { mutableStateOf<String?>(null) }
        var prayerDataState by remember { mutableStateOf(PrayerTimesAvailability.UNAVAILABLE) }
        var prayerRefreshCount by remember { mutableIntStateOf(0) }
        var lastPrayerRequestKey by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(
            tab,
            activePrayerLocationKey,
            selectedLatitude,
            selectedLongitude,
            prayerRefreshCount,
            todayPrayerDateKey
        ) {
            if (tab == AppTab.HOME || tab == AppTab.PRAYER) {
                val locationKey = activePrayerLocationKey
                if (selectedLatitude != null && selectedLongitude != null && locationKey != null) {
                    val storedCache = preferences[PrayerTimesCacheKey]
                    val cachedSnapshot = PrayerTimesHomeSupport.decode(storedCache)
                        ?.takeIf { it.isFor(locationKey, todayPrayerDateKey) }
                    val requestKey = PrayerTimesHomeSupport.requestKey(
                        locationKey,
                        todayPrayerDateKey,
                        prayerRefreshCount
                    )
                    if (PrayerTimesHomeSupport.shouldStartRequest(lastPrayerRequestKey, requestKey)) {
                        lastPrayerRequestKey = requestKey
                        prayerLoading = true
                        prayerError = null
                        prayerTimes = cachedSnapshot?.prayerTimes
                        prayerDataState = if (cachedSnapshot != null) {
                            PrayerTimesAvailability.CACHED
                        } else {
                            PrayerTimesAvailability.UNAVAILABLE
                        }
                        prayerDataStatus = cachedSnapshot?.let {
                            "آخر تحديث محفوظ: " + PrayerTimesHomeSupport.formatLastUpdated(it.fetchedAtEpochMillis) +
                                " • بيانات مخزنة وليست تحديثًا مباشرًا."
                        } ?: "لا يوجد سجل مخزن صالح لهذا اليوم والمدينة."
                        currentWeather = null
                        var completed = false
                        try {
                            val results = coroutineScope {
                                val prayerTask = async {
                                    PrayerTimesHomeSupport.refresh(
                                        cacheContent = storedCache,
                                        locationKey = locationKey,
                                        dateKey = todayPrayerDateKey,
                                        fetchPrayerTimes = {
                                            PrayerWeatherRepository.fetchPrayerTimes(
                                                selectedLatitude,
                                                selectedLongitude
                                            )
                                        },
                                        persistCache = { encoded ->
                                            context.rafiqDataStore.edit {
                                                it[PrayerTimesCacheKey] = encoded
                                            }
                                        }
                                    )
                                }
                                val weatherTask = async {
                                    try {
                                        Result.success(
                                            PrayerWeatherRepository.fetchCurrentWeather(
                                                selectedLatitude,
                                                selectedLongitude
                                            )
                                        )
                                    } catch (error: CancellationException) {
                                        throw error
                                    } catch (error: Exception) {
                                        Result.failure(error)
                                    }
                                }
                                prayerTask.await() to weatherTask.await()
                            }
                            val prayerResult = results.first
                            val weatherResult = results.second
                            prayerTimes = prayerResult.snapshot?.prayerTimes
                            prayerDataState = prayerResult.availability
                            prayerDataStatus = when (prayerResult.availability) {
                                PrayerTimesAvailability.FRESH -> prayerResult.snapshot?.let {
                                    "آخر جلب من المصدر: " +
                                        PrayerTimesHomeSupport.formatLastUpdated(it.fetchedAtEpochMillis)
                                } ?: "تم جلب المواقيت من المصدر."
                                PrayerTimesAvailability.CACHED -> prayerResult.snapshot?.let {
                                    "آخر تحديث محفوظ: " +
                                        PrayerTimesHomeSupport.formatLastUpdated(it.fetchedAtEpochMillis) +
                                        " • بيانات مخزنة وليست تحديثًا مباشرًا."
                                } ?: "لا يوجد سجل مخزن صالح لهذا اليوم والمدينة."
                                PrayerTimesAvailability.UNAVAILABLE ->
                                    "لا توجد مواقيت صالحة لهذا اليوم والمدينة."
                            }
                            prayerError = prayerResult.errorMessage
                            currentWeather = weatherResult.getOrNull()
                            completed = true
                        } finally {
                            prayerLoading = false
                            if (!completed) lastPrayerRequestKey = null
                        }
                    }
                } else {
                    prayerTimes = null
                    currentWeather = null
                    prayerDataState = PrayerTimesAvailability.UNAVAILABLE
                    prayerDataStatus = "اختر مدينة صحيحة لعرض مواقيت الصلاة."
                    prayerError = null
                    lastPrayerRequestKey = null
                }
            }
        }

        LaunchedEffect(tab, retryCount) {
            if ((tab == AppTab.HOME || tab == AppTab.QURAN) && surahs == null && !quranLoading) {
                quranLoading = true
                quranError = null
                try {
                    surahs = QuranRepository.load(context)
                } catch (_: Exception) {
                    quranError = "تعذر تحميل المصحف. تأكد من ملفات القرآن ثم أعد المحاولة."
                } finally {
                    quranLoading = false
                }
            }
        }

        LaunchedEffect(tab) {
            if (tab == AppTab.HOME && homePageMetadata == null) {
                homePageMetadata = runCatching { MushafPageRepository.load(context) }.getOrNull()
            }
        }

        LaunchedEffect(tab, surahs, deviceDateKey) {
            if (tab == AppTab.HOME && surahs != null) {
                val stored = context.rafiqDataStore.data.first()
                val storedSurahNumber = stored[HomeAyahSurahKey] ?: 0
                val storedAyahNumber = stored[HomeAyahNumberKey] ?: 0
                val storedSurah = surahs!!.firstOrNull { it.number == storedSurahNumber }
                val hasValidAyah = storedSurah?.ayahs?.any { it.number == storedAyahNumber } == true
                if (stored[HomeAyahDateKey] != deviceDateKey || !hasValidAyah) {
                    val candidates = surahs!!.flatMap { surah ->
                        surah.ayahs.map { ayah -> surah.number to ayah.number }
                    }
                    if (candidates.isNotEmpty()) {
                        val selected = candidates.random()
                        context.rafiqDataStore.edit { values ->
                            values[HomeAyahDateKey] = deviceDateKey
                            values[HomeAyahSurahKey] = selected.first
                            values[HomeAyahNumberKey] = selected.second
                        }
                    }
                }
            }
        }

        fun savePreference(key: androidx.datastore.preferences.core.Preferences.Key<String>, value: String) {
            scope.launch { context.rafiqDataStore.edit { it[key] = value } }
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (tab != AppTab.HOME && tab != AppTab.QURAN) {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("رفيق القرآن", fontWeight = FontWeight.Bold)
                                Text(
                                    tab.title,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                if (!readerFullScreen) {
                    NavigationBar(
                    containerColor = HomeGreen,
                    contentColor = Color.White
                ) {
                    listOf(AppTab.HOME, AppTab.QURAN, AppTab.ADHKAR, AppTab.PRAYER, AppTab.MORE).forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { androidx.compose.material3.Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            alwaysShowLabel = true,
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFFFFD36F),
                                selectedTextColor = Color(0xFFFFD36F),
                                indicatorColor = Color(0xFF315A40),
                                unselectedIconColor = Color(0xFFF2EAD8),
                                unselectedTextColor = Color(0xFFF2EAD8)
                            )
                        )
                    }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    AppTab.HOME -> {
                        val selectedSurah = surahs?.firstOrNull { it.number == savedHomeAyahSurah }
                        val selectedAyah = if (savedHomeAyahDate == deviceDateKey) {
                            selectedSurah?.ayahs?.firstOrNull { it.number == savedHomeAyahNumber }
                        } else {
                            null
                        }
                        val ayahState = when {
                            quranError != null -> HomeSection.Unavailable
                            surahs == null -> HomeSection.Loading
                            selectedSurah != null && selectedAyah != null -> HomeSection.Ready(
                                HomeAyah(
                                    text = selectedAyah.text,
                                    surahName = selectedSurah.name,
                                    ayah = selectedAyah.number
                                )
                            )
                            else -> HomeSection.Loading
                        }
                        val savedHomeReading = QuranReferenceResolver.resolveAyah(
                            surahs.orEmpty(), savedSurah, savedAyah
                        )
                        val lastReadPage = savedHomeReading?.let { reading ->
                            homePageMetadata?.let { metadata ->
                                MushafPageRepository.findPageNumber(
                                    metadata.pages, reading.surah.number, reading.ayah.number
                                )
                            }
                        }
                        val lastRead = if (savedHomeReading != null && lastReadPage != null) {
                            HomeLastRead(
                                savedHomeReading.surah.name,
                                savedHomeReading.ayah.number,
                                lastReadPage
                            )
                        } else {
                            null
                        }
                        val (hijriText, gregorianText) = remember(deviceDateKey) { todayTexts() }
                        var homeNowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
                        LaunchedEffect(prayerTimes != null) {
                            if (prayerTimes != null) {
                                while (true) {
                                    homeNowMillis = System.currentTimeMillis()
                                    kotlinx.coroutines.delay(1_000)
                                }
                            }
                        }
                        val nextPrayer = prayerTimes?.let { findHomeNextPrayer(it, homeNowMillis) }
                        val prayers = prayerTimes?.let { times ->
                            listOf(
                                HomePrayer("الفجر", times.fajr, nextPrayer?.name == "الفجر"),
                                HomePrayer("الظهر", times.dhuhr, nextPrayer?.name == "الظهر"),
                                HomePrayer("العصر", times.asr, nextPrayer?.name == "العصر"),
                                HomePrayer("المغرب", times.maghrib, nextPrayer?.name == "المغرب"),
                                HomePrayer("العشاء", times.isha, nextPrayer?.name == "العشاء")
                            )
                        } ?: emptyList()
                        val prayerSourceLabel = prayerTimes?.let { times ->
                            val methodLabel = times.calculationMethodId?.let { " · طريقة الحساب $it" }.orEmpty()
                            "المصدر: ${times.sourceName}$methodLabel"
                        }

                        HomeHubScreen(
                            hijriText = hijriText,
                            gregorianText = gregorianText,
                            locationLabel = savedLocationName.takeIf { it.isNotBlank() },
                            temperatureLabel = currentWeather?.let { "${it.temperatureCelsius.toInt()}°م" },
                            nextPrayer = nextPrayer,
                            prayers = prayers,
                            prayerLoading = prayerLoading,
                            prayerSourceLabel = prayerSourceLabel,
                            prayerDataStatus = prayerDataStatus,
                            prayerDataState = prayerDataState,
                            prayerErrorMessage = prayerError,
                            lastRead = lastRead,
                            ayah = ayahState,
                            dhikr = HomeSection.Ready(
                                HomeDhikr(
                                    text = dailyDhikr,
                                    source = "ذكر عام من قائمة محلية؛ ليس حديثًا"
                                )
                            ),
                            onNotifications = { infoMessage = "الإشعارات" },
                            onSettings = { tab = AppTab.MORE },
                            onPrayerCard = { tab = AppTab.PRAYER },
                            onOpenQuran = { tab = AppTab.QURAN },
                            onContinue = { tab = AppTab.QURAN },
                            onRefreshAyah = {
                                val allAyahs = surahs.orEmpty().flatMap { surah ->
                                    surah.ayahs.map { ayah -> surah.number to ayah.number }
                                }
                                val candidates = allAyahs.filterNot {
                                    it.first == savedHomeAyahSurah && it.second == savedHomeAyahNumber
                                }
                                val selected = (candidates.ifEmpty { allAyahs }).randomOrNull()
                                if (selected != null) {
                                    scope.launch {
                                        context.rafiqDataStore.edit { values ->
                                            values[HomeAyahDateKey] = deviceDateKey
                                            values[HomeAyahSurahKey] = selected.first
                                            values[HomeAyahNumberKey] = selected.second
                                        }
                                    }
                                }
                            },
                            onOpenAzkar = { tab = AppTab.ADHKAR },
                            onOpenTasbeeh = { tab = AppTab.TASBEEH },
                            onCopyDhikr = { item ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("ذكر اليوم", item.text))
                            }
                        )
                    }
                    AppTab.QURAN -> QuranPage(
                        surahs = surahs,
                        loading = quranLoading,
                        error = quranError,
                        savedSurah = savedSurah,
                        savedAyah = savedAyah,
                        ayahOfDay = surahs?.let { loadedSurahs ->
                            QuranReferenceResolver.resolveDailyAyah(
                                DailyAyahRecord(
                                    dateKey = savedHomeAyahDate,
                                    surahNumber = savedHomeAyahSurah,
                                    ayahNumber = savedHomeAyahNumber
                                ),
                                currentDateKey = deviceDateKey,
                                surahs = loadedSurahs
                            )?.let { daily ->
                                HubAyah(
                                    surahNumber = daily.surahNumber,
                                    text = daily.text,
                                    surahName = daily.surahName,
                                    ayah = daily.ayahNumber
                                )
                            }
                        },
                        readerFullScreen = readerFullScreen,
                        settings = mushafSettings,
                        onMushafThemeChange = { value ->
                            scope.launch { mushafSettingsRepository.setTheme(value) }
                        },
                        onMushafFrameChange = { value ->
                            scope.launch { mushafSettingsRepository.setShowFrame(value) }
                        },
                        onMushafFlipAxisChange = { value ->
                            scope.launch { mushafSettingsRepository.setFlipAxis(value) }
                        },
                        onMushafTwoPagesChange = { value ->
                            scope.launch { mushafSettingsRepository.setTwoPages(value) }
                        },
                        onMushafFullscreenChange = { value ->
                            readerFullScreen = value
                            scope.launch { mushafSettingsRepository.setFullscreen(value) }
                        },
                        onMushafKeepScreenOnChange = { value ->
                            scope.launch { mushafSettingsRepository.setKeepScreenOn(value) }
                        },
                        onMushafAutoFlipChange = { value ->
                            scope.launch { mushafSettingsRepository.setAutoFlip(value) }
                        },
                        onMushafAutoFlipSecondsChange = { value ->
                            scope.launch { mushafSettingsRepository.setAutoFlipSeconds(value) }
                        },
                        onMushafAutoFlipNextChange = { value ->
                            scope.launch { mushafSettingsRepository.setAutoFlipNext(value) }
                        },
                        onMushafResetDefaults = {
                            readerFullScreen = false
                            scope.launch { mushafSettingsRepository.resetDefaults() }
                        },
                        onReaderFullScreenChange = { readerFullScreen = it },
                        retry = { retryCount++ },
                        savePosition = { surah, ayah ->
                            scope.launch {
                                context.rafiqDataStore.edit {
                                    it[LastReadSurahKey] = surah
                                    it[LastReadAyahKey] = ayah
                                }
                            }
                        }
                    )
                    AppTab.ADHKAR -> AdhkarPage(
                        selected = phrase,
                        onChoose = { chosen ->
                            scope.launch {
                                context.rafiqDataStore.edit {
                                    it[TasbeehPhraseKey] = chosen
                                    it[TasbeehCountKey] = 0
                                }
                            }
                            tab = AppTab.TASBEEH
                        }
                    )
                    AppTab.TASBEEH -> TasbeehPage(
                        count = tasbeehCount,
                        phrase = phrase,
                        onIncrement = {
                            scope.launch {
                                context.rafiqDataStore.edit {
                                    it[TasbeehCountKey] = TasbeehCounter.increment(it[TasbeehCountKey] ?: 0)
                                }
                            }
                        },
                        onReset = {
                            scope.launch { context.rafiqDataStore.edit { it[TasbeehCountKey] = 0 } }
                        },
                        onSelect = { chosen ->
                            scope.launch {
                                context.rafiqDataStore.edit {
                                    it[TasbeehPhraseKey] = chosen
                                    it[TasbeehCountKey] = 0
                                }
                            }
                        }
                    )
                    AppTab.PRAYER -> PrayerPage(
                        locationName = savedLocationName,
                        savedGovernorateId = savedGovernorateId,
                        latitude = selectedLatitude,
                        longitude = selectedLongitude,
                        prayerTimes = prayerTimes,
                        weather = currentWeather,
                        loading = prayerLoading,
                        errorMessage = prayerError,
                        prayerDataStatus = prayerDataStatus,
                        onRefresh = { prayerRefreshCount++ },
                        onSaveLocation = { name, latitude, longitude, governorateId ->
                            scope.launch {
                                context.rafiqDataStore.edit {
                                    it[SelectedLocationNameKey] = name
                                    it[SelectedLatitudeKey] = String.format(Locale.US, "%.6f", latitude)
                                    it[SelectedLongitudeKey] = String.format(Locale.US, "%.6f", longitude)
                                    if (governorateId.isBlank()) {
                                        it.remove(SelectedGovernorateIdKey)
                                    } else {
                                        it[SelectedGovernorateIdKey] = governorateId
                                    }
                                }
                            }
                        }
                    )
                    AppTab.MORE -> MorePage(
                        themeMode = themeMode,
                        onTheme = { savePreference(ThemeModeKey, it) },
                        onFeature = { infoMessage = it }
                    )
                }
            }
        }

        if (infoMessage != null) {
            AlertDialog(
                onDismissRequest = { infoMessage = null },
                title = { Text(infoMessage ?: "قسم") },
                text = {
                    Text("القسم ده قيد التطوير. لن نعرض مواقيت أو معلومات دينية غير موثقة.")
                },
                confirmButton = {
                    TextButton(onClick = { infoMessage = null }) { Text("حسنًا") }
                }
            )
        }
    }
}

@Composable
private fun HomePage(
    savedSurah: Int,
    savedAyah: Int,
    locationName: String,
    prayerTimes: PrayerTimes?,
    weather: CurrentWeather?,
    prayerLoading: Boolean,
    prayerError: String?,
    onOpenQuran: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenPrayer: () -> Unit,
    onFeature: (String) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(60_000)
        }
    }
    val cairoCalendar = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"), Locale("ar", "EG")).apply {
        timeInMillis = nowMillis
    }
    val dayOfYear = cairoCalendar.get(Calendar.DAY_OF_YEAR)
    val dailyDhikr = dhikrPhrases[(dayOfYear - 1) % dhikrPhrases.size]
    val isFriday = cairoCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    val baseTypography = MaterialTheme.typography
    val homeTypography = remember(baseTypography) {
        baseTypography.copy(
            displayLarge = baseTypography.displayLarge.copy(fontFamily = HomeArabicFont),
            displayMedium = baseTypography.displayMedium.copy(fontFamily = HomeArabicFont),
            displaySmall = baseTypography.displaySmall.copy(fontFamily = HomeArabicFont),
            headlineLarge = baseTypography.headlineLarge.copy(fontFamily = HomeArabicFont),
            headlineMedium = baseTypography.headlineMedium.copy(fontFamily = HomeArabicFont),
            headlineSmall = baseTypography.headlineSmall.copy(fontFamily = HomeArabicFont),
            titleLarge = baseTypography.titleLarge.copy(fontFamily = HomeArabicFont),
            titleMedium = baseTypography.titleMedium.copy(fontFamily = HomeArabicFont),
            titleSmall = baseTypography.titleSmall.copy(fontFamily = HomeArabicFont),
            bodyLarge = baseTypography.bodyLarge.copy(fontFamily = HomeArabicFont),
            bodyMedium = baseTypography.bodyMedium.copy(fontFamily = HomeArabicFont),
            bodySmall = baseTypography.bodySmall.copy(fontFamily = HomeArabicFont),
            labelLarge = baseTypography.labelLarge.copy(fontFamily = HomeArabicFont),
            labelMedium = baseTypography.labelMedium.copy(fontFamily = HomeArabicFont),
            labelSmall = baseTypography.labelSmall.copy(fontFamily = HomeArabicFont)
        )
    }
    MaterialTheme(typography = homeTypography) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF4DF),
                    Color(0xFFFFF9EF),
                    Color(0xFFF4E7CC)
                )
            )
        )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HomeHeader(
                    locationName = locationName,
                    weather = weather,
                    onNotifications = { onFeature("الإشعارات") }
                )
            }
            item {
                PrayerSummaryCard(
                    locationName = locationName,
                    prayerTimes = prayerTimes,
                    loading = prayerLoading,
                    errorMessage = prayerError,
                    onOpenPrayer = onOpenPrayer
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    HomeSectionTitle("ذكر اليوم")
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .border(1.dp, HomeGold, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = HomeCream)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MascotIllustration()
                            Column(
                                Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    dailyDhikr,
                                    color = HomeGreen,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 32.sp
                                )
                                Text(
                                    "ذكر عام من القائمة المحلية، دون نسبته إلى حديث",
                                    color = HomeMuted,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 14.sp
                                )
                                Text(
                                    "عدد التكرار حسب هدفك الشخصي",
                                    color = HomeGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(onClick = onOpenAdhkar) {
                                    Text("افتح الأذكار", color = HomeGreen)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    HomeSectionTitle("رحلتك وإنجازاتك")
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        HomeStatusCard(
                            "🔥", "سلسلة الاستمرار", "غير مسجلة بعد",
                            Modifier.weight(1f)
                        ) { onFeature("سلسلة الاستمرار") }
                        HomeStatusCard(
                            "🏆", "إنجازاتي", "لا توجد بيانات بعد",
                            Modifier.weight(1f)
                        ) { onFeature("الإنجازات") }
                        HomeStatusCard(
                            "🪙", "نقاطي", "غير مفعّلة",
                            Modifier.weight(1f)
                        ) { onFeature("النقاط") }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    HomeSectionTitle("المميزات السريعة")
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        HomeFeatureCard("🎧", "مشغل القرآن", "", Modifier.weight(1f)) {
                            onFeature("مشغل القرآن")
                        }
                        HomeFeatureCard("📖", "ختمتي ورحلتي", "", Modifier.weight(1f)) {
                            onFeature("ختمتي ورحلتي")
                        }
                        HomeFeatureCard("🧭", "القبلة", "", Modifier.weight(1f)) {
                            onFeature("القبلة")
                        }
                        HomeFeatureCard("🌿", "تدبر آية", "", Modifier.weight(1f)) {
                            onFeature("تدبر آية")
                        }
                        HomeFeatureCard("📿", "السبحة الذكية", "", Modifier.weight(1f), onOpenTasbeeh)
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenQuran)
                        .border(1.dp, HomeGold, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = HomeCream)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("متابعة القراءة", color = HomeGreen, fontWeight = FontWeight.Bold)
                            Text(
                                if (savedSurah in 1..114) {
                                    "آخر موضع محفوظ: السورة $savedSurah • الآية $savedAyah"
                                } else {
                                    "لم يتم حفظ موضع قراءة بعد"
                                },
                                color = HomeMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            if (savedSurah in 1..114) "استكمل القراءة  ←" else "افتح المصحف  ←",
                            color = HomeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    HomeSectionTitle("محتوى مميز يوميًا")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        HomeFeatureCard("🌙", "أذكار النوم", "غير متاحة بعد", Modifier.weight(1f)) {
                            onFeature("أذكار النوم")
                        }
                        HomeFeatureCard("✨", "قيام الليل", "غير متاح بعد", Modifier.weight(1f)) {
                            onFeature("قيام الليل")
                        }
                        HomeFeatureCard(
                            "🕌",
                            "أذكار الجمعة",
                            if (isFriday) "اليوم الجمعة" else "غير متاحة بعد",
                            Modifier.weight(1f)
                        ) {
                            onFeature("أذكار الجمعة")
                        }
                    }
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color(0xFFEAF0E8))
                            .border(1.dp, HomeGold, RoundedCornerShape(30.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✓", color = HomeGreen, fontWeight = FontWeight.Bold)
                        Text(
                            "  المصحف والسبحة الأساسية متاحان دون إنترنت",
                            color = HomeGreen,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        "مواقيت الصلاة والطقس يحتاجان اتصالًا لتحديث البيانات.",
                        Modifier.fillMaxWidth().padding(top = 4.dp),
                        color = HomeMuted,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
    }
}
private val HomeArabicFont = FontFamily(
    Font(R.font.noto_kufi_arabic_variable, FontWeight.Normal)
)

private val HomeGreen = Color(0xFF19432F)
private val HomeGold = Color(0xFFD5AD59)
private val HomeCream = Color(0xFFFFF8EA)
private val HomeMuted = Color(0xFF776F60)

@Composable
private fun HomeHeader(
    locationName: String,
    weather: CurrentWeather?,
    onNotifications: () -> Unit,
    onSettings: (() -> Unit)? = null
) {
    Box(
        Modifier.fillMaxWidth()
            .height(208.dp)
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, HomeGold, RoundedCornerShape(26.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.kaaba_home_header),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            alignment = Alignment.BottomCenter
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HomeHeaderAction(symbol = "🔔", onClick = onNotifications)
                onSettings?.let { HomeHeaderAction(symbol = "⚙️", onClick = it) }
            }
            Column(
                Modifier.weight(1f).padding(horizontal = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "رفيق القرآن",
                    color = HomeGreen,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "نور في قلبك .. وطمأنينة في حياتك",
                    color = HomeGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (weather != null) {
                    Text(
                        "${weather.temperatureCelsius.toInt()}° م • ${weather.description}",
                        color = HomeGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        locationName.ifBlank { "اختر مدينتك لمواقيت الصلاة" },
                        color = HomeMuted,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            HomeHeaderLogo()
        }
    }
}

@Composable
private fun HomeHeaderAction(symbol: String, onClick: () -> Unit) {
    Box(
        Modifier.clip(CircleShape)
            .background(HomeCream)
            .border(1.2.dp, HomeGold, CircleShape)
            .clickable(onClick = onClick)
            .padding(9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = HomeGreen, fontSize = 23.sp)
    }
}

@Composable
private fun HomeHeaderLogo() {
    Box(
        Modifier.size(54.dp).clip(CircleShape)
            .background(HomeCream)
            .border(1.4.dp, HomeGold, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_rafiq_logo),
            contentDescription = "شعار رفيق القرآن",
            modifier = Modifier.size(42.dp)
        )
    }
}
@Composable
private fun HomeSectionTitle(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text("❧", color = HomeGold, fontSize = 21.sp)
        Box(
            Modifier.clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF234E36), HomeGreen, Color(0xFF234E36))
                    )
                )
                .border(1.dp, HomeGold, RoundedCornerShape(30.dp))
                .padding(horizontal = 22.dp, vertical = 6.dp)
        ) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Text("❧", color = HomeGold, fontSize = 21.sp)
    }
}

@Composable
private fun HomeStatusCard(
    icon: String,
    title: String,
    status: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(86.dp).clickable(onClick = onClick)
            .border(1.dp, HomeGold, RoundedCornerShape(17.dp)),
        shape = RoundedCornerShape(17.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = HomeCream)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(icon, fontSize = 20.sp)
            Text(
                title,
                color = HomeGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp
            )
            Text(
                status,
                color = HomeMuted,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp
            )
        }
    }
}

@Composable
private fun HomeFeatureCard(
    icon: String,
    title: String,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(106.dp).clickable(onClick = onClick)
            .border(1.dp, HomeGold, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = HomeCream)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(icon, fontSize = 21.sp)
            Text(
                title,
                color = HomeGreen,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                maxLines = 2
            )
            Text(
                subtitle,
                color = HomeMuted,
                fontSize = 7.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MascotIllustration() {
    Canvas(Modifier.size(64.dp)) {
        val w = size.width
        val h = size.height
        drawCircle(Color(0xFFF3E9D6), radius = w * 0.49f)
        drawCircle(
            Color(0xFFD8C29A).copy(alpha = 0.28f),
            radius = w * 0.34f,
            center = Offset(w * 0.50f, h * 0.91f)
        )

        val robe = Path().apply {
            moveTo(w * 0.13f, h * 0.96f)
            cubicTo(w * 0.16f, h * 0.68f, w * 0.32f, h * 0.57f, w * 0.50f, h * 0.59f)
            cubicTo(w * 0.68f, h * 0.57f, w * 0.84f, h * 0.68f, w * 0.87f, h * 0.96f)
            close()
        }
        drawPath(robe, Color(0xFF315A40))
        drawPath(
            Path().apply {
                moveTo(w * 0.22f, h * 0.91f)
                cubicTo(w * 0.28f, h * 0.70f, w * 0.40f, h * 0.65f, w * 0.47f, h * 0.66f)
                lineTo(w * 0.43f, h * 0.95f)
                close()
            },
            Color(0xFF477657)
        )

        // Soft face outline, ears and warm skin shading.
        drawCircle(Color(0xFFD8A777), w * 0.205f, Offset(w * 0.50f, h * 0.405f))
        drawCircle(Color(0xFFEFC49E), w * 0.183f, Offset(w * 0.50f, h * 0.405f))
        drawCircle(Color(0xFFE7B78F), w * 0.038f, Offset(w * 0.315f, h * 0.43f))
        drawCircle(Color(0xFFE7B78F), w * 0.038f, Offset(w * 0.685f, h * 0.43f))
        drawCircle(Color.White, w * 0.032f, Offset(w * 0.425f, h * 0.405f))
        drawCircle(Color.White, w * 0.032f, Offset(w * 0.575f, h * 0.405f))
        drawCircle(Color(0xFF49372B), w * 0.018f, Offset(w * 0.425f, h * 0.405f))
        drawCircle(Color(0xFF49372B), w * 0.018f, Offset(w * 0.575f, h * 0.405f))
        drawCircle(Color(0xFFFFD2C2).copy(alpha = 0.9f), w * 0.035f, Offset(w * 0.37f, h * 0.475f))
        drawCircle(Color(0xFFFFD2C2).copy(alpha = 0.9f), w * 0.035f, Offset(w * 0.63f, h * 0.475f))
        drawLine(Color(0xFF9A5F4E), Offset(w * 0.465f, h * 0.515f), Offset(w * 0.535f, h * 0.515f), w * 0.012f)

        // Rounded green kufi with a fine gold edge.
        val cap = Path().apply {
            moveTo(w * 0.285f, h * 0.31f)
            cubicTo(w * 0.30f, h * 0.13f, w * 0.39f, h * 0.105f, w * 0.50f, h * 0.105f)
            cubicTo(w * 0.61f, h * 0.105f, w * 0.70f, h * 0.13f, w * 0.715f, h * 0.31f)
            close()
        }
        drawPath(cap, Color(0xFF315A40))
        drawLine(Color(0xFFD7B76F), Offset(w * 0.30f, h * 0.285f), Offset(w * 0.70f, h * 0.285f), w * 0.018f)
        drawCircle(Color(0xFFD7B76F), w * 0.018f, Offset(w * 0.50f, h * 0.145f))

        // Open Quran held close to the body.
        val leftPage = Path().apply {
            moveTo(w * 0.235f, h * 0.705f)
            quadraticTo(w * 0.37f, h * 0.635f, w * 0.49f, h * 0.73f)
            lineTo(w * 0.49f, h * 0.91f)
            quadraticTo(w * 0.35f, h * 0.845f, w * 0.235f, h * 0.875f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.51f, h * 0.73f)
            quadraticTo(w * 0.63f, h * 0.635f, w * 0.765f, h * 0.705f)
            lineTo(w * 0.765f, h * 0.875f)
            quadraticTo(w * 0.65f, h * 0.845f, w * 0.51f, h * 0.91f)
            close()
        }
        drawPath(leftPage, Color(0xFFFFF0CE))
        drawPath(rightPage, Color(0xFFFFF8E8))
        drawLine(Color(0xFFB88B3E), Offset(w * 0.50f, h * 0.715f), Offset(w * 0.50f, h * 0.925f), w * 0.02f)
        drawLine(Color(0xFFD9B86F), Offset(w * 0.29f, h * 0.755f), Offset(w * 0.43f, h * 0.78f), w * 0.012f)
        drawLine(Color(0xFFD9B86F), Offset(w * 0.57f, h * 0.78f), Offset(w * 0.71f, h * 0.755f), w * 0.012f)
        drawLine(Color(0xFFD9B86F), Offset(w * 0.29f, h * 0.81f), Offset(w * 0.43f, h * 0.835f), w * 0.012f)
        drawLine(Color(0xFFD9B86F), Offset(w * 0.57f, h * 0.835f), Offset(w * 0.71f, h * 0.81f), w * 0.012f)
    }
}
@Composable
private fun QuickCard(title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier.height(108.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun QuranPage(
    surahs: List<QuranSurah>?,
    loading: Boolean,
    error: String?,
    savedSurah: Int,
    savedAyah: Int,
    ayahOfDay: HubAyah?,
    readerFullScreen: Boolean,
    settings: MushafSettings,
    onMushafThemeChange: (MushafReaderTheme) -> Unit,
    onMushafFrameChange: (Boolean) -> Unit,
    onMushafFlipAxisChange: (MushafFlipAxis) -> Unit,
    onMushafTwoPagesChange: (Boolean) -> Unit,
    onMushafFullscreenChange: (Boolean) -> Unit,
    onMushafKeepScreenOnChange: (Boolean) -> Unit,
    onMushafAutoFlipChange: (Boolean) -> Unit,
    onMushafAutoFlipSecondsChange: (Int) -> Unit,
    onMushafAutoFlipNextChange: (Boolean) -> Unit,
    onMushafResetDefaults: () -> Unit,
    onReaderFullScreenChange: (Boolean) -> Unit,
    retry: () -> Unit,
    savePosition: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bookmarkPreferences by context.mushafBookmarkStore.data.collectAsState(initial = emptyPreferences())
    var selectedSurah by rememberSaveable { mutableIntStateOf(0) }
    var showMushafSettings by rememberSaveable { mutableStateOf(false) }
    var pendingAyahNumber by rememberSaveable { mutableIntStateOf(1) }
    var pendingReaderTool by rememberSaveable { mutableStateOf<String?>(null) }
    var showSurahIndex by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var returnToSearch by rememberSaveable { mutableStateOf(false) }
    var returnToSurahIndex by rememberSaveable { mutableStateOf(false) }
    var showJuzPageIndex by rememberSaveable { mutableStateOf(false) }
    var returnToJuzPageIndex by rememberSaveable { mutableStateOf(false) }
    var bookmarkRoute by rememberSaveable { mutableStateOf<String?>(null) }
    var returnToBookmarks by rememberSaveable { mutableStateOf<String?>(null) }
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var returnToFavorites by rememberSaveable { mutableStateOf(false) }
    var initialJuzPageTab by rememberSaveable { mutableStateOf(IndexTab.JUZ) }
    var pageMetadata by remember { mutableStateOf<MushafPageMetadata?>(null) }
    var pageMetadataError by remember { mutableStateOf<String?>(null) }
    var pageMetadataRetryCount by remember { mutableIntStateOf(0) }
    val surahInfoViewModel: SurahInfoViewModel = viewModel()
    var showSurahInfoDialog by rememberSaveable { mutableStateOf(false) }
    var showTafsirUnavailableDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(context, pageMetadataRetryCount) {
        pageMetadataError = null
        val result = withContext(Dispatchers.IO) {
            runCatching { MushafPageRepository.load(context) }
        }
        pageMetadata = result.getOrNull()
        pageMetadataError = if (result.isFailure) {
            "تعذر تحميل بيانات فهارس المصحف."
        } else {
            null
        }
    }

    val allSurahs = surahs ?: emptyList()
    val pageBookmarkKeys = bookmarkPreferences[MushafBookmarkedPagesKey] ?: emptySet()
    val namedPageBookmarkKeys = bookmarkPreferences[MushafNamedBookmarksKey] ?: emptySet()
    val ayahBookmarkKeys = bookmarkPreferences[AyahBookmarksKey] ?: emptySet()
    val favoriteAyahKeys = bookmarkPreferences[FavoriteAyahsKey] ?: emptySet()
    val favoriteNoteKeys = bookmarkPreferences[FavoriteAyahNotesKey] ?: emptySet()

    val namedPageBookmarkRecords = remember(namedPageBookmarkKeys) {
        MushafNamedPageBookmarkRepository.decode(namedPageBookmarkKeys)
    }
    val ayahBookmarkRecords = remember(ayahBookmarkKeys) {
        com.rafiq.quran.data.QuranAyahBookmarkRepository.decode(ayahBookmarkKeys)
    }
    val favoriteAyahRecords = remember(favoriteAyahKeys) {
        QuranFavoriteRepository.decode(favoriteAyahKeys)
    }
    val favoriteNoteRecords = remember(favoriteNoteKeys) {
        QuranFavoriteNoteRepository.decode(favoriteNoteKeys)
    }

    fun colorArgb(colorHex: String): Long? =
        runCatching {
            android.graphics.Color.parseColor(colorHex).toLong() and 0xFFFFFFFFL
        }.getOrNull()

    val active = allSurahs.firstOrNull { it.number == selectedSurah }
    val savedReading = remember(allSurahs, savedSurah, savedAyah) {
        QuranReferenceResolver.resolveAyah(allSurahs, savedSurah, savedAyah)
    }
    val indexItems = remember(allSurahs, pageMetadata) {
        pageMetadata?.let { readyMetadata ->
            allSurahs.map { surah ->
                SurahIndexItem(
                    number = surah.number,
                    name = surah.name,
                    ayahCount = surah.ayahs.size,
                    isMakki = surah.revelationType == "Meccan",
                    startPage = MushafPageRepository.findPageNumber(
                        readyMetadata.pages, surah.number, 1
                    ),
                    juz = MushafPageRepository.findJuzNumber(
                        readyMetadata.juz, surah.number, 1
                    )
                )
            }
        }.orEmpty()
    }
    val juzIndexItems = remember(allSurahs, pageMetadata) {
        pageMetadata?.let { readyMetadata ->
            readyMetadata.juz.mapNotNull { boundary ->
                val startSurah = allSurahs.firstOrNull { it.number == boundary.surah }
                    ?: return@mapNotNull null
                JuzIndexItem(
                    number = boundary.index,
                    startSurahName = startSurah.name,
                    startAyah = boundary.ayah,
                    startPage = MushafPageRepository.findPageNumber(
                        readyMetadata.pages, boundary.surah, boundary.ayah
                    )
                )
            }
        }.orEmpty()
    }
    val pageIndexItems = remember(allSurahs, pageMetadata) {
        pageMetadata?.let { readyMetadata ->
            readyMetadata.pages.mapNotNull { boundary ->
                val startSurah = allSurahs.firstOrNull { it.number == boundary.surah }
                    ?: return@mapNotNull null
                PageIndexItem(
                    number = boundary.page,
                    surahName = startSurah.name,
                    juz = MushafPageRepository.findJuzNumber(
                        readyMetadata.juz, boundary.surah, boundary.ayah
                    )
                )
            }
        }.orEmpty()
    }
    val currentReadingPage = remember(savedReading, pageMetadata) {
        val metadata = pageMetadata
        savedReading?.let { reading ->
            metadata?.let {
                MushafPageRepository.findPageNumber(
                    it.pages, reading.surah.number, reading.ayah.number
                )
            }
        }
    }

    fun pageBookmarkSubtitle(pageNumber: Int): String {
        val boundary = pageMetadata?.pages?.firstOrNull { it.page == pageNumber }
            ?: return "الصفحة $pageNumber"
        val surahName = allSurahs.firstOrNull { it.number == boundary.surah }?.name
            ?: boundary.surah.toString()
        val juz = pageMetadata?.let {
            MushafPageRepository.findJuzNumber(it.juz, boundary.surah, boundary.ayah)
        }
        return "الصفحة $pageNumber • سورة $surahName • الآية ${boundary.ayah}" +
            (juz?.let { " • الجزء $it" } ?: "")
    }

    fun pageNumberFromBookmarkId(id: String): Int? = when {
        id.startsWith("named-page:") ->
            id.removePrefix("named-page:").substringBefore(':').toIntOrNull()
        id.startsWith("legacy-page:") ->
            id.removePrefix("legacy-page:").toIntOrNull()
        else -> null
    }

    val pageBookmarkItems = remember(
        pageBookmarkKeys, namedPageBookmarkRecords, allSurahs, pageMetadata
    ) {
        val namedPages = namedPageBookmarkRecords.map { it.pageNumber }.toSet()
        buildList {
            namedPageBookmarkRecords.forEach { bookmark ->
                add(
                    BookmarkUiItem(
                        id = "named-page:${bookmark.pageNumber}:${bookmark.id}",
                        name = bookmark.label,
                        subtitle = pageBookmarkSubtitle(bookmark.pageNumber),
                        colorArgb = colorArgb(bookmark.colorHex),
                        colorLabel = null,
                        createdAt = bookmark.createdAtMillis
                    )
                )
            }
            (MushafBookmarkRepository.decode(pageBookmarkKeys) - namedPages)
                .sortedDescending()
                .forEach { pageNumber ->
                    add(
                        BookmarkUiItem(
                            id = "legacy-page:$pageNumber",
                            name = "صفحة $pageNumber",
                            subtitle = pageBookmarkSubtitle(pageNumber),
                            colorArgb = null,
                            colorLabel = null,
                            createdAt = 0L
                        )
                    )
                }
        }
    }

    val ayahBookmarkItems = remember(
        ayahBookmarkKeys, allSurahs, pageMetadata
    ) {
        ayahBookmarkRecords.mapNotNull { bookmark ->
            val surah = allSurahs.firstOrNull { it.number == bookmark.surahNumber }
                ?: return@mapNotNull null
            val ayah = surah.ayahs.firstOrNull { it.number == bookmark.ayahNumber }
                ?: return@mapNotNull null
            val page = pageMetadata?.let {
                MushafPageRepository.findPageNumber(it.pages, bookmark.surahNumber, bookmark.ayahNumber)
            }
            val juz = pageMetadata?.let {
                MushafPageRepository.findJuzNumber(it.juz, bookmark.surahNumber, bookmark.ayahNumber)
            }
            val subtitle = buildList {
                add("سورة ${surah.name} • الآية ${ayah.number}")
                page?.let { add("الصفحة $it") }
                juz?.let { add("الجزء $it") }
            }.joinToString(" • ")
            BookmarkUiItem(
                id = "ayah:${bookmark.id}",
                name = bookmark.label,
                subtitle = subtitle,
                colorArgb = colorArgb(bookmark.colorHex),
                colorLabel = null,
                createdAt = bookmark.createdAtMillis
            )
        }
    }

    val favoriteUiItems = remember(
        favoriteAyahKeys, favoriteNoteKeys, allSurahs, pageMetadata
    ) {
        val notesByReference = favoriteNoteRecords.associateBy {
            it.surahNumber to it.ayahNumber
        }
        favoriteAyahRecords.mapNotNull { reference ->
            val surah = allSurahs.firstOrNull { it.number == reference.surahNumber }
                ?: return@mapNotNull null
            val ayah = surah.ayahs.firstOrNull { it.number == reference.ayahNumber }
                ?: return@mapNotNull null
            val note = notesByReference[reference.surahNumber to reference.ayahNumber]
            val page = pageMetadata?.let {
                MushafPageRepository.findPageNumber(it.pages, reference.surahNumber, reference.ayahNumber)
            }
            val juz = pageMetadata?.let {
                MushafPageRepository.findJuzNumber(it.juz, reference.surahNumber, reference.ayahNumber)
            }
            FavoriteUiItem(
                id = "${reference.surahNumber}:${reference.ayahNumber}",
                reference = "سورة ${surah.name} : رقم الآية ${ayah.number}",
                location = listOfNotNull(
                    page?.let { "الصفحة $it" },
                    juz?.let { "الجزء $it" }
                ).joinToString(" • "),
                ayahText = ayah.text,
                note = note?.note.orEmpty(),
                colorArgb = note?.let { colorArgb(it.colorHex) },
                createdAt = note?.updatedAtMillis ?: 0L
            )
        }.sortedByDescending { it.createdAt }
    }

    fun openReader(surahNumber: Int, ayahNumber: Int = 1, tool: String? = null) {
        val target = QuranReferenceResolver.resolveAyah(allSurahs, surahNumber, ayahNumber) ?: return
        onReaderFullScreenChange(settings.fullscreen)
        selectedSurah = target.surah.number
        pendingAyahNumber = target.ayah.number
        pendingReaderTool = tool
        savePosition(selectedSurah, pendingAyahNumber)
    }

    BackHandler(
        enabled = (
            showMushafSettings || showSearch || showSurahIndex || showJuzPageIndex ||
                bookmarkRoute != null || showFavorites
            ) && !showSurahInfoDialog
    ) {
        when {
            showMushafSettings -> {
                showMushafSettings = false
                onReaderFullScreenChange(false)
            }
            showSearch -> showSearch = false
            showSurahIndex -> showSurahIndex = false
            showJuzPageIndex -> showJuzPageIndex = false
            bookmarkRoute != null -> bookmarkRoute = null
            showFavorites -> showFavorites = false
        }
    }

    if (showMushafSettings) {
        QuranTheme {
            MushafSettingsScreen(
            settings = settings,
            onBack = {
                showMushafSettings = false
                onReaderFullScreenChange(false)
            },
            onTheme = onMushafThemeChange,
            onFrame = onMushafFrameChange,
            onFlipAxis = onMushafFlipAxisChange,
            onTwoPages = onMushafTwoPagesChange,
            onFullscreen = onMushafFullscreenChange,
            onKeepScreenOn = onMushafKeepScreenOnChange,
            onAutoFlip = onMushafAutoFlipChange,
            onAutoFlipSeconds = onMushafAutoFlipSecondsChange,
            onAutoFlipNext = onMushafAutoFlipNextChange,
            onResetDefaults = onMushafResetDefaults
            )
        }
    } else if (active != null) {
        MushafReaderPage(
            surahs = allSurahs,
            initialSurah = active.number,
            initialAyah = pendingAyahNumber,
            readerFullScreen = readerFullScreen,
            onBack = {
                selectedSurah = 0
                pendingReaderTool = null
                onReaderFullScreenChange(false)
                if (returnToSearch) {
                    showSearch = true
                    returnToSearch = false
                }
                if (returnToSurahIndex) {
                    showSurahIndex = true
                    returnToSurahIndex = false
                }
                if (returnToJuzPageIndex) {
                    showJuzPageIndex = true
                    returnToJuzPageIndex = false
                }
                if (returnToBookmarks != null) {
                    bookmarkRoute = returnToBookmarks
                    returnToBookmarks = null
                }
                if (returnToFavorites) {
                    showFavorites = true
                    returnToFavorites = false
                }
            },
            onReaderFullScreenChange = onReaderFullScreenChange,
            onSavePosition = savePosition,
            initialTool = pendingReaderTool,
            onInitialToolHandled = { pendingReaderTool = null }
        )
    } else {
        QuranTheme {
        val metadata = pageMetadata
        val lastReading = savedReading?.let { reading ->
            metadata?.let {
                LastReading(
                    surahName = reading.surah.name,
                    ayah = reading.ayah.number,
                    page = MushafPageRepository.findPageNumber(
                        it.pages, reading.surah.number, reading.ayah.number
                    ),
                    juz = MushafPageRepository.findJuzNumber(
                        it.juz, reading.surah.number, reading.ayah.number
                    ),
                    ayahText = reading.ayah.text
                )
            }
        }

        val hubState = when {
            error != null -> HubState.Error(error) {
                retry()
                pageMetadataRetryCount++
            }
            loading || surahs == null || (pageMetadata == null && pageMetadataError == null) -> {
                HubState.Loading
            }
            pageMetadataError != null -> HubState.Error(pageMetadataError!!) {
                retry()
                pageMetadataRetryCount++
            }
            else -> {
                val readyMetadata = requireNotNull(metadata)
                HubState.Ready(
                    last = lastReading,
                    counts = HubCounts(
                        surahs = allSurahs.size,
                        juz = readyMetadata.juz.size,
                        pages = readyMetadata.pages.size
                    )
                )
            }
        }

        val readerSurah = savedReading?.surah?.number ?: 1
        val readerAyah = savedReading?.ayah?.number ?: 1
        if (showSearch && (allSurahs.isEmpty() || metadata == null)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (error != null || pageMetadataError != null) {
                    Text(
                        error ?: pageMetadataError.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                    TextButton(onClick = {
                        showSearch = false
                        retry()
                        pageMetadataRetryCount++
                    }) {
                        Text("إعادة المحاولة")
                    }
                } else {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("جاري تجهيز بيانات البحث...")
                }
                TextButton(onClick = { showSearch = false }) {
                    Text("العودة إلى مركز القرآن")
                }
            }
        } else if (showSearch) {
            val searchMetadata = requireNotNull(metadata)
            val searchFactory = remember(allSurahs, searchMetadata) {
                SearchViewModelFactory { searchQuery ->
                    QuranSearch.search(allSurahs, searchQuery).map { result ->
                        val resultSurah = allSurahs.firstOrNull {
                            it.number == result.surahNumber
                        }
                        SearchResultItem(
                            surahNumber = result.surahNumber,
                            surahName = resultSurah?.name ?: result.surahName,
                            ayah = result.ayahNumber,
                            page = MushafPageRepository.findPageNumber(
                                searchMetadata.pages,
                                result.surahNumber,
                                result.ayahNumber
                            ),
                            juz = MushafPageRepository.findJuzNumber(
                                searchMetadata.juz,
                                result.surahNumber,
                                result.ayahNumber
                            ),
                            ayahText = result.text
                        )
                    }
                }
            }
            val searchViewModel: SearchViewModel = viewModel(factory = searchFactory)
            QuranSearchScreen(
                query = searchViewModel.query,
                state = searchViewModel.state,
                selectedIndex = searchViewModel.selectedIndex,
                onQueryChange = searchViewModel::onQueryChange,
                onClear = searchViewModel::clear,
                onSelect = searchViewModel::select,
                onOpenResult = { result ->
                    returnToSearch = true
                    showSearch = false
                    openReader(result.surahNumber, result.ayah)
                },
                onBack = { showSearch = false }
            )
        } else if (showSurahIndex) {
            SurahIndexScreen(
                surahs = indexItems,
                onOpenSurah = { item ->
                    returnToSurahIndex = true
                    showSurahIndex = false
                    openReader(item.number)
                },
                onSurahInfo = { item ->
                    val surah = allSurahs.firstOrNull { it.number == item.number }
                    if (surah != null && metadata != null) {
                        surahInfoViewModel.load(surah, metadata)
                        showSurahInfoDialog = true
                    }
                }
            )
        } else if (showJuzPageIndex) {
            JuzPageIndexScreen(
                juzList = juzIndexItems,
                pages = pageIndexItems,
                currentPage = currentReadingPage,
                initialTab = initialJuzPageTab,
                onOpenJuz = { item ->
                    val boundary = metadata?.juz?.firstOrNull { it.index == item.number }
                    if (boundary != null) {
                        returnToJuzPageIndex = true
                        showJuzPageIndex = false
                        openReader(boundary.surah, boundary.ayah)
                    }
                },
                onOpenPage = { pageNumber ->
                    val boundary = metadata?.pages?.firstOrNull { it.page == pageNumber }
                    if (boundary != null) {
                        returnToJuzPageIndex = true
                        showJuzPageIndex = false
                        openReader(boundary.surah, boundary.ayah)
                    }
                }
            )
        } else if (bookmarkRoute != null) {
            val isPageBookmarks = bookmarkRoute == "pages"
            BookmarksScreen(
                title = if (isPageBookmarks) "علامات الصفحات" else "علامات الآيات",
                items = if (isPageBookmarks) pageBookmarkItems else ayahBookmarkItems,
                onOpen = { item ->
                    if (isPageBookmarks) {
                        val pageNumber = pageNumberFromBookmarkId(item.id)
                        val boundary = pageNumber?.let { number ->
                            pageMetadata?.pages?.firstOrNull { it.page == number }
                        }
                        if (boundary != null) {
                            returnToBookmarks = bookmarkRoute
                            bookmarkRoute = null
                            openReader(boundary.surah, boundary.ayah)
                        }
                    } else {
                        val bookmarkId = item.id.removePrefix("ayah:")
                        val bookmark = ayahBookmarkRecords.firstOrNull { it.id == bookmarkId }
                        if (bookmark != null) {
                            returnToBookmarks = bookmarkRoute
                            bookmarkRoute = null
                            openReader(bookmark.surahNumber, bookmark.ayahNumber)
                        }
                    }
                },
                onRename = { item, newName ->
                    val label = newName.trim().take(80)
                    if (label.isNotEmpty()) {
                        if (isPageBookmarks) {
                            val pageNumber = pageNumberFromBookmarkId(item.id)
                            if (pageNumber != null) {
                                scope.launch {
                                    context.mushafBookmarkStore.edit { values ->
                                        val stored = values[MushafNamedBookmarksKey] ?: emptySet()
                                        val records = MushafNamedPageBookmarkRepository.decode(stored)
                                        val recordId = if (item.id.startsWith("named-page:")) {
                                            item.id.substringAfter("named-page:${pageNumber}:")
                                        } else null
                                        val current = records.firstOrNull {
                                            it.pageNumber == pageNumber &&
                                                (recordId == null || it.id == recordId)
                                        }
                                        if (current != null) {
                                            values[MushafNamedBookmarksKey] =
                                                MushafNamedPageBookmarkRepository.add(
                                                    stored, current.copy(label = label)
                                                )
                                        } else if (item.id.startsWith("legacy-page:")) {
                                            val legacyKeys = values[MushafBookmarkedPagesKey] ?: emptySet()
                                            if (MushafBookmarkRepository.decode(legacyKeys).contains(pageNumber)) {
                                                val migrated = MushafNamedPageBookmark(
                                                    id = "legacy-page-$pageNumber",
                                                    pageNumber = pageNumber,
                                                    label = label,
                                                    colorHex = "#B99A60",
                                                    createdAtMillis = System.currentTimeMillis()
                                                )
                                                values[MushafNamedBookmarksKey] =
                                                    MushafNamedPageBookmarkRepository.add(stored, migrated)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val bookmarkId = item.id.removePrefix("ayah:")
                            val bookmark = ayahBookmarkRecords.firstOrNull { it.id == bookmarkId }
                            if (bookmark != null) {
                                scope.launch {
                                    context.mushafBookmarkStore.edit { values ->
                                        val stored = values[AyahBookmarksKey] ?: emptySet()
                                        val current = QuranAyahBookmarkRepository.decode(stored)
                                            .firstOrNull { it.id == bookmarkId }
                                        if (current != null) {
                                            values[AyahBookmarksKey] = QuranAyahBookmarkRepository.add(
                                                stored, current.copy(label = label)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                onDelete = { item ->
                    if (isPageBookmarks) {
                        val pageNumber = pageNumberFromBookmarkId(item.id)
                        if (pageNumber != null) {
                            scope.launch {
                                context.mushafBookmarkStore.edit { values ->
                                    val named = values[MushafNamedBookmarksKey] ?: emptySet()
                                    values[MushafNamedBookmarksKey] =
                                        MushafNamedPageBookmarkRepository.removePage(named, pageNumber)
                                    val legacy = values[MushafBookmarkedPagesKey] ?: emptySet()
                                    values[MushafBookmarkedPagesKey] =
                                        legacy.filterNot { it.toIntOrNull() == pageNumber }.toSet()
                                }
                            }
                        }
                    } else {
                        val bookmarkId = item.id.removePrefix("ayah:")
                        scope.launch {
                            context.mushafBookmarkStore.edit { values ->
                                val stored = values[AyahBookmarksKey] ?: emptySet()
                                values[AyahBookmarksKey] =
                                    QuranAyahBookmarkRepository.remove(stored, bookmarkId)
                            }
                        }
                    }
                },
                onBack = { bookmarkRoute = null }
            )
        } else if (showFavorites) {
            FavoritesScreen(
                items = favoriteUiItems,
                onOpen = { item ->
                    val parts = item.id.split(':', limit = 2)
                    val surahNumber = parts.getOrNull(0)?.toIntOrNull()
                    val ayahNumber = parts.getOrNull(1)?.toIntOrNull()
                    if (surahNumber != null && ayahNumber != null) {
                        returnToFavorites = true
                        showFavorites = false
                        openReader(surahNumber, ayahNumber)
                    }
                },
                onSaveNote = { item, noteText ->
                    val savedNote = noteText.trim().take(500)
                    val parts = item.id.split(':', limit = 2)
                    val surahNumber = parts.getOrNull(0)?.toIntOrNull()
                    val ayahNumber = parts.getOrNull(1)?.toIntOrNull()
                    if (surahNumber != null && ayahNumber != null) {
                        scope.launch {
                            context.mushafBookmarkStore.edit { values ->
                                val stored = values[FavoriteAyahNotesKey] ?: emptySet()
                                val current = QuranFavoriteNoteRepository.decode(stored)
                                    .firstOrNull {
                                        it.surahNumber == surahNumber && it.ayahNumber == ayahNumber
                                    }
                                values[FavoriteAyahNotesKey] = if (savedNote.isBlank()) {
                                    QuranFavoriteNoteRepository.remove(stored, surahNumber, ayahNumber)
                                } else {
                                    QuranFavoriteNoteRepository.upsert(
                                        stored,
                                        QuranFavoriteNote(
                                            surahNumber = surahNumber,
                                            ayahNumber = ayahNumber,
                                            note = savedNote,
                                            colorHex = current?.colorHex ?: "#B99A60",
                                            updatedAtMillis = System.currentTimeMillis()
                                        )
                                    )
                                }
                            }
                        }
                    }
                },
                onDelete = { item ->
                    val parts = item.id.split(':', limit = 2)
                    val surahNumber = parts.getOrNull(0)?.toIntOrNull()
                    val ayahNumber = parts.getOrNull(1)?.toIntOrNull()
                    if (surahNumber != null && ayahNumber != null) {
                        scope.launch {
                            context.mushafBookmarkStore.edit { values ->
                                val storedFavorites = values[FavoriteAyahsKey] ?: emptySet()
                                val exists = QuranFavoriteRepository.decode(storedFavorites).any {
                                    it.surahNumber == surahNumber && it.ayahNumber == ayahNumber
                                }
                                if (exists) {
                                    values[FavoriteAyahsKey] = QuranFavoriteRepository.toggle(
                                        storedFavorites, surahNumber, ayahNumber
                                    )
                                    val storedNotes = values[FavoriteAyahNotesKey] ?: emptySet()
                                    values[FavoriteAyahNotesKey] = QuranFavoriteNoteRepository.remove(
                                        storedNotes, surahNumber, ayahNumber
                                    )
                                }
                            }
                        }
                    }
                },
                onCopy = { item ->
                    val text = "${item.reference}\n${item.ayahText}"
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(item.reference, text))
                },
                onShare = { item ->
                    val text = "${item.reference}\n${item.ayahText}"
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "مشاركة الآية"))
                },
                onBack = { showFavorites = false }
            )
        } else {
            QuranHubScreen(
                state = hubState,
                onContinue = { openReader(readerSurah, readerAyah) },
                onOpenMushaf = { openReader(readerSurah, readerAyah) },
                onSearch = { showSearch = true },
                onSurahIndex = { showSurahIndex = true },
                onJuzIndex = {
                    initialJuzPageTab = IndexTab.JUZ
                    showJuzPageIndex = true
                },
                onPageIndex = {
                    initialJuzPageTab = IndexTab.PAGES
                    showJuzPageIndex = true
                },
                onPageBookmarks = { bookmarkRoute = "pages" },
                onAyahBookmarks = { bookmarkRoute = "ayah" },
                onFavorites = { showFavorites = true },
                onSettings = { showMushafSettings = true },
                ayahOfDay = ayahOfDay,
                onAyahOpen = ayahOfDay?.let { verse ->
                    { openReader(verse.surahNumber, verse.ayah) }
                },
                onAyahCopy = ayahOfDay?.let { verse ->
                    {
                        val text = QuranReferenceResolver.formatDailyAyahCopy(
                            DailyAyahContent(
                                surahNumber = verse.surahNumber,
                                surahName = verse.surahName,
                                ayahNumber = verse.ayah,
                                text = verse.text
                            )
                        )
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText(verse.surahName, text))
                    }
                }
            )
        }
        }

        if (showSurahInfoDialog) {
            QuranTheme {
            Dialog(
                onDismissRequest = { showSurahInfoDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.84f),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(Modifier.fillMaxSize()) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "معلومات السورة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { showSurahInfoDialog = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                            }
                        }
                        SurahInfoScreen(
                            state = surahInfoViewModel.state,
                            onOpenSurah = { info ->
                                showSurahInfoDialog = false
                                returnToSurahIndex = true
                                showSurahIndex = false
                                openReader(info.number)
                            },
                            onOpenTafsir = { showTafsirUnavailableDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            }
        }

        if (showTafsirUnavailableDialog) {
            AlertDialog(
                onDismissRequest = { showTafsirUnavailableDialog = false },
                title = { Text("التفسير غير متاح") },
                text = {
                    Text("لم يُعتمد بعد مصدر تفسير موثوق ومرخّص داخل التطبيق.")
                },
                confirmButton = {
                    TextButton(onClick = { showTafsirUnavailableDialog = false }) {
                        Text("حسنًا")
                    }
                }
            )
        }
    }
}

@Composable
private fun QuranHubAction(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(104.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun AdhkarPage(selected: String, onChoose: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("أذكار وتسبيح عام", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "اختَر الذكر لفتحه في السبحة. دي قائمة تسبيح عامة وليست مكتبة أذكار مأثورة كاملة.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(dhikrPhrases) { phrase ->
            Card(
                Modifier.fillMaxWidth().clickable { onChoose(phrase) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected == phrase) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(phrase, fontWeight = FontWeight.SemiBold)
                    Text("ابدأ", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun TasbeehPage(
    count: Int,
    phrase: String,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelect: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("السبحة الإلكترونية", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(phrase, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Box(
            Modifier.size(232.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(8.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                .clickable(onClick = onIncrement),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(count.toString(), color = MaterialTheme.colorScheme.onPrimary, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                Text("اضغط للتسبيح", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onIncrement) { Text("تسبيحة") }
            TextButton(onClick = onReset) { Text("تصفير العداد") }
        }
        Text("اختر الذكر", Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold)
        dhikrPhrases.forEach { option ->
            FilterChip(
                selected = phrase == option,
                onClick = { onSelect(option) },
                label = { Text(option) }
            )
        }
    }
}

@Composable
private fun MorePage(
    themeMode: String,
    onTheme: (String) -> Unit,
    onFeature: (String) -> Unit
) {
    val sections = listOf(
        "مواقيت الصلاة",
        "اتجاه القبلة",
        "الحديث الشريف",
        "المكتبة الإسلامية",
        "التقويم الهجري",
        "المفضلة والتنبيهات"
    )
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("الإعدادات والمزيد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مظهر التطبيق", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(themeMode == "system", { onTheme("system") }, label = { Text("النظام") })
                        FilterChip(themeMode == "light", { onTheme("light") }, label = { Text("فاتح") })
                        FilterChip(themeMode == "dark", { onTheme("dark") }, label = { Text("داكن") })
                    }
                }
            }
        }
        item { Text("أقسام قيد التجهيز", fontWeight = FontWeight.Bold) }
        items(sections) { name ->
            Card(
                Modifier.fillMaxWidth().clickable { onFeature(name) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(17.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, fontWeight = FontWeight.SemiBold)
                    Text("قريبًا", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("مصدر نص القرآن", fontWeight = FontWeight.Bold)
                    Text(
                        "Tanzil Project — النص العثماني مدرج كما ورد دون تعديل. راجع ملف الترخيص المرفق داخل التطبيق.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("رفيق القرآن • إصدار تجريبي 0.2.0", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}


private fun toArabicDigits(number: Int): String = number.toString().map { digit ->
    if (digit in '0'..'9') (digit.code - '0'.code + '٠'.code).toChar() else digit
}.joinToString("")
