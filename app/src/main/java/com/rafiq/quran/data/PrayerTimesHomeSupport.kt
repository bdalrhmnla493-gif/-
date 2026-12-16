package com.rafiq.quran.data

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PrayerTimesCacheSnapshot(
    val locationKey: String,
    val dateKey: String,
    val fetchedAtEpochMillis: Long,
    val prayerTimes: PrayerTimes
) {
    fun isFor(locationKey: String, dateKey: String): Boolean =
        this.locationKey == locationKey &&
            this.dateKey == dateKey &&
            fetchedAtEpochMillis > 0L
}

data class NextPrayerSchedule(
    val name: String,
    val time: String,
    val remainingMillis: Long
)

enum class PrayerTimesAvailability {
    FRESH,
    CACHED,
    UNAVAILABLE
}

data class PrayerTimesRefreshResult(
    val snapshot: PrayerTimesCacheSnapshot?,
    val availability: PrayerTimesAvailability,
    val errorMessage: String? = null
)

/**
 * HOME-002 support: exact-city/day cache identity and timezone-aware next-prayer calculation.
 * This class does not calculate prayer times; it only uses validated times returned by the provider.
 */
object PrayerTimesHomeSupport {
    const val EGYPT_TIME_ZONE_ID = "Africa/Cairo"

