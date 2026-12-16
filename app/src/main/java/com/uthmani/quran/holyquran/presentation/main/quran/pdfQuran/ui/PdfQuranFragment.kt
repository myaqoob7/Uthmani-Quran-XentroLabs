package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.ui

import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.QURAN_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.common.usecase.PdfQuranUsecase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.databinding.FragmentPdfQuranBinding
import com.uthmani.quran.holyquran.databinding.ItemHomeBrowseCardBinding
import com.uthmani.quran.holyquran.databinding.ItemQuickSurahBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.MainActivity
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.dialogs.pdfQuranPagerDialog
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarHeight
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarPadding
import com.uthmani.quran.holyquran.utils.extentions.navigateTo
import com.uthmani.quran.holyquran.utils.helpers.DateHelper
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener

/**
 * Home: compact header, the continue reading card, quick access Surahs,
 * browse cards and go to page.
 */
class PdfQuranFragment :
    BaseFragment<FragmentPdfQuranBinding>(FragmentPdfQuranBinding::inflate) {

    private val pdfQuranUsecase by lazy { PdfQuranUsecase() }
    private val diComponent by lazy { DiComponent() }

    private var surahList: List<PdfQuranEntity> = emptyList()

    override fun onViewCreated() {
        QURAN_SCREEN.postFirebaseEvent()
        binding.clHeaderContent.applyStatusBarPadding()
        initStatusBarBackdrop()
        initValues()
        setupBrowseCards()
        setupClicks()
        initObservers()
    }

    /** The list scrolls under the status bar: an emerald backdrop fades in behind it. */
    private fun initStatusBarBackdrop() {
        binding.statusBarBg.applyStatusBarHeight()
        binding.scrollView.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
            val fadeEnd = (binding.flHeader.height - binding.statusBarBg.height * 2).coerceAtLeast(1)
            binding.statusBarBg.alpha = (scrollY.toFloat() / fadeEnd).coerceIn(0f, 1f)
        })
    }

    private fun initValues() {
        val prefs = diComponent.quranSharedPrefManager
        if (!prefs.defaultFavoritesAdded) {
            prefs.defaultFavoritesAdded = true
            diComponent.pdfQuranViewModel.addDefaultFavorites()
        }
    }

    private fun ItemHomeBrowseCardBinding.setup(
        iconRes: Int,
        titleRes: Int,
        subtitleRes: Int,
        tileTintRes: Int,
        iconTintRes: Int,
        action: () -> Unit
    ) {
        val context = root.context
        ivIcon.setImageResource(iconRes)
        ivIcon.backgroundTintList = ContextCompat.getColorStateList(context, tileTintRes)
        ivIcon.imageTintList = ContextCompat.getColorStateList(context, iconTintRes)
        ivWatermark.setImageResource(iconRes)
        ivWatermark.imageTintList = ContextCompat.getColorStateList(context, iconTintRes)
        mtvTitle.setText(titleRes)
        mtvSubtitle.setText(subtitleRes)
        card.clipToOutline = true
        card.setOnRapidClickSafeListener {
            action()
            showHomeItemInter()
        }
    }

    /**
     * "inter_all" acts on home item clicks. navigate() commits on the next loop turn, and an
     * ad shown right away would pause the activity before that commit, so it is posted.
     */
    private fun showHomeItemInter() {
        view?.post {
            (activity as? MainActivity)?.onHomeItemInter()
        }
    }

    private fun setupBrowseCards() {
        binding.apply {
            cardSurah.setup(
                R.drawable.ic_list, R.string.surah_index, R.string.surah_count,
                R.color.tintEmerald, R.color.iconEmerald
            ) { openIndex(PdfQuranIndexFragment.TAB_SURAH) }
            cardJuz.setup(
                R.drawable.ic_layers, R.string.juz_index, R.string.juz_count,
                R.color.tintTeal, R.color.iconTeal
            ) { openIndex(PdfQuranIndexFragment.TAB_JUZ) }
            cardFavorite.setup(
                R.drawable.ic_star, R.string.tab_favorite, R.string.favorites_desc,
                R.color.tintGold, R.color.iconGold
            ) { openIndex(PdfQuranIndexFragment.TAB_FAVORITE) }
            cardBookmark.setup(
                R.drawable.ic_bookmark, R.string.tab_bookmarks, R.string.bookmarks_desc,
                R.color.tintRose, R.color.iconRose
            ) { openIndex(PdfQuranIndexFragment.TAB_BOOKMARK) }

            mtvGoToPageDesc.text = getString(R.string.go_to_page_range, UthmaniMushaf.TOTAL_PAGES)
        }
    }

    private fun setupClicks() {
        binding.apply {
            btnResume.setOnRapidClickSafeListener { openResume() }
            clResume.setOnRapidClickSafeListener { openResume() }
            btnPremium.setOnRapidClickSafeListener {
                navigateTo(R.id.quranFragment, R.id.action_quranFragment_to_premiumFragment)
            }
            btnSettings.setOnRapidClickSafeListener {
                navigateTo(R.id.quranFragment, R.id.action_quranFragment_to_settingsFragment)
            }
            cardGoToPage.setOnRapidClickSafeListener {
                activity.pdfQuranPagerDialog { page -> openPage(page) }
            }
        }
    }

    private fun openIndex(tab: Int) {
        navigateTo(
            R.id.quranFragment,
            R.id.action_quranFragment_to_quranIndexFragment,
            PdfQuranIndexFragment.args(tab)
        )
    }

    private fun openResume() {
        openPage(diComponent.quranSharedPrefManager.resumePageNumber)
    }

    /** Opens the reader on [page]; the pages ship with the app. */
    fun openPage(page: Int) {
        diComponent.displayViewModel.setArgPageNumber(page)
        navigateTo(R.id.quranFragment, R.id.action_quranFragment_to_quranDisplayActivity)
    }

    /** Quick access chips: a few Surahs that are often read on their own. */
    private fun setupQuickAccess() {
        if (_binding == null || surahList.isEmpty()) return
        val container = binding.llQuick
        container.removeAllViews()
        QUICK_SURAHS.mapNotNull { no ->
            surahList.firstOrNull { it.surahJuzNo == no }
        }.forEach { surah ->
            val chip = ItemQuickSurahBinding.inflate(layoutInflater, container, false)
            chip.mtvArabic.text = surah.arabicName
            chip.mtvName.text = surah.englishName
            chip.chip.setOnRapidClickSafeListener {
                openPage(pdfQuranUsecase.getPageNumber(surah))
            }
            container.addView(chip.root)
        }
    }

    private fun setResumeValues() {
        if (_binding == null) return
        try {
            val prefs = diComponent.quranSharedPrefManager
            val page = prefs.resumePageNumber
            val pair = pdfQuranUsecase.getSurahAndJuzForPage(page)
            val surah = surahList.lastOrNull { pdfQuranUsecase.getPageNumber(it) <= page }

            binding.apply {
                mtvResumeLabel.text = getString(
                    if (prefs.hasReadQuran) R.string.last_read else R.string.start_reading
                )
                mtvTitle.text = surah?.englishName ?: pair.first
                mtvArabic.text = surah?.arabicName.orEmpty()
                mtvSubtitle.text = getString(R.string.juz_page, pair.second, page)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun updateBookmarkCount() {
        if (_binding == null) return
        val bookmarks = diComponent.quranSharedPrefManager.getBookmarks().size
        binding.cardBookmark.mtvCount.text = bookmarks.toString()
        binding.cardBookmark.mtvCount.visibility = if (bookmarks == 0) View.GONE else View.VISIBLE
    }

    private fun initObservers() {
        diComponent.pdfQuranViewModel.allSurahList.observe(viewLifecycleOwner) { list ->
            surahList = list
            setResumeValues()
            setupQuickAccess()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mtvDate.text = DateHelper.gregorianAndHijriDate()
        binding.btnPremium.visibility =
            if (diComponent.sharedPrefManager.isAppPurchased) View.GONE else View.VISIBLE
        setResumeValues()
        updateBookmarkCount()
    }

    companion object {
        /** Al-Fatiha, Al-Kahf, Ya-Sin, Ar-Rahman, Al-Mulk */
        private val QUICK_SURAHS = listOf(1, 18, 36, 55, 67)
    }
}
