package com.sevenfour.crosshair

import android.content.Context

data class CrosshairConfig(
    val shape: Int = 4,
    val color: Int = 0xFFFF3B4F.toInt(),
    val size: Float = 34f,
    val thickness: Float = 3.5f,
    val gap: Float = 7f,
    val opacity: Float = 1f
) {
    fun save(context: Context) {
        context.getSharedPreferences("crosshair", Context.MODE_PRIVATE).edit()
            .putInt("shape", shape).putInt("color", color)
            .putFloat("size", size).putFloat("thickness", thickness)
            .putFloat("gap", gap).putFloat("opacity", opacity).apply()
    }

    companion object {
        fun load(context: Context): CrosshairConfig {
            val p = context.getSharedPreferences("crosshair", Context.MODE_PRIVATE)
            return CrosshairConfig(
                p.getInt("shape", 4), p.getInt("color", 0xFFFF3B4F.toInt()),
                p.getFloat("size", 34f), p.getFloat("thickness", 3.5f),
                p.getFloat("gap", 7f), p.getFloat("opacity", 1f)
            )
        }
    }
}
