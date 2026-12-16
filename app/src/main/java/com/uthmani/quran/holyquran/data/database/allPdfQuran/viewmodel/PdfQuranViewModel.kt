package com.uthmani.quran.holyquran.data.database.allPdfQuran.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.data.database.allPdfQuran.repository.PdfQuranRepository
import kotlinx.coroutines.launch

class PdfQuranViewModel(private val repository: PdfQuranRepository) : ViewModel() {

    val allSurahList: LiveData<List<PdfQuranEntity>> = repository.allSurahList.asLiveData()
    val allJuzList: LiveData<List<PdfQuranEntity>> = repository.allJuzList.asLiveData()
    val favList: LiveData<List<PdfQuranEntity>> = repository.favoriteList.asLiveData()

    fun toggleFavorite(id: Int) = viewModelScope.launch { repository.toggleFavorite(id) }

    fun clearFavorites() = viewModelScope.launch { repository.clearFavorites() }

    fun addDefaultFavorites() = viewModelScope.launch { repository.addDefaultFavorites() }
}
