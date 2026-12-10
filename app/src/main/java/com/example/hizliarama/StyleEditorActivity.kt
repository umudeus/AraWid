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
    private var activeTab = 2
    private lateinit var prevName: TextView
    private lateinit var prevSub: TextView
    private lateinit var prevWm: TextView
    private lateinit var prevCall: ImageView
    private lateinit var prevWa: ImageView
    private lateinit var controlsBox: LinearLayout
    private val tabBtns = mutableListOf<TextView>()
    private val palette = listOf(0xFFFFFF, 0xE2E8F0, 0x94A3B8, 0x93C5FD, 0x38BDF8, 0x4ADE80, 0xFDE047, 0xFB923C, 0xF87171, 0x080D14)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun box(hex: String, r: Int, strokeHex: String? = null) = GradientDrawable().apply {
        setColor(Color.parseColor(hex)); cornerRadius = dp(r).toFloat()
        if (strokeHex != null) setStroke(dp(1), Color.parseColor(strokeHex))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0B1120")
        style = WidgetStyle.load(this)

        val root = LinearLayout(this).apply { orientation = 1; setBackgroundColor(Color.parseColor("#0B1120")); setPadding(dp(16), dp(36), dp(16), dp(16)) }

        // Ust Baslik Bar
        val topBar = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(14)) }
        topBar.addView(TextView(this).apply { text = "←"; setTextColor(Color.parseColor("#94A3B8")); setTextSize(2, 22f); setPadding(0, 0, dp(12), 0); setOnClickListener { finish() } })
        val titleCol = LinearLayout(this).apply { orientation = 1; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        titleCol.addView(TextView(this).apply { text = "Görünüm Editörü"; setTextColor(Color.WHITE); setTextSize(2, 19f); setTypeface(null, Typeface.BOLD) })
        titleCol.addView(TextView(this).apply { text = "Değişiklikleri canlı önizle"; setTextColor(Color.parseColor("#64748B")); setTextSize(2, 12f) })
        topBar.addView(titleCol)
        topBar.addView(TextView(this).apply { text = "Sıfırla"; setTextColor(Color.parseColor("#94A3B8")); setTextSize(2, 12f); background = box("#1E293B", 8); setPadding(dp(10), dp(6), dp(10), dp(6)); setOnClickListener { style = WidgetStyle(); rebuildControls(); applyPreview() } })
        root.addView(topBar)

        // Onizleme Sahnesi
        val stage = LinearLayout(this).apply { orientation = 1; background = box("#111827", 18, "#1E293B"); setPadding(dp(14), dp(14), dp(14), dp(14)) }
        val prevRow = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL }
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
        prevRow.addView(prevWa); stage.addView(prevRow); root.addView(stage)

        // Sekme Cubugu
        val tabs = LinearLayout(this).apply { orientation = 0; background = box("#111827", 12, "#1E293B"); setPadding(dp(4), dp(4), dp(4), dp(4)); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14); bottomMargin = dp(12) } }
        listOf("İsim", "No", "Filigran", "Ahize", "WP").forEachIndexed { i, t ->
            val b = TextView(this).apply { text = t; gravity = Gravity.CENTER; setTextSize(2, 12f); setTypeface(null, Typeface.BOLD); layoutParams = LinearLayout.LayoutParams(0, dp(34), 1f); setOnClickListener { activeTab = i; updateTabs(); rebuildControls() } }
            tabBtns.add(b); tabs.addView(b)
        }
        root.addView(tabs)

        controlsBox = LinearLayout(this).apply { orientation = 1; setPadding(0, 0, 0, dp(12)) }
        root.addView(ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f); isVerticalScrollBarEnabled = false; addView(controlsBox) })

        val saveBtn = TextView(this).apply {
            text = "Kaydet ve Widget'a Uygula"; gravity = Gravity.CENTER; setTextColor(Color.WHITE); setTextSize(2, 14f); setTypeface(null, Typeface.BOLD)
            background = box("#2563EB", 14); layoutParams = LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) }
            setOnClickListener { style.save(this@StyleEditorActivity); HizliAramaWidget.refreshAllWidgets(this@StyleEditorActivity); Toast.makeText(this@StyleEditorActivity, "Görünüm uygulandı", 0).show(); finish() }
        }
        root.addView(saveBtn); setContentView(root); updateTabs(); rebuildControls(); applyPreview()
    }
    private fun updateTabs() = tabBtns.forEachIndexed { i, b ->
        b.background = if (i == activeTab) box("#2563EB", 9) else null
        b.setTextColor(if (i == activeTab) Color.WHITE else Color.parseColor("#94A3B8"))
    }

    private fun cardWrap(v: View) = LinearLayout(this).apply {
        orientation = 1; background = box("#111827", 14, "#1E293B"); setPadding(dp(14), dp(10), dp(14), dp(10))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }; addView(v)
    }

    private fun addSwitch(lbl: String, cur: Boolean, fn: (Boolean) -> Unit) {
        val sw = Switch(this).apply { text = lbl; isChecked = cur; setTextColor(Color.WHITE); setTextSize(2, 14f); setOnCheckedChangeListener { _, c -> fn(c); applyPreview() } }
        controlsBox.addView(cardWrap(sw))
    }

    private fun addSlider(lbl: String, min: Int, max: Int, cur: Int, u: String, fn: (Int) -> Unit) {
        val boxIn = LinearLayout(this).apply { orientation = 1 }
        val hdr = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(4)) }
        hdr.addView(TextView(this).apply { text = lbl; setTextColor(Color.parseColor("#E2E8F0")); setTextSize(2, 13f); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        val valBadge = TextView(this).apply { text = "$cur $u"; setTextColor(Color.parseColor("#60A5FA")); setTextSize(2, 12f); setTypeface(null, Typeface.BOLD); background = box("#1E293B", 6); setPadding(dp(8), dp(2), dp(8), dp(2)) }
        hdr.addView(valBadge); boxIn.addView(hdr)
        val sb = SeekBar(this).apply {
            this.max = max - min; progress = (cur - min).coerceIn(0, max - min)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) { val v = p + min; valBadge.text = "$v $u"; fn(v); applyPreview() }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        boxIn.addView(sb); controlsBox.addView(cardWrap(boxIn))
    }

    private fun addColors(sel: Int, fn: (Int) -> Unit) {
        val boxIn = LinearLayout(this).apply { orientation = 1 }
        boxIn.addView(TextView(this).apply { text = "Renk Paleti"; setTextColor(Color.parseColor("#E2E8F0")); setTextSize(2, 13f); setPadding(0, 0, 0, dp(8)) })
        val scrollH = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply { orientation = 0 }
        palette.forEach { rgb ->
            row.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply { marginEnd = dp(8) }
                background = GradientDrawable().apply { shape = 1; setColor(Color.rgb((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)); setStroke(dp(if (rgb == sel) 3 else 1), if (rgb == sel) Color.parseColor("#38BDF8") else Color.parseColor("#334155")) }
                setOnClickListener { fn(rgb); rebuildControls(); applyPreview() }
            })
        }
        scrollH.addView(row); boxIn.addView(scrollH); controlsBox.addView(cardWrap(boxIn))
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
        val wp = dp(((58 - style.waSize) / 2).coerceAtLeast(4)); prevWa.setPadding(wp, wp, wp, wp)
    }
}
