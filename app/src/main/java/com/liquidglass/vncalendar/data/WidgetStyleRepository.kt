package com.liquidglass.vncalendar.data

import android.content.Context

enum class WidgetBgPreset(val id: String, val labelVi: String) {
    DYNAMIC_WALLPAPER("dynamic_wallpaper", "Tự khớp nền"),
    DARK_LUMINOUS("dark_luminous", "Đen trong suốt"),
    FROSTED_LIGHT("frosted_light", "Kính mờ sáng"),
    SMOKED_MIST("smoked_mist", "Khói mờ dịu"),
    CLEAR_GLASS("clear_glass", "Siêu trong suốt");

    companion object {
        fun fromId(id: String?): WidgetBgPreset =
            entries.firstOrNull { it.id == id } ?: DYNAMIC_WALLPAPER
    }
}

enum class WidgetTextMode(val id: String, val labelVi: String) {
    AUTO("auto", "Tự động"),
    LIGHT_TEXT("light", "Chữ Trắng"),
    DARK_TEXT("dark", "Chữ Đen");

    companion object {
        fun fromId(id: String?): WidgetTextMode =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

data class WidgetStyleConfig(
    val preset: WidgetBgPreset = WidgetBgPreset.DYNAMIC_WALLPAPER,
    val opacityPercent: Int = 58,
    val luminousEdge: Boolean = true,
    val textMode: WidgetTextMode = WidgetTextMode.AUTO,
    val lockScreenCardEnabled: Boolean = false
)

class WidgetStyleRepository(context: Context) {

    private val prefs = context.getSharedPreferences("liquid_glass_coloros17_style", Context.MODE_PRIVATE)

    fun load(): WidgetStyleConfig {
        return WidgetStyleConfig(
            preset = WidgetBgPreset.fromId(prefs.getString("preset", WidgetBgPreset.DYNAMIC_WALLPAPER.id)),
            opacityPercent = prefs.getInt("opacityPercent", 58).coerceIn(0, 90),
            luminousEdge = prefs.getBoolean("luminousEdge", true),
            textMode = WidgetTextMode.fromId(prefs.getString("textMode", WidgetTextMode.AUTO.id)),
            lockScreenCardEnabled = prefs.getBoolean("lockScreenCardEnabled", false)
        )
    }

    fun save(config: WidgetStyleConfig) {
        prefs.edit()
            .putString("preset", config.preset.id)
            .putInt("opacityPercent", config.opacityPercent.coerceIn(0, 90))
            .putBoolean("luminousEdge", config.luminousEdge)
            .putString("textMode", config.textMode.id)
            .putBoolean("lockScreenCardEnabled", config.lockScreenCardEnabled)
            .apply()
    }
}
