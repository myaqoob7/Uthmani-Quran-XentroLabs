package com.uthmani.quran.holyquran.common.viewmodel

import androidx.lifecycle.ViewModel
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf

/** The page the reader opens on. */
class DisplayViewModel : ViewModel() {
    private var argPageNumber: Int = UthmaniMushaf.START_PAGE

    fun setArgPageNumber(page: Int) {
        argPageNumber = page
    }

    fun getArgPageNumber(): Int = argPageNumber
}
