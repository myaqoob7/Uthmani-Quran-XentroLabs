package com.uthmani.quran.holyquran.presentation.main.quran.utils

import java.util.Locale

/**
 * The only Mushaf of this app: the Uthmani script Mushaf, 521 pages.
 * The pages ship in the install-time asset pack "uthmani_pages" and are read
 * straight from the APK assets, nothing is downloaded or copied.
 */
object UthmaniMushaf {
    const val START_PAGE = 1
    const val END_PAGE = 521
    const val TOTAL_PAGES = END_PAGE - START_PAGE + 1

    const val SURAH_COUNT = 114
    const val JUZ_COUNT = 30

    private const val ASSET_FOLDER = "uthmani_pages"

    /** The asset path of [page], e.g. uthmani_pages/page_001.webp */
    fun pageAssetPath(page: Int): String =
        String.format(Locale.US, "%s/page_%03d.webp", ASSET_FOLDER, page)

    fun isValidPage(page: Int): Boolean = page in START_PAGE..END_PAGE

    /** 0..100, how far [page] is into the Mushaf. */
    fun progressPercent(page: Int): Int =
        ((page.coerceIn(START_PAGE, END_PAGE) - START_PAGE) * 100f / (TOTAL_PAGES - 1)).toInt()
}
