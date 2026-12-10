package com.example.hizliarama

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class StyleEditorActivity : AppCompatActivity() {
    private lateinit var style: WidgetStyle
    private var activeTab = 3
    private lateinit var prevName: TextView
    private lateinit var prevSub: TextView
    private lateinit var prevWm: TextView
    private lateinit var prevCall: ImageView
    private lateinit var prevWa: ImageView
    private lateinit var controlsBox: LinearLayout
    private val tabBtns = mutableListOf<Button>()
    private val palette = listOf(0xFFFFFF, 0xE2E8F0, 0x93C5FD, 0x080D14, 0xFDE047, 0x4ADE80, 0xF87171, 0xFB923C)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun pill(hex: String) = GradientDrawable().apply { setColor(Color.parseColor(hex)); cornerRadius = dp(10).toFloat() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        style = WidgetStyle.load(this)
        val root = LinearLayout(this).apply { orientation = 1; setBackgroundColor(Color.parseColor("#0F172A")); setPadding(dp(14), dp(36), dp(14), dp(14)) }
        root.addView(TextView(this).apply { text = "Widget Görünüm Editörü"; setTextColor(Color.WHITE); setTextSize(2, 20f); setTypeface(null, Typeface.BOLD); setPadding(0,0,0,dp(12)) })

        val prevRow = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, dp(16)) }
        val card = FrameLayout(this).apply { layoutParams = LinearLayout.LayoutParams(0, dp(58), 1f); setBackgroundResource(R.drawable.widget_row_bg); clipToOutline = true }
        prevWm = TextView(this).apply { text = "1903"; maxLines = 1; includeFontPadding = false; setTypeface(null, Typeface.BOLD); gravity = Gravity.END or Gravity.BOTTOM; layoutParams = FrameLayout.LayoutParams(-1, -1) }
        card.addView(prevWm)

        val fg = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(14),0,dp(14),0); layoutParams = FrameLayout.LayoutParams(-1,-1) }
        val col = LinearLayout(this).apply { orientation = 1; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        prevName = TextView(this).apply { text = "Ömer / Satınalma"; maxLines = 1; setTypeface(null, Typeface.BOLD) }
        prevSub = TextView(this).apply { text = "05309694537"; maxLines = 1 }
        col.addView(prevName); col.addView(prevSub); fg.addView(col)
        prevCall = ImageView(this).apply { layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginStart = dp(8) }; setImageResource(R.drawable.ic_call_glass) }
        fg.addView(prevCall); card.addView(fg); prevRow.addView(card)
        prevWa = ImageView(this).apply { layoutParams = LinearLayout.LayoutParams(dp(58), dp(58)).apply { marginStart = dp(8) }; setBackgroundResource(R.drawable.widget_wa_bg); scaleType = ImageView.ScaleType.FIT_CENTER; setImageResource(R.drawable.ic_whatsapp_glass) }
        prevRow.addView(prevWa); root.addView(prevRow)

        val tabs = LinearLayout(this).apply { orientation = 0; setPadding(0,0,0,dp(12)) }
        listOf("İsim", "No", "Filigran", "Ahize", "WP").forEachIndexed { i, t ->
            val b = Button(this).apply { text = t; isAllCaps = false; setTextSize(2, 12f); setPadding(0,0,0,0); layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f).apply { if (i>0) marginStart = dp(4) }; setOnClickListener { activeTab = i; updateTabs(); rebuildControls() } }
            tabBtns.add(b); tabs.addView(b)
        }
        root.addView(tabs)

        controlsBox = LinearLayout(this).apply { orientation = 1 }
        root.addView(ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f); addView(controlsBox) })

        val bot = LinearLayout(this).apply { orientation = 0; setPadding(0, dp(12), 0, 0) }
        bot.addView(Button(this).apply { text = "Sıfırla"; isAllCaps = false; setTextColor(Color.WHITE); background = pill("#334155"); layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f); setOnClickListener { style = WidgetStyle(); rebuildControls(); applyPreview() } })
        bot.addView(Button(this).apply { text = "Kaydet & Uygula"; isAllCaps = false; setTextColor(Color.WHITE); background = pill("#2563EB"); layoutParams = LinearLayout.LayoutParams(0, dp(46), 1.5f).apply { marginStart = dp(8) }; setOnClickListener { style.save(this@StyleEditorActivity); HizliAramaWidget.refreshAllWidgets(this@StyleEditorActivity); Toast.makeText(this@StyleEditorActivity, "Kaydedildi", 0).show(); finish() } })
        root.addView(bot); setContentView(root); updateTabs(); rebuildControls(); applyPreview()
    }
    private fun updateTabs() = tabBtns.forEachIndexed { i, b -> b.background = pill(if (i == activeTab) "#2563EB" else "#1E293B"); b.setTextColor(Color.WHITE) }

    private fun addSwitch(lbl: String, cur: Boolean, fn: (Boolean) -> Unit) {
        val sw = Switch(this).apply {
            text = lbl; isChecked = cur; setTextColor(Color.WHITE); setTextSize(2, 14f); setPadding(0, dp(8), 0, dp(8))
            setOnCheckedChangeListener { _, checked -> fn(checked); applyPreview() }
        }
        controlsBox.addView(sw)
    }

    private fun addSlider(lbl: String, min: Int, max: Int, cur: Int, u: String, fn: (Int) -> Unit) {
        val tv = TextView(this).apply { text = "$lbl: $cur $u"; setTextColor(Color.parseColor("#CBD5E1")); setTextSize(2, 13f); setPadding(0, dp(8), 0, dp(2)) }
        val sb = SeekBar(this).apply {
            this.max = max - min; progress = (cur - min).coerceIn(0, max - min)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) { val v = p + min; tv.text = "$lbl: $v $u"; fn(v); applyPreview() }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        controlsBox.addView(tv); controlsBox.addView(sb)
    }

    private fun addColors(sel: Int, fn: (Int) -> Unit) {
        controlsBox.addView(TextView(this).apply { text = "Renk"; setTextColor(Color.parseColor("#CBD5E1")); setTextSize(2, 13f); setPadding(0, dp(10), 0, dp(6)) })
        val row = LinearLayout(this).apply { orientation = 0 }
        palette.forEach { rgb ->
            row.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(34), dp(34)).apply { marginEnd = dp(8) }
                background = GradientDrawable().apply { shape = 1; setColor(Color.rgb((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)); setStroke(dp(if (rgb == sel) 3 else 1), if (rgb == sel) Color.CYAN else Color.GRAY) }
                setOnClickListener { fn(rgb); rebuildControls(); applyPreview() }
            })
        }
        controlsBox.addView(row)
    }

    private fun rebuildControls() {
        controlsBox.removeAllViews()
        when (activeTab) {
            0 -> {
                addSlider("İsim Boyutu", 10, 28, style.nameSize.toInt(), "sp") { style.nameSize = it.toFloat() }
                addSlider("Opaklık", 10, 100, style.nameAlpha * 100 / 255, "%") { style.nameAlpha = it * 255 / 100 }
                addSlider("Soldan Konum", 0, 40, style.namePadStart, "dp") { style.namePadStart = it }
                addSlider("Üstten Konum", 0, 20, style.namePadTop, "dp") { style.namePadTop = it }
                addColors(style.nameColor) { style.nameColor = it }
            }
            1 -> {
                addSlider("Numara Boyutu", 8, 22, style.subSize.toInt(), "sp") { style.subSize = it.toFloat() }
                addSlider("Opaklık", 10, 100, style.subAlpha * 100 / 255, "%") { style.subAlpha = it * 255 / 100 }
                addSlider("Soldan Konum", 0, 40, style.subPadStart, "dp") { style.subPadStart = it }
                addSlider("Üstten Konum", 0, 20, style.subPadTop, "dp") { style.subPadTop = it }
                addColors(style.subColor) { style.subColor = it }
            }
            2 -> {
                addSlider("Filigran Boyutu", 24, 110, style.wmSize.toInt(), "sp") { style.wmSize = it.toFloat() }
                addSlider("Opaklık", 5, 100, style.wmAlpha * 100 / 255, "%") { style.wmAlpha = it * 255 / 100 }
                addSlider("Sağdan Konum", 0, 120, style.wmPadEnd, "dp") { style.wmPadEnd = it }
                addSlider("Dikey Konum", -45, 25, style.wmMarginBottom, "dp") { style.wmMarginBottom = it }
                addColors(style.wmColor) { style.wmColor = it }
            }
            3 -> {
                addSwitch("Ahize Simgesini Göster", style.callShow) { style.callShow = it }
                addSlider("Ahize Boyutu", 12, 36, style.callSize, "dp") { style.callSize = it }
                addSlider("Opaklık", 10, 100, style.callAlpha * 100 / 255, "%") { style.callAlpha = it * 255 / 100 }
                addColors(style.callColor) { style.callColor = it }
            }
            4 -> {
                addSwitch("WhatsApp Butonunu Göster", style.waShow) { style.waShow = it }
                addSlider("İkon Boyutu", 16, 44, style.waSize, "dp") { style.waSize = it }
                addSlider("Opaklık", 10, 100, style.waAlpha * 100 / 255, "%") { style.waAlpha = it * 255 / 100 }
                addColors(style.waColor) { style.waColor = it }
            }
        }
    }

    private fun applyPreview() {
        prevName.setTextSize(2, style.nameSize); prevName.setTextColor(style.argb(style.nameColor, style.nameAlpha)); prevName.setPadding(dp(style.namePadStart), dp(style.namePadTop), 0, 0)
        prevSub.setTextSize(2, style.subSize); prevSub.setTextColor(style.argb(style.subColor, style.subAlpha)); prevSub.setPadding(dp(style.subPadStart), dp(style.subPadTop), 0, 0)
        prevWm.setTextSize(2, style.wmSize); prevWm.setTextColor(style.argb(style.wmColor, style.wmAlpha)); prevWm.setPadding(0, 0, dp(style.wmPadEnd), 0)
        val lp = prevWm.layoutParams as FrameLayout.LayoutParams; lp.bottomMargin = dp(style.wmMarginBottom); prevWm.layoutParams = lp

        prevCall.visibility = if (style.callShow) View.VISIBLE else View.GONE
        prevCall.setColorFilter(style.argb(style.callColor, style.callAlpha))
        prevCall.layoutParams = (prevCall.layoutParams as LinearLayout.LayoutParams).apply { width = dp(style.callSize); height = dp(style.callSize) }

        prevWa.visibility = if (style.waShow) View.VISIBLE else View.GONE
        prevWa.setColorFilter(style.argb(style.waColor, style.waAlpha))
        val wp = dp(((58 - style.waSize) / 2).coerceAtLeast(4))
        prevWa.setPadding(wp, wp, wp, wp)
    }
}
