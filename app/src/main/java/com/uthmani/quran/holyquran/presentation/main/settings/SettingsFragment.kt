package com.uthmani.quran.holyquran.presentation.main.settings

import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.uthmani.quran.holyquran.BuildConfig
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.SETTING_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.data.offline.language.DpLanguages
import com.uthmani.quran.holyquran.databinding.FragmentSettingsBinding
import com.uthmani.quran.holyquran.databinding.ItemSettingRowBinding
import com.uthmani.quran.holyquran.databinding.ItemSwitchRowBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.dialogs.pdfQuranPagerDialog
import com.uthmani.quran.holyquran.presentation.dialogs.showThemeDialog
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarPadding
import com.uthmani.quran.holyquran.utils.extentions.navigateTo
import com.uthmani.quran.holyquran.utils.extentions.popFrom
import com.uthmani.quran.holyquran.utils.helpers.ThemeHelper
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import com.uthmani.quran.holyquran.utils.utilities.feedback
import com.uthmani.quran.holyquran.utils.utilities.privacyPolicy
import com.uthmani.quran.holyquran.utils.utilities.rateUs
import com.uthmani.quran.holyquran.utils.utilities.shareApp

class SettingsFragment :
    BaseFragment<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    private val diComponent by lazy { DiComponent() }
    private val dpLanguages by lazy { DpLanguages() }
    private var syncingSwitches = false

    override fun onViewCreated() {
        SETTING_SCREEN.postFirebaseEvent()
        binding.toolbar.toolbarContent.applyStatusBarPadding()
        binding.toolbar.toolbarTitle.text = getString(R.string.settings)
        binding.toolbar.btnBack.setOnRapidClickSafeListener { popFrom(R.id.settingsFragment) }
        initRows()
        binding.mtvVersion.text = getString(R.string.version, BuildConfig.VERSION_NAME)
    }

    /** Icon tile tints, in the same family as the home screen cards. */
    private enum class Tint(val tileRes: Int, val colorRes: Int) {
        GREEN(R.color.tintEmerald, R.color.iconEmerald),
        BLUE(R.color.tintTeal, R.color.iconTeal),
        PURPLE(R.color.tintIndigo, R.color.iconIndigo),
        GOLD(R.color.tintGold, R.color.iconGold),
        ROSE(R.color.tintRose, R.color.iconRose)
    }

    private fun ImageView.tint(tint: Tint) {
        backgroundTintList = ContextCompat.getColorStateList(context, tint.tileRes)
        imageTintList = ContextCompat.getColorStateList(context, tint.colorRes)
    }

    private fun ItemSettingRowBinding.setup(
        iconRes: Int,
        titleRes: Int,
        subtitleRes: Int? = null,
        tint: Tint = Tint.GREEN,
        action: () -> Unit
    ) {
        ivIcon.setImageResource(iconRes)
        ivIcon.tint(tint)
        mtvTitle.setText(titleRes)
        subtitleRes?.let {
            mtvSubtitle.setText(it)
            mtvSubtitle.visibility = View.VISIBLE
        }
        row.setOnRapidClickSafeListener { action() }
    }

    private fun ItemSwitchRowBinding.setup(
        iconRes: Int,
        titleRes: Int,
        subtitleRes: Int,
        isChecked: Boolean,
        tint: Tint = Tint.GREEN,
        onChanged: (Boolean) -> Unit
    ) {
        ivIcon.setImageResource(iconRes)
        ivIcon.tint(tint)
        mtvTitle.setText(titleRes)
        mtvSubtitle.setText(subtitleRes)
        swToggle.isChecked = isChecked
        swToggle.setOnCheckedChangeListener { _, checked ->
            if (!syncingSwitches) onChanged(checked)
        }
        row.setOnClickListener { swToggle.toggle() }
    }

    private fun initRows() {
        val prefs = diComponent.quranSharedPrefManager
        binding.apply {
            // General
            // Premium (hidden once purchased)
            rowPremium.setOnRapidClickSafeListener {
                navigateTo(R.id.settingsFragment, R.id.action_settingsFragment_to_premiumFragment)
            }
            rowPremium.visibility =
                if (diComponent.sharedPrefManager.isAppPurchased) View.GONE else View.VISIBLE
            rowLanguage.setup(R.drawable.ic_language, R.string.language, tint = Tint.BLUE) {
                navigateTo(R.id.settingsFragment, R.id.action_settingsFragment_to_languageFragment)
            }
            rowTheme.setup(R.drawable.ic_theme, R.string.theme, tint = Tint.PURPLE) {
                activity.showThemeDialog(diComponent.sharedPrefManager.isAppDarkModeEnabled) { mode ->
                    diComponent.sharedPrefManager.isAppDarkModeEnabled = mode
                    ThemeHelper.applyTheme(mode)
                }
            }

            // Reading
            rowVertical.setup(
                R.drawable.ic_swap_vertical, R.string.vertical, R.string.vertical_desc,
                !prefs.scrollHorizontalPdfQuran, Tint.BLUE
            ) { prefs.scrollHorizontalPdfQuran = !it }
            rowEyeShield.setup(
                R.drawable.ic_eye_shield_outline, R.string.eye_shield, R.string.eye_shield_desc,
                prefs.eyeShieldPdfQuran, Tint.GOLD
            ) { prefs.eyeShieldPdfQuran = it }
            rowGotoPage.setup(
                R.drawable.ic_page, R.string.go_to_page, R.string.go_to_page_desc, Tint.ROSE
            ) { openGoToPage() }
            rowQuickToolbar.setup(
                R.drawable.ic_toolbar, R.string.quick_toolbar, R.string.quick_toolbar_desc,
                prefs.quickToolbarPdfQuran, Tint.GREEN
            ) { prefs.quickToolbarPdfQuran = it }
            rowSound.setup(
                R.drawable.ic_sound_on, R.string.page_sound, R.string.page_sound_desc,
                prefs.pageSoundPdfQuran
            ) { prefs.pageSoundPdfQuran = it }
            rowVibration.setup(
                R.drawable.ic_vibration, R.string.page_vibration, R.string.page_vibration_desc,
                prefs.pageVibrationPdfQuran, Tint.BLUE
            ) { prefs.pageVibrationPdfQuran = it }
            rowKeepScreen.setup(
                R.drawable.ic_screen_on, R.string.keep_screen_on, R.string.keep_screen_on_desc,
                prefs.keepScreenOnPdfQuran, Tint.PURPLE
            ) { prefs.keepScreenOnPdfQuran = it }

            // Support
            rowRate.setup(R.drawable.ic_star, R.string.rate_us, R.string.rate_us_desc, Tint.GOLD) {
                activity.rateUs()
            }
            rowShare.setup(R.drawable.ic_share, R.string.share_app, R.string.share_app_desc, Tint.BLUE) {
                activity.shareApp()
            }
            rowFeedback.setup(R.drawable.ic_feedback, R.string.feedback, R.string.feedback_desc, Tint.PURPLE) {
                activity.feedback()
            }

            // About
            rowPrivacy.setup(R.drawable.ic_privacy, R.string.privacy_policy) {
                activity.privacyPolicy()
            }
        }
    }

    private fun updateValues() {
        binding.apply {
            rowLanguage.mtvValue.text =
                dpLanguages.getLanguageName(diComponent.sharedPrefManager.appLanguageCode)
            rowTheme.mtvValue.text = getString(
                when (diComponent.sharedPrefManager.isAppDarkModeEnabled) {
                    0 -> R.string.theme_dark
                    1 -> R.string.theme_light
                    else -> R.string.theme_system
                }
            )
            val prefs = diComponent.quranSharedPrefManager
            rowGotoPage.mtvValue.text = getString(R.string.page_x, prefs.resumePageNumber)
            syncingSwitches = true
            try {
                rowVertical.swToggle.isChecked = !prefs.scrollHorizontalPdfQuran
                rowEyeShield.swToggle.isChecked = prefs.eyeShieldPdfQuran
                rowQuickToolbar.swToggle.isChecked = prefs.quickToolbarPdfQuran
                rowSound.swToggle.isChecked = prefs.pageSoundPdfQuran
                rowVibration.swToggle.isChecked = prefs.pageVibrationPdfQuran
                rowKeepScreen.swToggle.isChecked = prefs.keepScreenOnPdfQuran
            } finally {
                syncingSwitches = false
            }
        }
    }

    /** Opens the reader on the page the user types. */
    private fun openGoToPage() {
        activity.pdfQuranPagerDialog { pageNumber ->
            if (!UthmaniMushaf.isValidPage(pageNumber)) return@pdfQuranPagerDialog
            diComponent.displayViewModel.setArgPageNumber(pageNumber)
            diComponent.quranSharedPrefManager.resumePageNumber = pageNumber
            navigateTo(R.id.settingsFragment, R.id.action_settingsFragment_to_quranDisplayActivity)
        }
    }

    override fun onResume() {
        super.onResume()
        updateValues()
    }
}
