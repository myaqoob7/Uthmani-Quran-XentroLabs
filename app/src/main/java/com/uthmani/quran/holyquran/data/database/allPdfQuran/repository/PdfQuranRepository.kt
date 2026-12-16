package com.uthmani.quran.holyquran.data.database.allPdfQuran.repository

import androidx.annotation.WorkerThread
import com.uthmani.quran.holyquran.data.database.allPdfQuran.dao.PdfQuranDao
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import kotlinx.coroutines.flow.Flow

class PdfQuranRepository(private val pdfQuranDao: PdfQuranDao) {

    val allSurahList: Flow<List<PdfQuranEntity>> = pdfQuranDao.getAllSurahList()
    val allJuzList: Flow<List<PdfQuranEntity>> = pdfQuranDao.getAllJuzList()
    val favoriteList: Flow<List<PdfQuranEntity>> = pdfQuranDao.getFavoriteList()

    @WorkerThread
    suspend fun toggleFavorite(id: Int) = pdfQuranDao.toggleFavorite(id)

    @WorkerThread
    suspend fun clearFavorites() = pdfQuranDao.clearFavorites()

    @WorkerThread
    suspend fun addDefaultFavorites() = pdfQuranDao.addSurahFavorites(DEFAULT_FAVORITE_SURAHS)

    companion object {
        /** Al-Fatiha, Al-Kahf, Ya-Seen, Ar-Rahman and Al-Mulk, favorites on the first launch. */
        val DEFAULT_FAVORITE_SURAHS = listOf(1, 18, 36, 55, 67)
    }
}
