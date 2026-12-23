package com.sevenfour.crosshair

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.min

class CrosshairView(context: Context, var config: CrosshairConfig) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    fun update(next: CrosshairConfig) { config = next; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val c = config
        val cx = width / 2f
        val cy = height / 2f
        val s = min(c.size, min(width, height) * 0.42f)
        paint.color = c.color
        paint.alpha = (255 * c.opacity.coerceIn(0f, 1f)).toInt()
        paint.strokeWidth = c.thickness.coerceAtLeast(1f)
        paint.style = Paint.Style.STROKE
        val g = c.gap.coerceAtLeast(0f)
        when (c.shape) {
            0 -> { // Dot
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, (c.thickness * 1.15f).coerceAtLeast(2f), paint)
            }
            1 -> { // Plus
                canvas.drawLine(cx - s, cy, cx + s, cy, paint)
                canvas.drawLine(cx, cy - s, cx, cy + s, paint)
            }
            2 -> canvas.drawCircle(cx, cy, s, paint)
            3 -> { // Circle + center dot
                canvas.drawCircle(cx, cy, s, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, (c.thickness * 1.1f).coerceAtLeast(2f), paint)
            }
            else -> { // Custom four-arm crosshair
                canvas.drawLine(cx - s, cy, cx - g, cy, paint)
                canvas.drawLine(cx + g, cy, cx + s, cy, paint)
                canvas.drawLine(cx, cy - s, cx, cy - g, paint)
                canvas.drawLine(cx, cy + g, cx, cy + s, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, (c.thickness * 0.8f).coerceAtLeast(1.5f), paint)
            }
        }
    }
}
