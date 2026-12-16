package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.sealed

import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity

sealed class PdfQuranListItem {
    data class Header(val title: String) : PdfQuranListItem()
    data class ItemPdf(val entity: PdfQuranEntity) : PdfQuranListItem()
}
