package com.uthmani.quran.holyquran.utils.utilities

import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf

object Formulas {

    /** Horizontal paging reads right to left, so the pages are in reverse order. */
    fun getPositionFromPage(pageNumber: Int, isHorizontal: Boolean): Int {
        val page = pageNumber.coerceIn(UthmaniMushaf.START_PAGE, UthmaniMushaf.END_PAGE)
        return if (isHorizontal) UthmaniMushaf.END_PAGE - page else page - UthmaniMushaf.START_PAGE
    }

    fun getPageFromPosition(position: Int, isHorizontal: Boolean): Int =
        if (isHorizontal) UthmaniMushaf.END_PAGE - position else position + UthmaniMushaf.START_PAGE
}
