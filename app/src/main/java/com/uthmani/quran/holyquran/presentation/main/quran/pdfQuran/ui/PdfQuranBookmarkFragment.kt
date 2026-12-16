package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.ui

import android.view.View
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.usecase.PdfQuranUsecase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.databinding.FragmentPdfQuranListBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters.AdapterPdfQuranBookmark
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters.BookmarkItem

/** The pages bookmarked in the reader the newest first. */
class PdfQuranBookmarkFragment :
    BaseFragment<FragmentPdfQuranListBinding>(FragmentPdfQuranListBinding::inflate) {

    private val diComponent by lazy { DiComponent() }
    private val pdfQuranUsecase by lazy { PdfQuranUsecase() }

    private var surahList: List<PdfQuranEntity> = emptyList()
    private var adapter: AdapterPdfQuranBookmark? = null

    override fun onViewCreated() {
        setupEmptyState()
        adapter = AdapterPdfQuranBookmark(
            onOpen = { (parentFragment as? PdfQuranIndexFragment)?.openPage(it.page) },
            onRemove = {
                diComponent.quranSharedPrefManager.removeBookmark(it.page)
                loadBookmarks()
            }
        ).also { binding.quranRecyclerview.adapter = it }

        // English Surah names come from the database, the list is shown once they are loaded
        diComponent.pdfQuranViewModel.allSurahList.observe(viewLifecycleOwner) { list ->
            surahList = list
            loadBookmarks()
        }
    }

    private fun setupEmptyState() {
        binding.ivEmpty.setImageResource(R.drawable.ic_bookmark)
        binding.mtvNoFavorites.setText(R.string.no_bookmarks)
        binding.mtvEmptyDesc.setText(R.string.no_bookmarks_desc)
    }

    /** Pages can be bookmarked in the reader, so the list is read again when coming back. */
    override fun onResume() {
        super.onResume()
        if (surahList.isNotEmpty()) loadBookmarks()
    }

    private fun loadBookmarks() {
        if (_binding == null) return
        val items = diComponent.quranSharedPrefManager.getBookmarks().map { bookmark ->
            val pair = pdfQuranUsecase.getSurahAndJuzForPage(bookmark.page)
            val surah = surahList.lastOrNull {
                pdfQuranUsecase.getPageNumber(it) <= bookmark.page
            }
            BookmarkItem(
                page = bookmark.page,
                juz = pair.second,
                surahName = surah?.englishName ?: pair.first,
                surahArabicName = surah?.arabicName ?: pair.first
            )
        }
        adapter?.submitList(items)
        binding.pbLoading.visibility = View.GONE
        binding.llEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        binding.quranRecyclerview.adapter = null
        adapter = null
        super.onDestroyView()
    }
}
