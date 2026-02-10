package com.example.tasktunes.crud

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.example.tasktunes.R

class WaveformView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.coral)
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.black)
        alpha = 30
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    var progress: Float = 0f // 0.0 to 1.0
        set(value) {
            field = value
            invalidate()
        }

    private val barHeights = FloatArray(30) { (20..80).random().toFloat() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val spacing = w / (barHeights.size + 1)

        for (i in barHeights.indices) {
            val x = spacing * (i + 1)
            val barHeight = (barHeights[i] / 100f) * h
            val startY = (h - barHeight) / 2
            val stopY = startY + barHeight

            val isPassed = (i.toFloat() / barHeights.size) < progress
            val currentPaint = if (isPassed) paint else bgPaint

            canvas.drawLine(x, startY, x, stopY, currentPaint)
        }
    }
}