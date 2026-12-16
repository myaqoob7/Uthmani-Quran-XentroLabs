package com.uthmani.quran.holyquran.utils.extentions

import android.animation.ObjectAnimator
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.view.animation.CycleInterpolator
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

/**
 * Shakes the view horizontally every [pauseDuration] ms while [lifecycle] is resumed.
 * Call once (e.g. with the fragment's viewLifecycleOwner.lifecycle); it stops on pause
 * and cleans up on destroy by itself.
 */
fun View.startSmoothShakeLoop(
    lifecycle: Lifecycle,
    distanceDp: Float = 12f,
    shakes: Float = 2f,
    shakeDuration: Long = 600,
    pauseDuration: Long = 1500
) {
    val distancePx = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        distanceDp,
        resources.displayMetrics
    )

    val handler = Handler(Looper.getMainLooper())
    var animator: ObjectAnimator? = null
    var isActive = false

    fun stop() {
        isActive = false
        handler.removeCallbacksAndMessages(null)
        animator?.cancel()
        translationX = 0f
    }

    fun startShake() {
        if (!isActive) return
        animator = ObjectAnimator.ofFloat(this, View.TRANSLATION_X, 0f, distancePx).apply {
            interpolator = CycleInterpolator(shakes)
            duration = shakeDuration
            start()
        }
        handler.postDelayed({ startShake() }, shakeDuration + pauseDuration)
    }

    lifecycle.addObserver(object : DefaultLifecycleObserver {
        override fun onResume(owner: LifecycleOwner) {
            if (isActive) return
            isActive = true
            startShake()
        }

        override fun onPause(owner: LifecycleOwner) = stop()

        override fun onDestroy(owner: LifecycleOwner) {
            stop()
            owner.lifecycle.removeObserver(this)
        }
    })
}
