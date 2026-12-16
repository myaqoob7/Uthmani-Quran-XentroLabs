package com.uthmani.quran.holyquran.utils.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.uthmani.quran.holyquran.R

/**
 * Faint tiled 8-point star (Rub el Hizb) outline pattern for the home header.
 */
class IslamicPatternView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density = resources.displayMetrics.density
    private val cell = 52f * density
    private val radius = cell * 0.36f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = ContextCompat.getColor(context, R.color.heroPattern)
    }

    private val star = Path()

    /**
     * Pure background: never asks for space of its own, so the header wraps its content
     * and the pattern is then stretched to that exact size by the parent.
     */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            exactOrZero(widthMeasureSpec),
            exactOrZero(heightMeasureSpec)
        )
    }

    private fun exactOrZero(spec: Int): Int =
        if (MeasureSpec.getMode(spec) == MeasureSpec.EXACTLY) MeasureSpec.getSize(spec) else 0

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildStar()
    }

    /** Two overlapping squares, one rotated by 45 degrees, centered at 0,0. */
    private fun buildStar() {
        star.reset()
        star.addRect(-radius, -radius, radius, radius, Path.Direction.CW)
        val d = radius * 1.4142f
        star.moveTo(0f, -d)
        star.lineTo(d, 0f)
        star.lineTo(0f, d)
        star.lineTo(-d, 0f)
        star.close()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        var row = 0
        var y = cell / 2f
        while (y - cell < height) {
            // Every other row is shifted by half a cell
            var x = if (row % 2 == 0) cell / 2f else 0f
            while (x - cell < width) {
                canvas.save()
                canvas.translate(x, y)
                canvas.drawPath(star, paint)
                canvas.restore()
                x += cell
            }
            y += cell
            row++
        }
    }
}
