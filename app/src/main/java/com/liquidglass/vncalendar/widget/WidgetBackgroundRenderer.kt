package com.liquidglass.vncalendar.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.liquidglass.vncalendar.data.WidgetBgPreset
import com.liquidglass.vncalendar.data.WidgetStyleConfig
import com.liquidglass.vncalendar.data.WidgetTextMode

data class WidgetTextPalette(
    val primaryColor: Int,
    val secondaryColor: Int,
    val lunarAccentColor: Int,
    val badgeAccentColor: Int
)

object WidgetBackgroundRenderer {

    fun textPaletteFor(context: Context, config: WidgetStyleConfig): WidgetTextPalette {
        val useDarkText = when (config.textMode) {
            WidgetTextMode.DARK_TEXT -> true
            WidgetTextMode.LIGHT_TEXT -> false
            WidgetTextMode.AUTO -> config.preset == WidgetBgPreset.FROSTED_LIGHT
        }
        return if (useDarkText) {
            WidgetTextPalette(
                primaryColor = 0xFF0F172A.toInt(),
                secondaryColor = 0xFF334155.toInt(),
                lunarAccentColor = 0xFFB45309.toInt(),
                badgeAccentColor = 0xFF0369A1.toInt()
            )
        } else {
            val dynamicBadge = if (config.preset == WidgetBgPreset.DYNAMIC_WALLPAPER) {
                runCatching { context.getColor(android.R.color.system_accent1_200) }.getOrDefault(0xFF7DD3FC.toInt())
            } else {
                0xFF7DD3FC.toInt()
            }
            WidgetTextPalette(
                primaryColor = 0xFFF8FAFC.toInt(),
                secondaryColor = 0xFFE2E8F0.toInt(),
                lunarAccentColor = 0xFFFDE68A.toInt(),
                badgeAccentColor = dynamicBadge
            )
        }
    }

    fun renderBackgroundBitmap(
        context: Context,
        config: WidgetStyleConfig,
        widthPx: Int = 640,
        heightPx: Int = 280,
        cornerRadiusPx: Float = 56f
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(2f, 2f, widthPx - 2f, heightPx - 2f)

        val alpha = ((config.opacityPercent.coerceIn(0, 90) / 100f) * 255f).toInt()
        val dynamicBase = runCatching { context.getColor(android.R.color.system_accent1_800) }.getOrDefault(0xFF1E3A8A.toInt())
        val dynamicTint = runCatching { context.getColor(android.R.color.system_accent2_700) }.getOrDefault(0xFF0F172A.toInt())
        val dynamicHalo = runCatching { context.getColor(android.R.color.system_accent1_300) }.getOrDefault(0xFF7DD3FC.toInt())

        val (topColor, midColor, botColor) = when (config.preset) {
            WidgetBgPreset.DYNAMIC_WALLPAPER -> Triple(
                withAlpha(dynamicBase, (alpha * 0.96f).toInt()),
                withAlpha(dynamicTint, alpha),
                withAlpha(0xFF090D18.toInt(), (alpha * 1.05f).toInt())
            )
            WidgetBgPreset.DARK_LUMINOUS -> Triple(
                Color.argb((alpha * 0.92f).toInt().coerceIn(0, 255), 18, 22, 34),
                Color.argb(alpha, 10, 12, 20),
                Color.argb((alpha * 1.08f).toInt().coerceIn(0, 255), 4, 6, 12)
            )
            WidgetBgPreset.FROSTED_LIGHT -> Triple(
                Color.argb((alpha * 1.12f).toInt().coerceIn(0, 255), 255, 255, 255),
                Color.argb(alpha, 241, 245, 249),
                Color.argb((alpha * 0.95f).toInt().coerceIn(0, 255), 226, 232, 240)
            )
            WidgetBgPreset.SMOKED_MIST -> Triple(
                Color.argb((alpha * 0.90f).toInt().coerceIn(0, 255), 71, 85, 105),
                Color.argb(alpha, 51, 65, 85),
                Color.argb((alpha * 0.95f).toInt().coerceIn(0, 255), 30, 41, 59)
            )
            WidgetBgPreset.CLEAR_GLASS -> {
                val subtle = (alpha * 0.30f).toInt().coerceIn(0, 100)
                Triple(
                    Color.argb(subtle, 255, 255, 255),
                    Color.argb((subtle * 0.55f).toInt(), 15, 23, 42),
                    Color.argb(subtle, 15, 23, 42)
                )
            }
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                intArrayOf(topColor, midColor, botColor),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, fillPaint)

        if (config.luminousEdge && config.opacityPercent > 0) {
            val haloColor = if (config.preset == WidgetBgPreset.DYNAMIC_WALLPAPER) dynamicHalo else Color.WHITE
            val haloAlpha = if (config.preset == WidgetBgPreset.FROSTED_LIGHT) 90 else 44
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    widthPx * 0.14f,
                    heightPx * 0.12f,
                    widthPx * 0.65f,
                    withAlpha(haloColor, haloAlpha),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, haloPaint)

            val rimStart = if (config.preset == WidgetBgPreset.FROSTED_LIGHT) {
                Color.argb(235, 255, 255, 255)
            } else {
                Color.argb(165, 255, 255, 255)
            }
            val rimEnd = if (config.preset == WidgetBgPreset.FROSTED_LIGHT) {
                Color.argb(95, 148, 163, 184)
            } else {
                Color.argb(45, 255, 255, 255)
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.6f
                shader = LinearGradient(
                    0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                    rimStart, rimEnd, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, strokePaint)
        }

        return bmp
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
