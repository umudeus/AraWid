package com.example.hizliarama

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import java.io.File

class WidgetListService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = RowFactory(applicationContext)

    private class RowFactory(private val context: Context) : RemoteViewsFactory {
        private var items: List<ContactItem> = emptyList()

        override fun onCreate() {}
        override fun onDestroy() { items = emptyList() }
        override fun onDataSetChanged() { items = ContactStore.getContacts(context) }
        override fun getCount(): Int = items.size
        override fun getLoadingView(): RemoteViews? = null
        override fun getViewTypeCount(): Int = 1
        override fun getItemId(position: Int): Long = position.toLong()
        override fun hasStableIds(): Boolean = true

        override fun getViewAt(position: Int): RemoteViews {
            val row = RemoteViews(context.packageName, R.layout.widget_row)
            if (position !in items.indices) return row
            val c = items[position]
            val st = WidgetStyle.load(context)
            val d = context.resources.displayMetrics.density

            row.setTextViewText(R.id.tvName, c.name)
            row.setTextViewTextSize(R.id.tvName, 2, st.nameSize)
            row.setTextColor(R.id.tvName, st.argb(st.nameColor, st.nameAlpha))
            row.setViewPadding(R.id.tvName, (st.namePadStart * d).toInt(), (st.namePadTop * d).toInt(), 0, 0)

            val sub = c.widgetSubtitle()
            row.setTextViewText(R.id.tvTargetInfo, sub)
            row.setViewVisibility(R.id.tvTargetInfo, if (sub.isNotEmpty()) View.VISIBLE else View.GONE)
            row.setTextViewTextSize(R.id.tvTargetInfo, 2, st.subSize)
            row.setTextColor(R.id.tvTargetInfo, st.argb(st.subColor, st.subAlpha))
            row.setViewPadding(R.id.tvTargetInfo, (st.subPadStart * d).toInt(), (st.subPadTop * d).toInt(), 0, 0)

            val ext = c.extCode.trim()
            if (ext.isNotEmpty()) {
                row.setViewVisibility(R.id.tvExtWatermark, View.VISIBLE)
                row.setTextViewText(R.id.tvExtWatermark, ext)
                row.setTextViewTextSize(R.id.tvExtWatermark, 2, st.wmSize)
                row.setTextColor(R.id.tvExtWatermark, st.argb(st.wmColor, st.wmAlpha))
                row.setViewPadding(R.id.tvExtWatermark, 0, 0, (st.wmPadEnd * d).toInt(), 0)
                if (Build.VERSION.SDK_INT >= 31) {
                    row.setViewLayoutMargin(R.id.tvExtWatermark, RemoteViews.MARGIN_BOTTOM, st.wmMarginBottom.toFloat(), 1)
                }
            } else {
                row.setViewVisibility(R.id.tvExtWatermark, View.GONE)
            }

            row.setViewVisibility(R.id.ivCallIcon, if (st.callShow) View.VISIBLE else View.GONE)
            row.setInt(R.id.ivCallIcon, "setColorFilter", st.argb(st.callColor, st.callAlpha))
            if (Build.VERSION.SDK_INT >= 31) {
                row.setViewLayoutWidth(R.id.ivCallIcon, st.callSize.toFloat(), 1)
                row.setViewLayoutHeight(R.id.ivCallIcon, st.callSize.toFloat(), 1)
            }

            val waDigits = c.whatsappPhoneDigits()
            val showWa = st.waShow && waDigits.isNotEmpty()
            row.setViewVisibility(R.id.btnWhatsappAction, if (showWa) View.VISIBLE else View.GONE)
            row.setInt(R.id.btnWhatsappAction, "setColorFilter", st.argb(st.waColor, st.waAlpha))
            val wp = (((58 - st.waSize) / 2).coerceAtLeast(4) * d).toInt()
            row.setViewPadding(R.id.btnWhatsappAction, wp, wp, wp, wp)

            val callFill = Intent().apply {
                putExtra("row_action", "CALL")
                putExtra("row_value", c.dialNumber())
            }
            row.setOnClickFillInIntent(R.id.callCard, callFill)

            val waFill = Intent().apply {
                putExtra("row_action", "WA")
                putExtra("row_value", waDigits)
                putExtra("row_name", c.name)
            }
            row.setOnClickFillInIntent(R.id.btnWhatsappAction, waFill)
            return row
        }
    }
}
