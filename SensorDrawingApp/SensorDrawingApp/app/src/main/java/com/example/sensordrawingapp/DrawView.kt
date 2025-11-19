package com.example.sensordrawingapp

import android.content.Context
import android.graphics.*
import android.view.View

class DrawView(context: Context) : View(context) {
    private val paint = Paint().apply {
        color = Color.BLACK
        strokeWidth = 8f
        style = Paint.Style.STROKE
        isAntiAlias = true
}

    private val dotPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
    }


    private val path = Path()
    private var currentX = 500f
    private var currentY = 500f

    init {
        path.moveTo(currentX, currentY)
    }

    fun updatePosition(dx: Float, dy: Float) {
        currentX += dx
        currentY += dy
        path.lineTo(currentX, currentY)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawPath(path, paint)
        canvas.drawCircle(currentX, currentY, 10f, dotPaint)
    }
}
