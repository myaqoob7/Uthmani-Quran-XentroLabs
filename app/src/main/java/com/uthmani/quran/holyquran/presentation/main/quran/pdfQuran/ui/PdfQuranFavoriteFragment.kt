package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.ui

import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.usecase.PdfQuranUsecase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.databinding.FragmentPdfQuranListBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters.AdapterPdfQuranFavorite
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.interfaces.OnPdfQuranSurahItemClickListener
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.sealed.PdfQuranListItem

class PdfQuranFavoriteFragment :
    BaseFragment<FragmentPdfQuranListBinding>(FragmentPdfQuranListBinding::inflate),
    OnPdfQuranSurahItemClickListener {

    private val diComponent by lazy { DiComponent() }
    private val pdfQuranUsecase by lazy { PdfQuranUsecase() }

    private var adapterPdfQuranFavorite: AdapterPdfQuranFavorite? = null

    override fun onViewCreated() {
        initRecyclerView()
        initObservers()
    }

    private fun initRecyclerView() {
        adapterPdfQuranFavorite = AdapterPdfQuranFavorite(this).also { adapter ->
            binding.quranRecyclerview.adapter = adapter
            // In landscape the list has two columns: the Surah / Juz headers take a whole row
            (binding.quranRecyclerview.layoutManager as? GridLayoutManager)?.let { grid ->
                grid.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int =
                        if (adapter.getItemViewType(position) == AdapterPdfQuranFavorite.TYPE_HEADER) {
                            grid.spanCount
                        } else 1
                }
            }
        }
    }

    private fun initObservers() {
        diComponent.pdfQuranViewModel.favList.observe(viewLifecycleOwner) { originalList ->
            val surahItems =
                originalList.filter { it.category == "SURAH" }.map { PdfQuranListItem.ItemPdf(it) }
            val juzItems =
                originalList.filter { it.category == "JUZ" }.map { PdfQuranListItem.ItemPdf(it) }

            val finalList = mutableListOf<PdfQuranListItem>()
            if (surahItems.isNotEmpty()) {
                finalList.add(PdfQuranListItem.Header(getString(R.string.header_surah)))
                finalList.addAll(surahItems)
            }
            if (juzItems.isNotEmpty()) {
                finalList.add(PdfQuranListItem.Header(getString(R.string.header_juz)))
                finalList.addAll(juzItems)
            }

            adapterPdfQuranFavorite?.submitList(finalList)
            binding.pbLoading.visibility = View.GONE
            binding.llEmpty.visibility = if (finalList.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onItemClick(pdfQuranEntity: PdfQuranEntity) {
        val page = pdfQuranUsecase.getPageNumber(pdfQuranEntity)
        (parentFragment as? PdfQuranIndexFragment)?.openPage(page)
    }

    override fun onFavoriteClick(pdfQuranEntity: PdfQuranEntity) {
        diComponent.pdfQuranViewModel.toggleFavorite(pdfQuranEntity.id)
    }

    override fun onDestroyView() {
        binding.quranRecyclerview.adapter = null
        adapterPdfQuranFavorite = null
        super.onDestroyView()
    }
}
