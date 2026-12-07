package com.rafiq.quran.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class QuranReferenceResolverTest {
    private val text = "بِسْمِ ٱللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    private val surahs = listOf(
        QuranSurah(
            number = 1,
            name = "الفاتحة",
            englishName = "The Opening",
            transliteration = "Al-Fatihah",
            revelationType = "Meccan",
            ayahs = listOf(QuranAyah(1, text), QuranAyah(2, "الْحَمْدُ لِلَّهِ"))
        ),
        QuranSurah(
            number = 2,
            name = "البقرة",
            englishName = "The Cow",
            transliteration = "Al-Baqarah",
            revelationType = "Medinan",
            ayahs = listOf(QuranAyah(1, "الم"), QuranAyah(2, "ذَٰلِكَ الْكِتَابُ"))
        )
    )

    @Test
    fun resolvesSavedReadingByExactSurahAndAyahNumbers() {
        val result = QuranReferenceResolver.resolveAyah(surahs, 2, 2)

        assertNotNull(result)
        assertEquals(2, result?.surah?.number)
        assertEquals("البقرة", result?.surah?.name)
        assertEquals(2, result?.ayah?.number)
    }

    @Test
    fun rejectsMissingAndOutOfRangeSavedPositions() {
        assertNull(QuranReferenceResolver.resolveAyah(emptyList(), 1, 1))
        assertNull(QuranReferenceResolver.resolveAyah(surahs, 0, 1))
        assertNull(QuranReferenceResolver.resolveAyah(surahs, 115, 1))
        assertNull(QuranReferenceResolver.resolveAyah(surahs, 1, 0))
        assertNull(QuranReferenceResolver.resolveAyah(surahs, 1, 8))
        assertNull(QuranReferenceResolver.resolveAyah(surahs, 3, 1))
    }

    @Test
    fun resolvesCurrentDayAyahFromNumericReferenceAndPreservesOriginalText() {
        val record = DailyAyahRecord("2026-12-07", surahNumber = 1, ayahNumber = 1)

        val result = QuranReferenceResolver.resolveDailyAyah(record, "2026-12-07", surahs)

        assertEquals(1, result?.surahNumber)
        assertEquals("الفاتحة", result?.surahName)
        assertEquals(text, result?.text)
    }

    @Test
    fun rejectsPreviousDayMissingAndMalformedDailyRecords() {
        val record = DailyAyahRecord("2026-12-06", 1, 1)
        assertNull(QuranReferenceResolver.resolveDailyAyah(record, "2026-12-07", surahs))
        assertNull(QuranReferenceResolver.resolveDailyAyah(record.copy(dateKey = ""), "2026-12-07", surahs))
        assertNull(QuranReferenceResolver.resolveDailyAyah(record.copy(dateKey = "2026/12/07"), "2026-12-07", surahs))
        assertNull(QuranReferenceResolver.resolveDailyAyah(record, "not-a-date", surahs))
    }

    @Test
    fun rejectsInvalidDailySurahAndAyahReferencesAndEmptyQuranData() {
        val today = "2026-12-07"
        val valid = DailyAyahRecord(today, 1, 1)
        assertNull(QuranReferenceResolver.resolveDailyAyah(valid.copy(surahNumber = 115), today, surahs))
        assertNull(QuranReferenceResolver.resolveDailyAyah(valid.copy(surahNumber = 2, ayahNumber = 3), today, surahs))
        assertNull(QuranReferenceResolver.resolveDailyAyah(valid, today, emptyList()))
    }

    @Test
    fun repeatedResolutionIsStableAndCopyFormatPreservesExactArabicText() {
        val record = DailyAyahRecord("2026-12-07", 1, 1)
        val first = QuranReferenceResolver.resolveDailyAyah(record, "2026-12-07", surahs)
        val second = QuranReferenceResolver.resolveDailyAyah(record, "2026-12-07", surahs)

        assertEquals(first, second)
        assertEquals(
            "﴿ ${text} ﴾ الفاتحة : 1",
            first?.let(QuranReferenceResolver::formatDailyAyahCopy)
        )
    }
}
