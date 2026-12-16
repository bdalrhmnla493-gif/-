package com.rafiq.quran.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File

class PrayerWeatherRepositoryTest {
    @Test
    fun normalizeTimeAcceptsApiTimesWithTimezoneSuffix() {
        assertEquals("05:12", PrayerWeatherRepository.normalizeTime("05:12 (EET)"))
        assertEquals("14:07", PrayerWeatherRepository.normalizeTime("14:07"))
        assertEquals("00:03", PrayerWeatherRepository.normalizeTime("0:03"))
    }

    @Test
    fun normalizeTimeRejectsInvalidValues() {
        assertNull(PrayerWeatherRepository.normalizeTime(null))
        assertNull(PrayerWeatherRepository.normalizeTime(""))
        assertNull(PrayerWeatherRepository.normalizeTime("24:00"))
        assertNull(PrayerWeatherRepository.normalizeTime("12:60"))
        assertNull(PrayerWeatherRepository.normalizeTime("not-a-time"))
    }

    @Test
    fun weatherCodesMapToSafeArabicDescriptions() {
        assertEquals("سماء صافية", PrayerWeatherRepository.weatherDescription(0))
        assertEquals("غائم", PrayerWeatherRepository.weatherDescription(3))
        assertEquals("أمطار", PrayerWeatherRepository.weatherDescription(63))
        assertEquals("عواصف رعدية", PrayerWeatherRepository.weatherDescription(95))
        assertEquals("حالة الطقس غير محددة", PrayerWeatherRepository.weatherDescription(100))
    }

    @Test
    fun prayerDateKeyChangesAtEgyptLocalMidnight() {
        val utc = TimeZone.getTimeZone("UTC")
        val beforeMidnight = Calendar.getInstance(utc).apply {
            clear()
            set(2026, Calendar.DECEMBER, 15, 21, 59, 59)
        }.timeInMillis
        val atMidnight = Calendar.getInstance(utc).apply {
            clear()
            set(2026, Calendar.DECEMBER, 15, 22, 0, 0)
        }.timeInMillis

        assertEquals("2026-12-15", PrayerTimesHomeSupport.dateKey(beforeMidnight))
        assertEquals("2026-12-16", PrayerTimesHomeSupport.dateKey(atMidnight))
    }

    @Test
    fun nextPrayerUsesProviderTimezoneInsteadOfDeviceTimezone() {
        val originalDefault = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            val nowUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(2026, Calendar.DECEMBER, 16, 6, 0, 0)
            }.timeInMillis
            val times = samplePrayerTimes(dhuhr = "08:05")

            val next = PrayerTimesHomeSupport.findNextPrayer(times, nowUtc)

