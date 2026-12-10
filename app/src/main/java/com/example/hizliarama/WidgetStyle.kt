package com.example.hizliarama
import android.content.Context
import android.graphics.Color
data class WidgetStyle(
    var nameSize: Float = 18f, var nameColor: Int = 0xFFFFFF, var nameAlpha: Int = 255, var namePadStart: Int = 0, var namePadTop: Int = 0,
    var subSize: Float = 12f, var subColor: Int = 0xCBD5E1, var subAlpha: Int = 136, var subPadStart: Int = 0, var subPadTop: Int = 1,
    var wmSize: Float = 80f, var wmColor: Int = 0xE2E8F0, var wmAlpha: Int = 44, var wmPadEnd: Int = 34, var wmMarginBottom: Int = -22,
    var callShow: Boolean = true, var callSize: Int = 22, var callColor: Int = 0xFFFFFF, var callAlpha: Int = 255,
    var waShow: Boolean = true, var waSize: Int = 30, var waColor: Int = 0xFFFFFF, var waAlpha: Int = 255
) {
    fun argb(rgb: Int, a: Int) = Color.argb(a.coerceIn(0,255), (rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
    fun save(c: Context) = c.getSharedPreferences("widget_style_prefs", 0).edit()
        .putFloat("ns",nameSize).putInt("nc",nameColor).putInt("na",nameAlpha).putInt("nps",namePadStart).putInt("npt",namePadTop)
        .putFloat("ss",subSize).putInt("sc",subColor).putInt("sa",subAlpha).putInt("sps",subPadStart).putInt("spt",subPadTop)
        .putFloat("ws",wmSize).putInt("wc",wmColor).putInt("wa",wmAlpha).putInt("wpe",wmPadEnd).putInt("wmb",wmMarginBottom)
        .putBoolean("csh",callShow).putInt("csz",callSize).putInt("cc",callColor).putInt("ca",callAlpha)
        .putBoolean("wsh",waShow).putInt("wsz",waSize).putInt("wac",waColor).putInt("waa",waAlpha).apply()
    companion object {
        fun load(c: Context): WidgetStyle {
            val p = c.getSharedPreferences("widget_style_prefs", 0)
            return WidgetStyle(p.getFloat("ns",18f), p.getInt("nc",0xFFFFFF), p.getInt("na",255), p.getInt("nps",0), p.getInt("npt",0),
                p.getFloat("ss",12f), p.getInt("sc",0xCBD5E1), p.getInt("sa",136), p.getInt("sps",0), p.getInt("spt",1),
                p.getFloat("ws",80f), p.getInt("wc",0xE2E8F0), p.getInt("wa",44), p.getInt("wpe",34), p.getInt("wmb",-22),
                p.getBoolean("csh",true), p.getInt("csz",22), p.getInt("cc",0xFFFFFF), p.getInt("ca",255),
                p.getBoolean("wsh",true), p.getInt("wsz",30), p.getInt("wac",0xFFFFFF), p.getInt("waa",255))
        }
    }
}
