package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.ui

import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.getSystemService
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.QURAN_INDEX_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.databinding.FragmentPdfQuranIndexBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarPadding
import com.uthmani.quran.holyquran.utils.extentions.navigateTo
import com.uthmani.quran.holyquran.utils.extentions.popFrom
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener

/**
 * Shows only the Surah, Juz, Favorites or Bookmarks list, depending on which card was tapped on the home screen.
 */
class PdfQuranIndexFragment :
    BaseFragment<FragmentPdfQuranIndexBinding>(FragmentPdfQuranIndexBinding::inflate) {

    private val diComponent by lazy { DiComponent() }

    private val listType: Int
        get() = arguments?.getInt(ARG_TAB, TAB_SURAH) ?: TAB_SURAH

    override fun onViewCreated() {
        QURAN_INDEX_SCREEN.postFirebaseEvent()
        binding.toolbar.toolbarContent.applyStatusBarPadding()

        binding.toolbar.toolbarTitle.text = getString(
            when (listType) {
                TAB_JUZ -> R.string.tab_juz
                TAB_FAVORITE -> R.string.tab_favorite
                TAB_BOOKMARK -> R.string.tab_bookmarks
                else -> R.string.tab_surah
            }
        )
        binding.toolbar.toolbarSubtitle.text = getString(
            when (listType) {
                TAB_JUZ -> R.string.juz_count
                TAB_FAVORITE -> R.string.favorites_desc
                TAB_BOOKMARK -> R.string.bookmarks_desc
                else -> R.string.surah_count
            }
        )
        binding.toolbar.toolbarSubtitle.visibility = View.VISIBLE
        binding.toolbar.btnBack.setOnRapidClickSafeListener {
            popFrom(R.id.quranIndexFragment)
        }
        setupList()
        setupSearch()
        // Same "banner_features" banner for Surah, Juz, Favorites and Bookmarks;
        // it is destroyed with this screen's view (see BaseFragment).
        loadFeatureBanner(binding.adsPlaceHolder)
    }

    private fun setupSearch() {
        if (listType == TAB_FAVORITE || listType == TAB_BOOKMARK) return
        binding.llSearch.visibility = View.VISIBLE
        binding.etSearch.doAfterTextChanged { text ->
            val query = text?.toString().orEmpty()
            binding.btnClearSearch.visibility = if (query.isEmpty()) View.GONE else View.VISIBLE
            (childFragmentManager.findFragmentById(binding.listContainer.id) as? PdfQuranListFragment)
                ?.onSearchQuery(query)
        }
        binding.btnClearSearch.setOnClickListener { binding.etSearch.text = null }

        if (arguments?.getBoolean(ARG_FOCUS_SEARCH) == true) {
            arguments?.remove(ARG_FOCUS_SEARCH) // only on first open
            binding.etSearch.requestFocus()
            binding.etSearch.post {
                context?.getSystemService<InputMethodManager>()
                    ?.showSoftInput(binding.etSearch, InputMethodManager.SHOW_IMPLICIT)
            }
        }
    }

    private fun setupList() {
        // The child fragment is restored by the FragmentManager when coming back
        if (childFragmentManager.findFragmentById(binding.listContainer.id) != null) return
        val fragment: Fragment = when (listType) {
            TAB_JUZ -> PdfQuranJuzFragment()
            TAB_FAVORITE -> PdfQuranFavoriteFragment()
            TAB_BOOKMARK -> PdfQuranBookmarkFragment()
            else -> PdfQuranSurahFragment()
        }
        childFragmentManager.beginTransaction()
            .replace(binding.listContainer.id, fragment)
            .commit()
    }

    /** Opens the reader on [page]; the pages ship with the app. */
    fun openPage(page: Int) {
        diComponent.displayViewModel.setArgPageNumber(page)
        navigateTo(R.id.quranIndexFragment, R.id.action_quranIndexFragment_to_quranDisplayActivity)
    }

    companion object {
        const val ARG_TAB = "arg_tab"
        const val ARG_FOCUS_SEARCH = "arg_focus_search"
        const val TAB_SURAH = 0
        const val TAB_JUZ = 1
        const val TAB_FAVORITE = 2
        const val TAB_BOOKMARK = 3

        fun args(tab: Int, focusSearch: Boolean = false) =
            bundleOf(ARG_TAB to tab, ARG_FOCUS_SEARCH to focusSearch)
    }
}
