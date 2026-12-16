package com.uthmani.quran.holyquran.presentation.main.quran.display

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import android.view.ViewGroup
import androidx.viewpager2.widget.ViewPager2
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.QURAN_DISPLAY_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.common.usecase.PdfQuranUsecase
import com.uthmani.quran.holyquran.databinding.ActivityQuranDisplayBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.activities.BaseActivity
import com.uthmani.quran.holyquran.presentation.base.enums.InsetsMode
import com.uthmani.quran.holyquran.presentation.dialogs.pdfQuranPagerDialog
import com.uthmani.quran.holyquran.presentation.dialogs.pdfQuranSettingsDialog
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters.AdapterPdfQuranDisplayPager
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf
import com.uthmani.quran.holyquran.utils.extentions.dpToPx
import com.uthmani.quran.holyquran.utils.extentions.goBackPressed
import com.uthmani.quran.holyquran.utils.extentions.statusBarIconColorChange
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import com.uthmani.quran.holyquran.utils.utilities.Formulas.getPageFromPosition
import com.uthmani.quran.holyquran.utils.utilities.Formulas.getPositionFromPage

class QuranDisplayActivity :
    BaseActivity<ActivityQuranDisplayBinding>(ActivityQuranDisplayBinding::inflate) {

    private val pdfQuranUsecase by lazy { PdfQuranUsecase() }

    private val diComponent by lazy { DiComponent() }

    private var vibrator: Vibrator? = null

    private var isToolbarVisible = true

    override fun getInsetsMode(): InsetsMode = InsetsMode.EDGE_TO_EDGE

    override fun onCreated() {
        QURAN_DISPLAY_SCREEN.postFirebaseEvent()
        initInsets()
        initValues()
        initVibrator()
        setupClicks()
        setupViewpager(diComponent.quranSharedPrefManager.scrollHorizontalPdfQuran)

        goBackPressed { finish() }
    }

    /**
     * The page fills the space between the system bars; the top bar floats over it,
     * just below the status bar.
     */
    private fun initInsets() {
        val gap = dpToPx(8f)
        val side = dpToPx(10f)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            binding.toolbar.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = systemBars.top + gap
                leftMargin = systemBars.left + side
                rightMargin = systemBars.right + side
            }
            binding.pagerContainer.updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right,
                bottom = systemBars.bottom
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun goToPage(page: Int) {
        binding.viewPager.setCurrentItem(
            getPositionFromPage(page, diComponent.quranSharedPrefManager.scrollHorizontalPdfQuran),
            false
        )
    }

    private fun initValues() {
        diComponent.quranSharedPrefManager.apply {
            resumePageNumber = diComponent.displayViewModel.getArgPageNumber()
            hasReadQuran = true

            isToolbarVisible = quickToolbarPdfQuran
            toolbarVisibility(isToolbarVisible, animate = false)
            applyKeepScreenOn(keepScreenOnPdfQuran)

            applyReaderChrome()
            updatePageInfo(resumePageNumber)
        }
    }

    private fun initVibrator() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VibratorManager::class.java)
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun setupClicks() {
        binding.apply {
            btnBack.setOnRapidClickSafeListener {
                finish()
            }
            btnSettings.setOnRapidClickSafeListener {
                showSettingsDialog()
            }
            btnBookmark.setOnRapidClickSafeListener {
                toggleBookmark()
            }
        }
    }

    private fun currentPage(): Int = diComponent.quranSharedPrefManager.resumePageNumber

    private fun toggleBookmark() {
        val page = currentPage()
        val isBookmarked =
            diComponent.quranSharedPrefManager.toggleBookmark(page)
        updateBookmarkIcon(page)
        Toast.makeText(
            this,
            if (isBookmarked) getString(R.string.bookmark_added, page)
            else getString(R.string.bookmark_removed),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun updateBookmarkIcon(page: Int) {
        val isBookmarked =
            diComponent.quranSharedPrefManager.isBookmarked(page)
        binding.btnBookmark.apply {
            setImageResource(if (isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark)
            setColorFilter(
                ContextCompat.getColor(
                    this@QuranDisplayActivity,
                    if (isBookmarked) R.color.accent else R.color.readerOnBarLight
                )
            )
            contentDescription = getString(
                if (isBookmarked) R.string.remove_bookmark else R.string.bookmark_page
            )
        }
    }

    private fun setupViewpager(isHorizontal: Boolean) {
        try {
            // Horizontal paging reads right-to-left, so the first page sits at the end.
            val pages = (UthmaniMushaf.START_PAGE..UthmaniMushaf.END_PAGE).toList()
                .let { if (isHorizontal) it.reversed() else it }

            val adapter = AdapterPdfQuranDisplayPager(
                pages = pages,
                onTapCallback = {
                    isToolbarVisible = !isToolbarVisible
                    toolbarVisibility(isToolbarVisible)
                }
            )

            binding.apply {
                viewPager.unregisterOnPageChangeCallback(pageChangeCallback)
                viewPager.adapter = adapter
                viewPager.orientation =
                    if (isHorizontal) ViewPager2.ORIENTATION_HORIZONTAL else ViewPager2.ORIENTATION_VERTICAL

                val mPos = getPositionFromPage(
                    diComponent.quranSharedPrefManager.resumePageNumber,
                    isHorizontal
                )
                viewPager.setCurrentItem(mPos, false)
                viewPager.registerOnPageChangeCallback(pageChangeCallback)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        private var lastPage = -1

        override fun onPageSelected(position: Int) {
            val page = getPageFromPosition(
                position,
                diComponent.quranSharedPrefManager.scrollHorizontalPdfQuran
            )

            diComponent.quranSharedPrefManager.resumePageNumber = page
            diComponent.displayViewModel.setArgPageNumber(page)
            updatePageInfo(page)

            if (lastPage != -1 && lastPage != page) {
                vibrate()
                soundPlay()
            }
            lastPage = page
            super.onPageSelected(position)
        }
    }

    private fun updatePageInfo(page: Int) {
        val pair = pdfQuranUsecase.getSurahAndJuzForPage(page)
        binding.toolbarTitle.text = pair.first
        binding.toolbarSubtitle.text = getString(R.string.juz_page, pair.second, page)
        updateBookmarkIcon(page)
    }

    private fun vibrate() {
        if (diComponent.quranSharedPrefManager.pageVibrationPdfQuran) {
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(40)
                }
            }
        }
    }

    private fun soundPlay() {
        if (diComponent.quranSharedPrefManager.pageSoundPdfQuran) {
            try {
                val mediaPlayer = MediaPlayer.create(this, R.raw.page_swipe)
                mediaPlayer?.setOnCompletionListener { it.release() }
                mediaPlayer?.start()
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    /** Shows or hides the floating top bar, sliding it off the top edge. */
    private fun toolbarVisibility(visible: Boolean, animate: Boolean = true) {
        try {
            listOf(binding.toolbar to -1f).forEach { (bar, direction) ->
                bar.animate().cancel()
                val offset = direction * (bar.height + dpToPx(24f)).coerceAtLeast(dpToPx(120f))
                if (!animate) {
                    bar.visibility = if (visible) View.VISIBLE else View.INVISIBLE
                    bar.translationY = if (visible) 0f else offset
                    bar.alpha = if (visible) 1f else 0f
                    return@forEach
                }
                if (visible) {
                    bar.visibility = View.VISIBLE
                    bar.animate().translationY(0f).alpha(1f).setDuration(200).withEndAction(null).start()
                } else {
                    bar.animate().translationY(offset).alpha(0f).setDuration(200)
                        .withEndAction { bar.visibility = View.INVISIBLE }
                        .start()
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun applyKeepScreenOn(keepOn: Boolean) {
        if (keepOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    /**
     * The reader always shows the page artwork as stored. App light and dark
     * theme do not recolor the toolbar or the Mushaf.
     */
    private fun applyReaderChrome() {
        statusBarIconColorChange(false)
        val foregroundColor = ContextCompat.getColor(this, R.color.readerOnBarLight)
        binding.apply {
            main.setBackgroundColor(ContextCompat.getColor(this@QuranDisplayActivity, R.color.readerLight))
            btnBack.setColorFilter(foregroundColor)
            btnSettings.setColorFilter(foregroundColor)
            toolbarTitle.setTextColor(foregroundColor)
            toolbarSubtitle.setTextColor(foregroundColor)
            nightOverlay.visibility =
                if (diComponent.quranSharedPrefManager.eyeShieldPdfQuran) View.VISIBLE else View.GONE
        }
    }

    private fun showSettingsDialog() {
        val prefs = diComponent.quranSharedPrefManager
        pdfQuranSettingsDialog(
            vertical = !prefs.scrollHorizontalPdfQuran,
            eyeShield = prefs.eyeShieldPdfQuran,
            quickToolbar = prefs.quickToolbarPdfQuran,
            vibration = prefs.pageVibrationPdfQuran,
            sound = prefs.pageSoundPdfQuran,
            keepScreenOn = prefs.keepScreenOnPdfQuran,
            currentPage = prefs.resumePageNumber,
            gotoPageFunction = {
                pdfQuranPagerDialog { pageNumber -> goToPage(pageNumber) }
            },
            verticalFunction = { isEnabled ->
                prefs.scrollHorizontalPdfQuran = !isEnabled
                setupViewpager(!isEnabled)
            },
            eyeShieldFunction = { isEnabled ->
                prefs.eyeShieldPdfQuran = isEnabled
                binding.nightOverlay.visibility = if (isEnabled) View.VISIBLE else View.GONE
            },
            quickToolbarFunction = { isEnabled ->
                prefs.quickToolbarPdfQuran = isEnabled
                isToolbarVisible = isEnabled
                toolbarVisibility(isEnabled)
            },
            vibrationFunction = { isEnabled ->
                prefs.pageVibrationPdfQuran = isEnabled
            },
            soundFunction = { isEnabled ->
                prefs.pageSoundPdfQuran = isEnabled
            },
            keepScreenOnFunction = { isEnabled ->
                prefs.keepScreenOnPdfQuran = isEnabled
                applyKeepScreenOn(isEnabled)
            }
        )
    }

    override fun onDestroy() {
        binding.viewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }
}
