package com.uthmani.quran.holyquran.presentation.dialogs

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.view.Window
import android.view.WindowManager
import com.uthmani.quran.holyquran.R
import java.lang.ref.WeakReference

/**
 * Full-screen "Loading ad" screen shown while an ad is fetched.
 * It closes itself after [timeoutMillis] (or earlier through [hide]) and then
 * calls the `onDismiss` callback exactly once.
 */
class LoadingDialog {

    private var dialog: Dialog? = null
    private val handler = Handler(Looper.getMainLooper())
    private var callbackInvoked = false
    private var ownerRef: WeakReference<Activity>? = null

    fun show(
        activity: Activity?,
        timeoutMillis: Long = 5000L,
        onDismiss: (() -> Unit)? = null,
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onDismiss?.invoke()
            return
        }
        if (dialog?.isShowing == true) return

        callbackInvoked = false
        ownerRef = WeakReference(activity)
        try {
            dialog = Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply {
                requestWindowFeature(Window.FEATURE_NO_TITLE)
                setContentView(R.layout.layout_ad_loading)
                setCancelable(false)
                setCanceledOnTouchOutside(false)
                window?.apply {
                    setLayout(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                }
                setOnDismissListener { invokeCallbackOnce(onDismiss) }
                show()
            }
            handler.postDelayed({ hide() }, timeoutMillis)
        } catch (_: Exception) {
            dialog = null
            invokeCallbackOnce(onDismiss)
        }
    }

    fun hide() {
        handler.removeCallbacksAndMessages(null)
        try {
            dialog?.dismiss()
        } catch (_: Exception) {
            // Window already gone; nothing to do.
        } finally {
            dialog = null
            ownerRef = null
        }
    }

    fun isShowing(): Boolean = dialog?.isShowing == true

    fun isShownOn(activity: Activity): Boolean = isShowing() && ownerRef?.get() === activity

    private fun invokeCallbackOnce(callback: (() -> Unit)?) {
        if (callbackInvoked) return
        callbackInvoked = true
        callback?.invoke()
    }
}
