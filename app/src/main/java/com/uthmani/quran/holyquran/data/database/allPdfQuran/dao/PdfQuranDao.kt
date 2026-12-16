package com.uthmani.quran.holyquran.data.database.allPdfQuran.dao

import androidx.room.Dao
import androidx.room.Query
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import kotlinx.coroutines.flow.Flow

/**
 * The prepackaged database also holds the page numbers of other Mushaf layouts;
 * this app reads only the Uthmani columns (pageNo15Usmani, fav15LineUsmani).
 */
@Dao
interface PdfQuranDao {

    @Query("SELECT * FROM quran_table WHERE category = 'SURAH'")
    fun getAllSurahList(): Flow<List<PdfQuranEntity>>

    @Query("SELECT * FROM quran_table WHERE category = 'JUZ'")
    fun getAllJuzList(): Flow<List<PdfQuranEntity>>

    @Query("SELECT * FROM quran_table WHERE fav15LineUsmani = 1")
    fun getFavoriteList(): Flow<List<PdfQuranEntity>>

    @Query("UPDATE quran_table SET fav15LineUsmani = CASE WHEN fav15LineUsmani = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleFavorite(id: Int)

    @Query("UPDATE quran_table SET fav15LineUsmani = 0")
    suspend fun clearFavorites()

    @Query("UPDATE quran_table SET fav15LineUsmani = 1 WHERE category = 'SURAH' AND surahJuzNo IN (:surahNumbers)")
    suspend fun addSurahFavorites(surahNumbers: List<Int>)
}
