package com.uthmani.quran.holyquran.utils.utilities

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.net.toUri
import com.uthmani.quran.holyquran.BuildConfig
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.utils.extentions.showToast

private fun Activity.safeStart(intent: Intent) {
    try {
        startActivity(intent)
    } catch (ex: ActivityNotFoundException) {
        showToast(R.string.no_app_found)
    } catch (ex: Exception) {
        ex.printStackTrace()
    }
}

fun Activity?.rateUs() {
    this?.let {
        try {
            it.startActivity(
                Intent(Intent.ACTION_VIEW, "market://details?id=${it.packageName}".toUri())
            )
        } catch (ex: ActivityNotFoundException) {
            it.safeStart(
                Intent(
                    Intent.ACTION_VIEW,
                    "https://play.google.com/store/apps/details?id=${it.packageName}".toUri()
                )
            )
        }
    }
}

fun Activity?.privacyPolicy() {
    this?.let {
        it.safeStart(Intent(Intent.ACTION_VIEW, it.getString(R.string.privacy_link).toUri()))
    }
}

fun Activity?.feedback() {
    this?.let {
        val body = buildString {
            append("\n\n\n")
            append("-----------------------------\n")
            append("App: ${it.getString(R.string.app_name)} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}\n")
            append("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
        }
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf(it.getString(R.string.support_email)))
            putExtra(
                Intent.EXTRA_SUBJECT,
                it.getString(R.string.feedback_subject, it.getString(R.string.app_name))
            )
            putExtra(Intent.EXTRA_TEXT, body)
        }
        it.safeStart(emailIntent)
    }
}

fun Activity?.shareApp() {
    this?.let {
        val link = "https://play.google.com/store/apps/details?id=${it.packageName}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, it.getString(R.string.app_name))
            putExtra(Intent.EXTRA_TEXT, it.getString(R.string.share_message, link))
        }
        it.safeStart(Intent.createChooser(sendIntent, it.getString(R.string.share_app)))
    }
}

fun Activity?.openInternetSettings() {
    this?.let {
        // The panel slides over the app, the older versions have the full settings only
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else Settings.ACTION_WIRELESS_SETTINGS
        try {
            it.startActivity(Intent(action))
        } catch (ex: Exception) {
            it.safeStart(Intent(Settings.ACTION_SETTINGS))
        }
    }
}

fun Activity?.openStorageSettings() {
    this?.let {
        try {
            it.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
        } catch (ex: Exception) {
            it.safeStart(Intent(Settings.ACTION_SETTINGS))
        }
    }
}

/** Closes the app completely and opens it again. */
fun Activity?.restartApp() {
    this?.let {
        val component = it.packageManager.getLaunchIntentForPackage(it.packageName)?.component ?: return
        it.startActivity(Intent.makeRestartActivityTask(component))
        Runtime.getRuntime().exit(0)
    }
}

/** Google Play's subscription screen for this app, where a subscription is managed or cancelled. */
fun Activity?.openSubscriptions() {
    this?.let {
        it.safeStart(
            Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/account/subscriptions?package=${it.packageName}".toUri()
            )
        )
    }
}
