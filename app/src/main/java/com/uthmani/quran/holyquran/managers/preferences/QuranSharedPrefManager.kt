package com.uthmani.quran.holyquran.managers.preferences

import android.content.SharedPreferences
import androidx.core.content.edit
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf

private const val RESUME_PAGE_NUMBER_KEY = "resume_page_number_uthmani"
private const val PDF_QURAN_PAGE_SOUND_KEY = "pdf_quran_page_sound"
private const val PDF_QURAN_PAGE_VIBRATION_KEY = "pdf_quran_page_vibration"
private const val PDF_QURAN_EYE_SHIELD_KEY = "pdf_quran_page_eye_shield"
private const val PDF_QURAN_QUICK_TOOLBAR_KEY = "pdf_quran_quick_toolbar"
private const val PDF_QURAN_SCROLL_HORIZONTAL_KEY = "pdf_quran_scroll_horizontal"
private const val PDF_QURAN_KEEP_SCREEN_ON_KEY = "pdf_quran_keep_screen_on"
private const val PDF_QURAN_HAS_READ_KEY = "pdf_quran_has_read"
private const val PDF_QURAN_BOOKMARKS_KEY = "pdf_quran_bookmarks_uthmani"
private const val PDF_QURAN_DEFAULT_FAVORITES_KEY = "pdf_quran_default_favorites_added"

/** A page saved from the reader, [time] is when it was saved. */
data class PageBookmark(val page: Int, val time: Long)

class QuranSharedPrefManager(private val sharedPreferences: SharedPreferences) {

    var scrollHorizontalPdfQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_SCROLL_HORIZONTAL_KEY, true)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_SCROLL_HORIZONTAL_KEY, value) }

    var quickToolbarPdfQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_QUICK_TOOLBAR_KEY, true)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_QUICK_TOOLBAR_KEY, value) }

    var eyeShieldPdfQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_EYE_SHIELD_KEY, false)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_EYE_SHIELD_KEY, value) }

    var pageVibrationPdfQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_PAGE_VIBRATION_KEY, true)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_PAGE_VIBRATION_KEY, value) }

    var pageSoundPdfQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_PAGE_SOUND_KEY, false)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_PAGE_SOUND_KEY, value) }

    var keepScreenOnPdfQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_KEEP_SCREEN_ON_KEY, true)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_KEEP_SCREEN_ON_KEY, value) }

    /** True once the reader was opened, the home card then says "Continue" instead of "Start". */
    var hasReadQuran: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_HAS_READ_KEY, false)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_HAS_READ_KEY, value) }

    /** The last page read in the Uthmani Mushaf. */
    var resumePageNumber: Int
        get() = sharedPreferences.getInt(RESUME_PAGE_NUMBER_KEY, UthmaniMushaf.START_PAGE)
            .coerceIn(UthmaniMushaf.START_PAGE, UthmaniMushaf.END_PAGE)
        set(value) = sharedPreferences.edit { putInt(RESUME_PAGE_NUMBER_KEY, value) }

    /** The famous Surahs are added to the favorites only once, on the first launch. */
    var defaultFavoritesAdded: Boolean
        get() = sharedPreferences.getBoolean(PDF_QURAN_DEFAULT_FAVORITES_KEY, false)
        set(value) = sharedPreferences.edit { putBoolean(PDF_QURAN_DEFAULT_FAVORITES_KEY, value) }

    /** The bookmarked pages, the most recently saved first. */
    fun getBookmarks(): List<PageBookmark> =
        sharedPreferences.getStringSet(PDF_QURAN_BOOKMARKS_KEY, emptySet())
            .orEmpty()
            .mapNotNull { entry ->
                val parts = entry.split(':')
                val page = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
                PageBookmark(page, parts.getOrNull(1)?.toLongOrNull() ?: 0L)
            }
            .sortedByDescending { it.time }

    fun isBookmarked(page: Int): Boolean = getBookmarks().any { it.page == page }

    /** Adds or removes the bookmark of [page], returns true when the page is now bookmarked. */
    fun toggleBookmark(page: Int): Boolean {
        val current = getBookmarks()
        val updated = if (current.any { it.page == page }) {
            current.filterNot { it.page == page }
        } else {
            current + PageBookmark(page, System.currentTimeMillis())
        }
        saveBookmarks(updated)
        return updated.any { it.page == page }
    }

    fun removeBookmark(page: Int) {
        saveBookmarks(getBookmarks().filterNot { it.page == page })
    }

    private fun saveBookmarks(list: List<PageBookmark>) {
        sharedPreferences.edit {
            putStringSet(PDF_QURAN_BOOKMARKS_KEY, list.map { "${it.page}:${it.time}" }.toSet())
        }
    }
}
