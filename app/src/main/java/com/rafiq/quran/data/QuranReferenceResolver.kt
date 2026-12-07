package com.rafiq.quran.data

data class DailyAyahRecord(
    val dateKey: String,
    val surahNumber: Int,
    val ayahNumber: Int
)

data class ResolvedQuranAyah(
    val surah: QuranSurah,
    val ayah: QuranAyah
)

data class DailyAyahContent(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val text: String
)

/**
 * Resolves Quran references by their stable numeric identifiers.
 * Original Uthmani text is returned unchanged from QuranRepository data.
 */
object QuranReferenceResolver {
    private val dateKeyPattern = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun resolveAyah(
        surahs: List<QuranSurah>,
        surahNumber: Int,
        ayahNumber: Int
    ): ResolvedQuranAyah? {
        if (surahNumber !in 1..114 || ayahNumber < 1) return null
        val surah = surahs.firstOrNull { it.number == surahNumber } ?: return null
        val ayah = surah.ayahs.firstOrNull { it.number == ayahNumber } ?: return null
        return ResolvedQuranAyah(surah, ayah)
    }

    fun resolveDailyAyah(
        record: DailyAyahRecord,
        currentDateKey: String,
        surahs: List<QuranSurah>
    ): DailyAyahContent? {
        if (!dateKeyPattern.matches(currentDateKey) ||
            !dateKeyPattern.matches(record.dateKey) ||
            record.dateKey != currentDateKey
        ) return null

        val resolved = resolveAyah(surahs, record.surahNumber, record.ayahNumber) ?: return null
        return DailyAyahContent(
            surahNumber = resolved.surah.number,
            surahName = resolved.surah.name,
            ayahNumber = resolved.ayah.number,
            text = resolved.ayah.text
        )
    }

    fun formatDailyAyahCopy(ayah: DailyAyahContent): String =
        "﴿ ${ayah.text} ﴾ ${ayah.surahName} : ${ayah.ayahNumber}"
}
