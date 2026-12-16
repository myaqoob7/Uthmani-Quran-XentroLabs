package com.uthmani.quran.holyquran.presentation.startup.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.uthmani.quran.holyquran.R

/** Onboarding pages: a real screenshot of the app in a phone frame, a chip, a title and a message. */
data class OnboardingPage(
    @DrawableRes val screenRes: Int,
    @StringRes val chipRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val messageRes: Int
) {
    companion object {
        val pages = listOf(
            OnboardingPage(
                R.drawable.onboard_screen_read,
                R.string.onboard_chip_read,
                R.string.onboard_title_read,
                R.string.onboard_message_read
            ),
            OnboardingPage(
                R.drawable.onboard_screen_browse,
                R.string.onboard_chip_browse,
                R.string.onboard_title_browse,
                R.string.onboard_message_browse
            ),
            OnboardingPage(
                R.drawable.onboard_screen_save,
                R.string.onboard_chip_save,
                R.string.onboard_title_save,
                R.string.onboard_message_save
            )
        )
    }
}
