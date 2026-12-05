package com.jaylizapp.demonidraw.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.view.View

class GridOverlayView(context: Context) : View(context) {
    private val paint = Paint().apply {
        color = Color.argb(50, 255, 255, 255)
        strokeWidth = 1.5f
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        
        // Cuadrícula más densa y pequeña ("rendijas" más finas)
        val cols = 6
        for (i in 1 until cols) {
            val x = w * i / cols
            canvas.drawLine(x, 0f, x, h, paint)
        }
        val rows = 6
        for (i in 1 until rows) {
            val y = h * i / rows
            canvas.drawLine(0f, y, w, y, paint)
        }
    }
}
