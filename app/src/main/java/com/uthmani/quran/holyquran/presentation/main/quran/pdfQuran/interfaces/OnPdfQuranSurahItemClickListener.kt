package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.interfaces

import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity

interface OnPdfQuranSurahItemClickListener {
    fun onItemClick(pdfQuranEntity: PdfQuranEntity)
    fun onFavoriteClick(pdfQuranEntity: PdfQuranEntity)
}
