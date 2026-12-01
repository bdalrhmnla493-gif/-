package com.rafiq.quran.ui.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rafiq.quran.mushafBookmarkStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class MushafReaderTheme(val key: String, val label: String) {
    SYSTEM("system", "حسب الجهاز"),
    PAPER("paper", "ورقي فاتح"),
    WARM("warm", "ورقي دافئ"),
    NIGHT("night", "داكن");

    companion object {
        fun from(key: String?) = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class MushafFlipAxis(val key: String) {
    HORIZONTAL("horizontal"),
    VERTICAL("vertical");

    companion object {
        fun from(key: String?) = entries.firstOrNull { it.key == key } ?: HORIZONTAL
    }
}

data class MushafSettings(
    val theme: MushafReaderTheme,
    val showFrame: Boolean,
    val flipAxis: MushafFlipAxis,
    val twoPages: Boolean,
    val fullscreen: Boolean,
    val keepScreenOn: Boolean,
    val autoFlipEnabled: Boolean,
    val autoFlipSeconds: Int,
    val autoFlipNext: Boolean
)

/**
 * يقرأ ويكتب في نفس مخزن القارئ الحالي (rafiq_mushaf_bookmarks) وبنفس أسماء المفاتيح القديمة.
 * مفتاحان جديدان فقط: reader_fullscreen وauto_flip_last_seconds. لا يمسّ مفاتيح العلامات والمفضلة.
 */
class MushafSettingsRepository(context: Context) {
    private val store = context.applicationContext.mushafBookmarkStore

    private object K {
        val theme = stringPreferencesKey("reader_theme")
        val frame = booleanPreferencesKey("show_page_frame")
        val spread = booleanPreferencesKey("show_landscape_spread")
        val awake = booleanPreferencesKey("keep_screen_awake")
        val axis = stringPreferencesKey("reader_flip_axis")
        val seconds = intPreferencesKey("auto_flip_seconds")
        val direction = intPreferencesKey("auto_flip_direction")
        val lastSeconds = intPreferencesKey("auto_flip_last_seconds")
        val fullscreen = booleanPreferencesKey("reader_fullscreen")
    }

    val settings: Flow<MushafSettings> = store.data.map { p ->
        val seconds = p[K.seconds] ?: 0
        val last = (p[K.lastSeconds] ?: 0).takeIf { it > 0 } ?: 10
        MushafSettings(
            theme = MushafReaderTheme.from(p[K.theme]),
            showFrame = p[K.frame] ?: true,
            flipAxis = MushafFlipAxis.from(p[K.axis]),
            twoPages = p[K.spread] ?: true,
            fullscreen = p[K.fullscreen] ?: false,
            keepScreenOn = p[K.awake] ?: false,
            autoFlipEnabled = seconds > 0,
            autoFlipSeconds = if (seconds > 0) seconds else last,
            autoFlipNext = (p[K.direction] ?: 1) != -1
        )
    }

    suspend fun setTheme(v: MushafReaderTheme) { store.edit { it[K.theme] = v.key } }
    suspend fun setShowFrame(v: Boolean) { store.edit { it[K.frame] = v } }
    suspend fun setFlipAxis(v: MushafFlipAxis) { store.edit { it[K.axis] = v.key } }
    suspend fun setTwoPages(v: Boolean) { store.edit { it[K.spread] = v } }
    suspend fun setFullscreen(v: Boolean) { store.edit { it[K.fullscreen] = v } }
    suspend fun setKeepScreenOn(v: Boolean) { store.edit { it[K.awake] = v } }
    suspend fun setAutoFlipNext(next: Boolean) { store.edit { it[K.direction] = if (next) 1 else -1 } }

    /** التشغيل يستعيد آخر مدة، والإيقاف يحفظها ويضبط auto_flip_seconds على 0 كما يتوقع القارئ. */
    suspend fun setAutoFlip(enabled: Boolean) {
        store.edit { p ->
            val current = p[K.seconds] ?: 0
            if (enabled) {
                if (current <= 0) p[K.seconds] = (p[K.lastSeconds] ?: 0).takeIf { it > 0 } ?: 10
            } else {
                if (current > 0) p[K.lastSeconds] = current
                p[K.seconds] = 0
            }
        }
    }

    suspend fun setAutoFlipSeconds(seconds: Int) {
        store.edit { it[K.seconds] = seconds; it[K.lastSeconds] = seconds }
    }

    /** يعيد إعدادات القارئ فقط بحذف مفاتيحها (فتعود لقيمها الافتراضية). لا يمسّ العلامات ولا المفضلة. */
    suspend fun resetDefaults() {
        store.edit { p ->
            p.remove(K.theme); p.remove(K.frame); p.remove(K.spread); p.remove(K.awake)
            p.remove(K.axis); p.remove(K.seconds); p.remove(K.direction)
            p.remove(K.lastSeconds); p.remove(K.fullscreen)
        }
    }
}
