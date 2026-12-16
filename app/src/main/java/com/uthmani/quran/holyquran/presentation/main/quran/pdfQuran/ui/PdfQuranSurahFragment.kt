package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.ui

import android.view.View
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.usecase.PdfQuranUsecase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.databinding.FragmentPdfQuranListBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters.AdapterPdfQuranSurah
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.interfaces.OnPdfQuranSurahItemClickListener

class PdfQuranSurahFragment :
    BaseFragment<FragmentPdfQuranListBinding>(FragmentPdfQuranListBinding::inflate),
    OnPdfQuranSurahItemClickListener, PdfQuranListFragment {

    private val diComponent by lazy { DiComponent() }
    private val pdfQuranUsecase by lazy { PdfQuranUsecase() }
    private var adapterPdfQuranSurah: AdapterPdfQuranSurah? = null
    private var fullList: List<PdfQuranEntity> = emptyList()
    private var query = ""

    override fun onViewCreated() {
        initRecyclerView()
        initObservers()
    }

    private fun initRecyclerView() {
        binding.ivEmpty.setImageResource(R.drawable.ic_search)
        binding.mtvNoFavorites.setText(R.string.no_results)
        binding.mtvEmptyDesc.visibility = View.GONE

        adapterPdfQuranSurah = AdapterPdfQuranSurah(this).also {
            binding.quranRecyclerview.adapter = it
        }
    }

    private fun initObservers() {
        diComponent.pdfQuranViewModel.allSurahList.observe(viewLifecycleOwner) {
            fullList = it
            binding.pbLoading.visibility = View.GONE
            submitFiltered()
        }
    }

    override fun onSearchQuery(query: String) {
        this.query = query
        if (_binding != null) submitFiltered()
    }

    private fun submitFiltered() {
        val list = fullList.filterByQuery(query)
        adapterPdfQuranSurah?.submitList(list)
        binding.llEmpty.visibility =
            if (list.isEmpty() && fullList.isNotEmpty()) View.VISIBLE else View.GONE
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
        adapterPdfQuranSurah = null
        super.onDestroyView()
    }
}
