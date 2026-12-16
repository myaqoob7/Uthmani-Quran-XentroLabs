package com.uthmani.quran.holyquran.presentation.startup

import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.billing.BillingHelper
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.SPLASH_PREMIUM_NOT_AVAILABLE
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.STARTUP_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.databinding.ActivityStartupBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.MainActivity
import com.uthmani.quran.holyquran.presentation.base.activities.BaseActivity
import com.uthmani.quran.holyquran.presentation.base.enums.InsetsMode
import com.uthmani.quran.holyquran.utils.extentions.goBackPressed
import com.uthmani.quran.holyquran.utils.extentions.systemBarIcons
import com.uthmani.quran.holyquran.utils.helpers.LocaleHelper.applyLanguage

class StartupActivity : BaseActivity<ActivityStartupBinding>(ActivityStartupBinding::inflate) {

    private var navController: NavController? = null
    private val diComponent by lazy { DiComponent() }

    /** Every startup screen draws under the system bars and pads itself. */
    override fun getInsetsMode(): InsetsMode = InsetsMode.EDGE_TO_EDGE

    override fun initSplashScreen() {
        installSplashScreen()
    }

    override fun onCreated() {
        STARTUP_SCREEN.postFirebaseEvent()

        // Restore purchase state and cache products so the premium screen opens ready.
        BillingHelper.connectAndFetch(diComponent)

        initNavController()
        initNavListener()

        goBackPressed {}
    }

    private fun initNavController() {
        navController =
            (supportFragmentManager.findFragmentById(binding.startupNavHostFragment.id) as NavHostFragment).navController
    }

    private val navDestinationListener =
        NavController.OnDestinationChangedListener { _, destination, _ ->
            val isLightTheme = resources.getBoolean(R.bool.isLightTheme)
            when (destination.id) {
                R.id.startupFragment -> {
                    binding.mainLayout.background = ContextCompat.getDrawable(this, R.drawable.bg_hero)
                    systemBarIcons(lightStatusBarBackground = false, lightNavigationBarBackground = false)
                }

                R.id.startupPremiumFragment -> {
                    binding.mainLayout.setBackgroundColor(
                        ContextCompat.getColor(this, R.color.premium_background)
                    )
                    systemBarIcons(lightStatusBarBackground = false, lightNavigationBarBackground = false)
                }

                else -> {
                    binding.mainLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.background))
                    systemBarIcons(isLightTheme, isLightTheme)
                }
            }
        }

    private fun initNavListener() {
        navController?.addOnDestinationChangedListener(navDestinationListener)
    }

    /** Startup premium is offered only when products are loaded and the user is not premium. */
    fun canShowStartupPremium(): Boolean {
        val available = diComponent.sharedPrefManager.isAppPurchased.not() &&
                diComponent.subscriptionViewModel.isEmpty().not()
        if (!available) SPLASH_PREMIUM_NOT_AVAILABLE.postFirebaseEvent()
        return available
    }

    fun moveActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        applyLanguage(this)
        finish()
    }

    override fun onDestroy() {
        navController?.removeOnDestinationChangedListener(navDestinationListener)
        super.onDestroy()
    }
}
