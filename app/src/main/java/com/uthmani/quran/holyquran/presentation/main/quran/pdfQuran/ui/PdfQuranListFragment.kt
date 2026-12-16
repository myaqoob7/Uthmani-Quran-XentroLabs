package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.ui

import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity

/**
 * Implemented by the Surah and Juz lists so the index screen can filter them.
 */
interface PdfQuranListFragment {
    fun onSearchQuery(query: String)
}

/**
 * Matches the Surah / Juz number, English name or Arabic name.
 */
fun List<PdfQuranEntity>.filterByQuery(query: String): List<PdfQuranEntity> {
    val q = query.trim()
    if (q.isEmpty()) return this
    return filter {
        it.surahJuzNo.toString() == q ||
                it.englishName.contains(q, ignoreCase = true) ||
                it.arabicName.contains(q)
    }
}
