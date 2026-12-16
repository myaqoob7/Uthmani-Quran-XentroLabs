package com.uthmani.quran.holyquran.utils.views

import android.content.Context
import android.content.res.Configuration
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.viewpager2.widget.ViewPager2
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.utils.views.subscaleview.ImageSource
import com.uthmani.quran.holyquran.utils.views.subscaleview.SubsamplingScaleImageView

class QuranReaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val imageView: SubsamplingScaleImageView

    init {
        LayoutInflater.from(context).inflate(R.layout.view_quran_reader, this, true)
        imageView = findViewById(R.id.readerImageView)

        setup()
    }

    private fun setup() {
        imageView.setMinimumScaleType(SubsamplingScaleImageView.SCALE_TYPE_CENTER_INSIDE)
        imageView.maxScale = 5f
        imageView.isQuickScaleEnabled = true
        imageView.isZoomEnabled = true
        imageView.isPanEnabled = true

        imageView.setOnStateChangedListener(object :
            SubsamplingScaleImageView.DefaultOnStateChangedListener() {

            override fun onScaleChanged(newScale: Float, origin: Int) {
                handleViewPagerIntercept(newScale)
            }
        })
    }

    private fun handleViewPagerIntercept(scale: Float) {
        val parentViewPager = parent.parent
        if (parentViewPager is ViewPager2) {
            parentViewPager.isUserInputEnabled = scale <= restingScale() + 0.05f
        }
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    /** Width that fills the view: the page is read at this scale in landscape. */
    private fun fitWidthScale(): Float =
        if (imageView.sWidth > 0) imageView.width.toFloat() / imageView.sWidth else 0f

    /**
     * The scale a page rests at: the whole page in portrait, the full width in landscape.
     * At this scale (or smaller) a swipe turns the page; zoomed in further, it pans.
     */
    private fun restingScale(): Float =
        if (isLandscape()) maxOf(imageView.minScale, fitWidthScale()) else imageView.minScale

    fun setImage(path: String) {

        imageView.recycle()

        imageView.post {

            imageView.setImage(ImageSource.uri(path))

            imageView.setOnImageEventListener(object :
                SubsamplingScaleImageView.DefaultOnImageEventListener() {

                override fun onReady() {

                    // Landscape: the page fills the width and is read from the top down;
                    // pinching out still shows the whole page.
                    if (isLandscape()) {
                        imageView.setScaleAndCenter(
                            fitWidthScale(),
                            PointF(
                                imageView.sWidth / 2f,
                                0f // start from TOP
                            )
                        )
                    }
                }
            })
        }
    }

    /**
     * Apply a tint to the underlying SubsamplingScaleImageView, matching ImageView-style API.
     */
    fun setColorFilter(color: Int, mode: PorterDuff.Mode) {
        imageView.setColorFilter(PorterDuffColorFilter(color, mode))
    }

    /**
     * Clear any previously applied tint.
     */
    fun clearColorFilter() {
        imageView.setColorFilter(null)
    }

    fun setOnReaderTapListener(callback: () -> Unit) {
        imageView.setOnClickListener {
            callback()
        }
    }
}