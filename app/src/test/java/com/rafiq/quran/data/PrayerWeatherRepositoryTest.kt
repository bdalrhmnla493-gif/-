package com.rafiq.quran.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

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
