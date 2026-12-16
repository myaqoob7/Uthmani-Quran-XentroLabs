package com.uthmani.quran.holyquran.common.usecase

import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.data.offline.quran.DpPdfQuran

class PdfQuranUsecase {
    private val dpPdfQuran = DpPdfQuran()

    /** The Arabic Surah name and the Juz number [page] belongs to. */
    fun getSurahAndJuzForPage(page: Int): Pair<String, Int> {
        val surah = dpPdfQuran.surahPageList().lastOrNull { it.second <= page }?.first ?: "سُوْرَۃُ"
        val juz = dpPdfQuran.juzPageList().lastOrNull { it.second <= page }?.first ?: 1
        return Pair(surah, juz)
    }

    fun getPageNumber(entity: PdfQuranEntity): Int = entity.pageNo15Usmani

    fun isFavorite(entity: PdfQuranEntity): Boolean = entity.fav15LineUsmani == 1
}