            assertEquals("الظهر", next?.name)
            assertEquals(5 * 60 * 1000L, next?.remainingMillis)
        } finally {
            TimeZone.setDefault(originalDefault)
        }
    }

    @Test
    fun cachedPrayerTimesAreNotReusedAfterCityChanges() {
        val cairoKey = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val alexandriaKey = PrayerTimesHomeSupport.locationKey("الإسكندرية", "alexandria", 31.2001, 29.9187)
        val snapshot = PrayerTimesCacheSnapshot(
            locationKey = cairoKey,
            dateKey = "2026-12-16",
            fetchedAtEpochMillis = 1_797_465_600_000L,
            prayerTimes = samplePrayerTimes()
        )

        val restored = PrayerTimesHomeSupport.decode(PrayerTimesHomeSupport.encode(snapshot))
        assertNotNull(restored)
        assertEquals(snapshot.prayerTimes, restored!!.prayerTimes)
        assertTrue(restored.isFor(cairoKey, "2026-12-16"))
        assertFalse(restored.isFor(alexandriaKey, "2026-12-16"))
    }

    @Test
    fun nextPrayerChangesImmediatelyAtPrayerTimeBoundary() {
        val beforeDhuhr = cairoMillis(2026, Calendar.DECEMBER, 16, 11, 59, 59)
        val atDhuhr = cairoMillis(2026, Calendar.DECEMBER, 16, 12, 0, 0)
        val times = samplePrayerTimes()

        val before = PrayerTimesHomeSupport.findNextPrayer(times, beforeDhuhr)
        val after = PrayerTimesHomeSupport.findNextPrayer(times, atDhuhr)

        assertEquals("الظهر", before?.name)
        assertEquals(1_000L, before?.remainingMillis)
        assertEquals("العصر", after?.name)
    }

    @Test
    fun afterIshaNextPrayerIsFajrOnTheFollowingDay() {
        val afterIsha = cairoMillis(2026, Calendar.DECEMBER, 16, 22, 0, 0)

        val next = PrayerTimesHomeSupport.findNextPrayer(samplePrayerTimes(), afterIsha)

        assertEquals("الفجر", next?.name)
        assertEquals(7 * 60 * 60 * 1000L, next?.remainingMillis)
    }

    @Test
    fun parsedPrayerTimesIdentifyAlAdhanAndItsReportedCalculationMethod() {
        val json = """{"code":200,"data":{"timings":{"Fajr":"05:12 (EET)","Sunrise":"06:40","Dhuhr":"11:55","Asr":"14:45","Maghrib":"17:10","Isha":"18:30"},"meta":{"timezone":"Africa/Cairo","method":{"id":5,"name":"Egyptian General Authority of Survey"}}}}"""

        val times = PrayerWeatherRepository.parsePrayerTimes(json)

        assertEquals("AlAdhan API", times.sourceName)
        assertEquals(5, times.calculationMethodId)
        assertEquals("Egyptian General Authority of Survey", times.methodName)
    }

    @Test
    fun successfulFetchPersistsCompleteSnapshotInLocalDataStore() = runBlocking {
        val file = File.createTempFile("prayer-cache", ".preferences_pb").apply { delete() }
        val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { file }
        )
        val cacheKey = stringPreferencesKey("prayer_times_cache_v1")
        val location = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val fetchedAt = 1_797_465_600_000L
        val expectedTimes = samplePrayerTimes().copy(
            hijriDate = "25 جمادى الآخرة 1448",
            timezone = "Africa/Cairo",
            methodName = "Egyptian General Authority of Survey",
            sourceName = "AlAdhan API",
            calculationMethodId = 5
        )

        try {
            val result = PrayerTimesHomeSupport.refresh(
                cacheContent = store.data.first()[cacheKey],
                locationKey = location,
                dateKey = "2026-12-16",
                fetchPrayerTimes = { expectedTimes },
                persistCache = { encoded -> store.edit { it[cacheKey] = encoded } },
                nowMillis = { fetchedAt }
            )

            val saved = PrayerTimesHomeSupport.decode(store.data.first()[cacheKey])

            assertEquals(PrayerTimesAvailability.FRESH, result.availability)
            assertEquals(expectedTimes, result.snapshot?.prayerTimes)
            assertNotNull(saved)
            assertEquals(location, saved?.locationKey)
            assertEquals("2026-12-16", saved?.dateKey)
            assertEquals(fetchedAt, saved?.fetchedAtEpochMillis)
            assertEquals(expectedTimes, saved?.prayerTimes)
        } finally {
            storeScope.cancel()
            file.delete()
        }
    }

    @Test
    fun failedRefreshKeepsAndReturnsMatchingCacheAsCached() = runBlocking {
        val location = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val snapshot = PrayerTimesCacheSnapshot(
            locationKey = location,
            dateKey = "2026-12-16",
            fetchedAtEpochMillis = 1_797_465_600_000L,
            prayerTimes = samplePrayerTimes()
        )
        val originalContent = PrayerTimesHomeSupport.encode(snapshot)
        var storedContent = originalContent
        var persistCalls = 0

        val result = PrayerTimesHomeSupport.refresh(
            cacheContent = storedContent,
            locationKey = location,
            dateKey = "2026-12-16",
            fetchPrayerTimes = { throw IllegalStateException("network unavailable") },
            persistCache = {
                persistCalls++
                storedContent = it
            }
        )

        assertEquals(PrayerTimesAvailability.CACHED, result.availability)
        assertEquals(snapshot, result.snapshot)
        assertTrue(result.errorMessage?.contains("بيانات مخزنة") == true)
        assertEquals(originalContent, storedContent)
        assertEquals(0, persistCalls)
    }

    @Test
    fun previousDayCacheIsRejectedWhenTodayCannotBeFetched() = runBlocking {
        val location = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val yesterday = PrayerTimesCacheSnapshot(
            locationKey = location,
            dateKey = "2026-12-15",
            fetchedAtEpochMillis = 1_797_379_200_000L,
            prayerTimes = samplePrayerTimes()
        )
        val result = PrayerTimesHomeSupport.refresh(
            cacheContent = PrayerTimesHomeSupport.encode(yesterday),
            locationKey = location,
            dateKey = "2026-12-16",
            fetchPrayerTimes = { throw IllegalStateException("network unavailable") },
            persistCache = { throw AssertionError("must not save on failure") }
        )

        assertEquals(PrayerTimesAvailability.UNAVAILABLE, result.availability)
        assertNull(result.snapshot)
        assertTrue(result.errorMessage?.contains("لا يوجد سجل صالح") == true)
    }

    @Test
    fun corruptCacheReturnsUnavailableWhenNoFreshDataCanBeFetched() = runBlocking {
        val location = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val result = PrayerTimesHomeSupport.refresh(
            cacheContent = "{not-json",
            locationKey = location,
            dateKey = "2026-12-16",
            fetchPrayerTimes = { throw IllegalStateException("network unavailable") },
            persistCache = { throw AssertionError("must not save on failure") }
        )

        assertEquals(PrayerTimesAvailability.UNAVAILABLE, result.availability)
        assertNull(result.snapshot)
    }

    @Test
    fun changingCityDoesNotReplacePreviousCacheUntilNewFetchSucceeds() = runBlocking {
        val cairoKey = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val alexandriaKey = PrayerTimesHomeSupport.locationKey("الإسكندرية", "alexandria", 31.2001, 29.9187)
        val previousCityRecord = PrayerTimesCacheSnapshot(
            locationKey = cairoKey,
            dateKey = "2026-12-16",
            fetchedAtEpochMillis = 1_797_465_600_000L,
            prayerTimes = samplePrayerTimes()
        )
        val originalContent = PrayerTimesHomeSupport.encode(previousCityRecord)
        var persistedContent = originalContent

        val result = PrayerTimesHomeSupport.refresh(
            cacheContent = persistedContent,
            locationKey = alexandriaKey,
            dateKey = "2026-12-16",
            fetchPrayerTimes = { throw IllegalStateException("network unavailable") },
            persistCache = { persistedContent = it }
        )

        assertEquals(PrayerTimesAvailability.UNAVAILABLE, result.availability)
        assertEquals(originalContent, persistedContent)
        assertEquals(cairoKey, PrayerTimesHomeSupport.decode(persistedContent)?.locationKey)
        assertFalse(PrayerTimesHomeSupport.decode(persistedContent)?.isFor(alexandriaKey, "2026-12-16") == true)
    }

    @Test
    fun CairoMidnightStartsANewFetchForTheNewDay() {
        val location = PrayerTimesHomeSupport.locationKey("القاهرة", "cairo", 30.0444, 31.2357)
        val utc = TimeZone.getTimeZone("UTC")
        val beforeCairoMidnight = Calendar.getInstance(utc).apply {
            clear()
            set(2026, Calendar.DECEMBER, 15, 21, 59, 59)
        }.timeInMillis
        val atCairoMidnight = Calendar.getInstance(utc).apply {
            clear()
            set(2026, Calendar.DECEMBER, 15, 22, 0, 0)
        }.timeInMillis
        val dates = listOf(
            PrayerTimesHomeSupport.dateKey(beforeCairoMidnight),
            PrayerTimesHomeSupport.dateKey(beforeCairoMidnight),
            PrayerTimesHomeSupport.dateKey(atCairoMidnight),
            PrayerTimesHomeSupport.dateKey(atCairoMidnight)
        )
        var lastRequestKey: String? = null
        var fetchCalls = 0
        val requestedDates = mutableListOf<String>()

        for (dateKey in dates) {
            val requestKey = PrayerTimesHomeSupport.requestKey(location, dateKey, refreshCount = 0)
            if (PrayerTimesHomeSupport.shouldStartRequest(lastRequestKey, requestKey)) {
                lastRequestKey = requestKey
                fetchCalls++
                requestedDates += dateKey
            }
        }

        assertEquals(2, fetchCalls)
        assertEquals(listOf("2026-12-15", "2026-12-16"), requestedDates)
    }

    private fun samplePrayerTimes(
        dhuhr: String = "12:00",
        timezone: String = "Africa/Cairo"
    ) = PrayerTimes(
        fajr = "05:00",
        sunrise = "06:30",
        dhuhr = dhuhr,
        asr = "15:00",
        maghrib = "18:00",
        isha = "20:00",
        hijriDate = null,
        timezone = timezone,
        methodName = "Egyptian General Authority of Survey",
        sourceName = "AlAdhan API",
        calculationMethodId = 5
    )

    private fun cairoMillis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int
    ): Long = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo")).apply {
        clear()
        set(year, month, day, hour, minute, second)
    }.timeInMillis

}
