package com.syncwave.app.ui.common

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.syncwave.app.R
import kotlin.math.max
import kotlin.random.Random

class WaveformView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val barCount = 24
    private val levels = FloatArray(barCount) { 0.2f }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.teal_600)
        style = Paint.Style.FILL
    }

    private var active = false

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 220L
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener {
            if (!active) return@addUpdateListener
            for (i in levels.indices) {
                levels[i] = 0.18f + Random.nextFloat() * 0.82f
            }
            invalidate()
        }
    }

    fun setActive(isActive: Boolean) {
        active = isActive
        if (isActive) {
            if (!animator.isRunning) animator.start()
        } else {
            animator.cancel()
            for (i in levels.indices) {
                levels[i] = 0.18f
            }
            invalidate()
        }
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val gap = w * 0.012f
        val barWidth = (w - gap * (barCount - 1)) / barCount
        val radius = barWidth / 2f

        var x = 0f
        for (i in 0 until barCount) {
            val level = max(0.12f, levels[i])
            val barHeight = h * level
            val top = (h - barHeight) / 2f
            val bottom = top + barHeight
            canvas.drawRoundRect(x, top, x + barWidth, bottom, radius, radius, paint)
            x += barWidth + gap
        }
    }
}