package com.uthmani.quran.holyquran.utils.extentions

import android.app.Activity
import android.content.Context
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.doOnAttach
import androidx.core.view.updatePadding

fun Activity.statusBarIconColorChange(isDarkMode: Boolean) {
    try {
        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = !isDarkMode
        windowInsetsController.isAppearanceLightNavigationBars = !isDarkMode
    } catch (ex: Exception) {
        ex.printStackTrace()
    }
}

fun Context.getScreenWidth(): Int = resources.displayMetrics.widthPixels

fun Context.dpToPx(dp: Float): Int = (dp * resources.displayMetrics.density + 0.5f).toInt()

/**
 * Adds the status bar height on top of the view's own top padding,
 * for screens drawn edge to edge under the status bar.
 */
fun View.applyStatusBarPadding() {
    val initialTop = paddingTop
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        view.updatePadding(top = initialTop + insets.getInsets(WindowInsetsCompat.Type.statusBars()).top)
        insets
    }
    if (isAttachedToWindow) ViewCompat.requestApplyInsets(this)
    else doOnAttach { ViewCompat.requestApplyInsets(it) }
}

/**
 * Sizes the view to the status bar, as a backdrop behind it
 * where no header runs under the status bar (the landscape home screen).
 */
fun View.applyStatusBarHeight() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val height = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
        if (view.layoutParams.height != height) {
            view.layoutParams = view.layoutParams.apply { this.height = height }
        }
        insets
    }
    if (isAttachedToWindow) ViewCompat.requestApplyInsets(this)
    else doOnAttach { ViewCompat.requestApplyInsets(it) }
}

/**
 * Adds the system bar heights (and side cutouts) to the view's own padding,
 * for screens drawn edge to edge. [top] / [bottom] choose which edges are padded.
 */
fun View.applySystemBarsPadding(top: Boolean = true, bottom: Boolean = true) {
    val initialLeft = paddingLeft
    val initialTop = paddingTop
    val initialRight = paddingRight
    val initialBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        view.setPadding(
            initialLeft + bars.left,
            initialTop + if (top) bars.top else 0,
            initialRight + bars.right,
            initialBottom + if (bottom) bars.bottom else 0
        )
        insets
    }
    if (isAttachedToWindow) ViewCompat.requestApplyInsets(this)
    else doOnAttach { ViewCompat.requestApplyInsets(it) }
}

/** Sets status bar and navigation bar icon colors separately. */
fun Activity.systemBarIcons(lightStatusBarBackground: Boolean, lightNavigationBarBackground: Boolean) {
    try {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = lightStatusBarBackground
            isAppearanceLightNavigationBars = lightNavigationBarBackground
        }
    } catch (ex: Exception) {
        ex.printStackTrace()
    }
}
