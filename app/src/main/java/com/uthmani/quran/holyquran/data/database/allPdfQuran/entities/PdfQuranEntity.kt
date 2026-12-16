package com.uthmani.quran.holyquran.data.database.allPdfQuran.entities

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Mirrors the prepackaged `quran/pdf_quran.db` schema exactly,
 * Room validates every column when the database is opened from asset.
 */
@Keep
@Entity(tableName = "quran_table")
data class PdfQuranEntity(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    @ColumnInfo("surahJuzNo") var surahJuzNo: Int,
    @ColumnInfo("category") var category: String,
    @ColumnInfo("englishName") var englishName: String,
    @ColumnInfo("arabicName") var arabicName: String,
    @ColumnInfo("surahRevealed") var surahRevealed: String = "",
    @ColumnInfo("totalAyat") var totalAyat: Int = 0,
    @ColumnInfo("pageNo16bw") var pageNo16bw: Int,
    @ColumnInfo("pageNo16Color") var pageNo16Color: Int,
    @ColumnInfo("pageNo16Tajw") var pageNo16Tajw: Int,
    @ColumnInfo("pageNo15bw") var pageNo15bw: Int,
    @ColumnInfo("pageNo15Color") var pageNo15Color: Int,
    @ColumnInfo("pageNo15Tajw") var pageNo15Tajw: Int,
    @ColumnInfo("pageNo15Usmani") var pageNo15Usmani: Int,
    @ColumnInfo("pageNo13bw") var pageNo13bw: Int,
    @ColumnInfo("pageNo13Color") var pageNo13Color: Int,
    @ColumnInfo("pageNo13Tajw") var pageNo13Tajw: Int,
    @ColumnInfo("fav16LineBW") var fav16LineBW: Int = 0,
    @ColumnInfo("fav16LineColor") var fav16LineColor: Int = 0,
    @ColumnInfo("fav16LineTajwed") var fav16LineTajwed: Int = 0,
    @ColumnInfo("fav15LineBW") var fav15LineBW: Int = 0,
    @ColumnInfo("fav15LineColor") var fav15LineColor: Int = 0,
    @ColumnInfo("fav15LineTajwed") var fav15LineTajwed: Int = 0,
    @ColumnInfo("fav15LineUsmani") var fav15LineUsmani: Int = 0,
    @ColumnInfo("fav13LineBW") var fav13LineBW: Int = 0,
    @ColumnInfo("fav13LineColor") var fav13LineColor: Int = 0,
    @ColumnInfo("fav13LineTajwed") var fav13LineTajwed: Int = 0
)
