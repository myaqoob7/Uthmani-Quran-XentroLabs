package com.uthmani.quran.holyquran.utils.views

import android.content.Context
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import com.google.android.material.imageview.ShapeableImageView
import kotlin.math.max

/**
 * Fills its bounds like centerCrop, but keeps the top of the image in view
 * (used for app screenshots, whose top is the meaningful part).
 */
class TopCropImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ShapeableImageView(context, attrs, defStyleAttr) {

    private val cropMatrix = Matrix()

    init {
        scaleType = ScaleType.MATRIX
    }

    override fun setFrame(l: Int, t: Int, r: Int, b: Int): Boolean {
        val changed = super.setFrame(l, t, r, b)
        applyTopCrop()
        return changed
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        applyTopCrop()
    }

    private fun applyTopCrop() {
        val d = drawable ?: return
        val viewW = (width - paddingLeft - paddingRight).toFloat()
        val viewH = (height - paddingTop - paddingBottom).toFloat()
        val dw = d.intrinsicWidth.toFloat()
        val dh = d.intrinsicHeight.toFloat()
        if (viewW <= 0f || viewH <= 0f || dw <= 0f || dh <= 0f) return
        val scale = max(viewW / dw, viewH / dh)
        cropMatrix.setScale(scale, scale)
        cropMatrix.postTranslate((viewW - dw * scale) / 2f, 0f)
        imageMatrix = cropMatrix
    }
}
