package com.corteguideai

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

class GuideOverlay(context: Context) : View(context) {
    enum class Mode { MOHAWK, FADE }
    var mode: Mode = Mode.MOHAWK
        set(value) { field = value; invalidate() }

    private val green = Paint(3).apply { color = 0x5538D982; style = Paint.Style.FILL }
    private val red = Paint(3).apply { color = 0x55FF5252; style = Paint.Style.FILL }
    private val line = Paint(3).apply { color = 0xFFFFD166.toInt(); strokeWidth = 4f; style = Paint.Style.STROKE }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        val center = w * 0.5f
        val top = h * 0.12f
        val bottom = h * 0.82f

        val keep = Path().apply {
            moveTo(center - w * 0.13f, top + h * 0.12f)
            quadTo(center, top - h * 0.08f, center + w * 0.13f, top + h * 0.12f)
            lineTo(center + w * 0.11f, bottom)
            lineTo(center - w * 0.11f, bottom)
            close()
        }
        canvas.drawPath(keep, green)

        if (mode == Mode.MOHAWK) {
            val left = Path().apply { moveTo(center - w*.15f, top); lineTo(w*.12f, top+h*.25f); lineTo(w*.18f, bottom); lineTo(center-w*.13f, bottom); close() }
            val right = Path().apply { moveTo(center + w*.15f, top); lineTo(w*.88f, top+h*.25f); lineTo(w*.82f, bottom); lineTo(center+w*.13f, bottom); close() }
            canvas.drawPath(left, red); canvas.drawPath(right, red)
        } else {
            canvas.drawLine(w*.18f, h*.58f, w*.82f, h*.58f, line)
            canvas.drawLine(w*.22f, h*.70f, w*.78f, h*.70f, line)
        }
        canvas.drawLine(center, top, center, bottom, line)
    }
}