    fun dateKey(nowMillis: Long, timeZoneId: String = EGYPT_TIME_ZONE_ID): String {
        val timeZone = TimeZone.getTimeZone(timeZoneId)
        require(timeZoneId == "GMT" || timeZone.id != "GMT") { "منطقة زمنية غير صالحة." }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }.format(Date(nowMillis))
    }

    fun locationKey(
        locationName: String,
        governorateId: String,
        latitude: Double,
        longitude: Double
    ): String {
        require(EgyptLocationsRepository.isValidCoordinates(latitude, longitude)) {
            "إحداثيات موقع غير صالحة."
        }
        return listOf(
            governorateId.trim(),
            locationName.trim(),
            String.format(Locale.US, "%.6f", latitude),
            String.format(Locale.US, "%.6f", longitude)
        ).joinToString("|")
    }

    fun findNextPrayer(times: PrayerTimes, nowMillis: Long): NextPrayerSchedule? {
        val requestedZone = times.timezone.ifBlank { EGYPT_TIME_ZONE_ID }
        val timeZone = TimeZone.getTimeZone(requestedZone)
        if (requestedZone != "GMT" && timeZone.id == "GMT") return null

        val candidates = listOf(
            "الفجر" to times.fajr,
            "الظهر" to times.dhuhr,
            "العصر" to times.asr,
            "المغرب" to times.maghrib,
            "العشاء" to times.isha
        )

        for ((name, rawTime) in candidates) {
            val parsed = parseTime(rawTime) ?: continue
            val candidate = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, parsed.first)
                set(Calendar.MINUTE, parsed.second)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (candidate.timeInMillis > nowMillis) {
                return NextPrayerSchedule(
                    name = name,
                    time = rawTime,
                    remainingMillis = candidate.timeInMillis - nowMillis
                )
            }
        }

        val fajr = parseTime(times.fajr) ?: return null
        val nextFajr = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, fajr.first)
            set(Calendar.MINUTE, fajr.second)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val remaining = nextFajr.timeInMillis - nowMillis
        if (remaining <= 0L) return null
        return NextPrayerSchedule("الفجر", times.fajr, remaining)
    }

    fun requestKey(locationKey: String, dateKey: String, refreshCount: Int): String =
        "$locationKey|$dateKey|$refreshCount"

    fun shouldStartRequest(lastRequestKey: String?, currentRequestKey: String): Boolean =
        currentRequestKey.isNotBlank() && lastRequestKey != currentRequestKey

    /**
     * Fetches this exact city/day, uses only a matching cache on failure, and writes only
     * after a successful provider response. A failed city change never clears the old record.
     */
    suspend fun refresh(
        cacheContent: String?,
        locationKey: String,
        dateKey: String,
        fetchPrayerTimes: suspend () -> PrayerTimes,
        persistCache: suspend (String) -> Unit,
        nowMillis: () -> Long = { System.currentTimeMillis() }
    ): PrayerTimesRefreshResult {
        val cachedSnapshot = decode(cacheContent)?.takeIf { it.isFor(locationKey, dateKey) }
        val fetchedTimes = try {
            fetchPrayerTimes()
        } catch (error: kotlinx.coroutines.CancellationException) {
            throw error
        } catch (_: Exception) {
            return PrayerTimesRefreshResult(
                snapshot = cachedSnapshot,
                availability = if (cachedSnapshot != null) {
                    PrayerTimesAvailability.CACHED
                } else {
                    PrayerTimesAvailability.UNAVAILABLE
                },
                errorMessage = if (cachedSnapshot != null) {
                    "تعذر التحديث؛ المعروض بيانات مخزنة وليست تحديثًا مباشرًا."
                } else {
                    "تعذر تحديث المواقيت ولا يوجد سجل صالح لهذا اليوم والمدينة."
                }
            )
        }

        val snapshot = PrayerTimesCacheSnapshot(
            locationKey = locationKey,
            dateKey = dateKey,
            fetchedAtEpochMillis = nowMillis(),
            prayerTimes = fetchedTimes
        )
        val persistenceError = try {
            persistCache(encode(snapshot))
            null
        } catch (error: kotlinx.coroutines.CancellationException) {
            throw error
        } catch (_: Exception) {
            "تم جلب المواقيت، لكن تعذر حفظ نسخة محلية منها."
        }

        return PrayerTimesRefreshResult(
            snapshot = snapshot,
            availability = PrayerTimesAvailability.FRESH,
            errorMessage = persistenceError
        )
    }

    fun formatLastUpdated(epochMillis: Long, timeZoneId: String = EGYPT_TIME_ZONE_ID): String =
        SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone(timeZoneId)
        }.format(Date(epochMillis))

    fun encode(snapshot: PrayerTimesCacheSnapshot): String {
        val times = snapshot.prayerTimes
        val encodedTimes = JSONObject().apply {
            put("fajr", times.fajr)
            put("sunrise", times.sunrise)
            put("dhuhr", times.dhuhr)
            put("asr", times.asr)
            put("maghrib", times.maghrib)
            put("isha", times.isha)
            put("hijriDate", times.hijriDate ?: JSONObject.NULL)
            put("timezone", times.timezone)
            put("methodName", times.methodName)
            put("sourceName", times.sourceName)
            put("calculationMethodId", times.calculationMethodId ?: JSONObject.NULL)
        }
        return JSONObject().apply {
            put("locationKey", snapshot.locationKey)
            put("dateKey", snapshot.dateKey)
            put("fetchedAtEpochMillis", snapshot.fetchedAtEpochMillis)
            put("times", encodedTimes)
        }.toString()
    }

    fun decode(content: String?): PrayerTimesCacheSnapshot? {
        if (content.isNullOrBlank()) return null
        return try {
            val root = JSONObject(content)
            val locationKey = root.optString("locationKey").takeIf { it.isNotBlank() } ?: return null
            val dateKey = root.optString("dateKey").takeIf { it.isNotBlank() } ?: return null
            val fetchedAt = root.optLong("fetchedAtEpochMillis", 0L)
            if (fetchedAt <= 0L) return null

            val encodedTimes = root.getJSONObject("times")
            val fajr = PrayerWeatherRepository.normalizeTime(encodedTimes.optString("fajr")) ?: return null
            val sunrise = PrayerWeatherRepository.normalizeTime(encodedTimes.optString("sunrise")) ?: return null
            val dhuhr = PrayerWeatherRepository.normalizeTime(encodedTimes.optString("dhuhr")) ?: return null
            val asr = PrayerWeatherRepository.normalizeTime(encodedTimes.optString("asr")) ?: return null
            val maghrib = PrayerWeatherRepository.normalizeTime(encodedTimes.optString("maghrib")) ?: return null
            val isha = PrayerWeatherRepository.normalizeTime(encodedTimes.optString("isha")) ?: return null
            val hijriValue = encodedTimes.opt("hijriDate")
            val hijriDate = hijriValue?.takeIf { it != JSONObject.NULL }?.toString()
            val methodValue = encodedTimes.opt("calculationMethodId")
            val methodId = methodValue
                ?.takeIf { it != JSONObject.NULL }
                ?.toString()
                ?.toIntOrNull()
            val timezone = encodedTimes.optString("timezone").takeIf { it.isNotBlank() } ?: return null

            val times = PrayerTimes(
                fajr = fajr,
                sunrise = sunrise,
                dhuhr = dhuhr,
                asr = asr,
                maghrib = maghrib,
                isha = isha,
                hijriDate = hijriDate,
                timezone = timezone,
                methodName = encodedTimes.optString("methodName").ifBlank { "طريقة الحساب غير محددة" },
                sourceName = encodedTimes.optString("sourceName").ifBlank { PrayerWeatherRepository.SOURCE_NAME },
                calculationMethodId = methodId
            )
            PrayerTimesCacheSnapshot(locationKey, dateKey, fetchedAt, times)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseTime(raw: String?): Pair<Int, Int>? {
        val normalized = PrayerWeatherRepository.normalizeTime(raw) ?: return null
        val pieces = normalized.split(":")
        val hour = pieces.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = pieces.getOrNull(1)?.toIntOrNull() ?: return null
        return hour to minute
    }
}
