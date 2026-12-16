package com.uthmani.quran.holyquran.utils.extentions

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle

fun Activity?.isActivityExist(): Boolean {
    return this?.let {
        !it.isFinishing && !it.isDestroyed
    } ?: false
}

fun Fragment?.isFragmentActive(): Boolean {
    this ?: return false
    if (!isAdded) return false

    val viewOwner = try {
        viewLifecycleOwner   // throws if view not created / already destroyed
    } catch (_: IllegalStateException) {
        return false
    }

    return lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
            viewOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
}

fun Context?.getResString(stringId: Int): String {
    return this?.resources?.getString(stringId) ?: ""
}

fun Context?.isSystemDarkMode(): Boolean {
    if (this == null) return false
    return (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

fun Context?.showToast(message: String) {
    this?.let {
        try {
            Toast.makeText(it, message, Toast.LENGTH_SHORT).show()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }
}

fun Context?.showToast(@StringRes messageResId: Int) {
    this ?: return
    showToast(getString(messageResId))
}
