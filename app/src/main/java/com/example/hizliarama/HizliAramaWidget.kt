package com.example.hizliarama

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.FileProvider
import java.io.File

class HizliAramaWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            for (id in mgr.getAppWidgetIds(ComponentName(context, HizliAramaWidget::class.java))) {
                updateSingleWidget(context, mgr, id)
            }
        }

        private fun buildPhotoIntent(context: Context, photoFile: File): Intent {
            return if (photoFile.exists() && photoFile.length() > 0L) {
                val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "image/*")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else Intent(context, MainActivity::class.java)
        }

        fun updateSingleWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            val settingsIntent = Intent(context, MainActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            views.setOnClickPendingIntent(R.id.btnSettings, PendingIntent.getActivity(context, appWidgetId * 10000 + 9000, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            views.setOnClickPendingIntent(R.id.btnDahiliPhoto, PendingIntent.getActivity(context, appWidgetId * 10000 + 9001, buildPhotoIntent(context, ContactStore.getDahiliPhotoFile(context)), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            views.setOnClickPendingIntent(R.id.btnSirketPhoto, PendingIntent.getActivity(context, appWidgetId * 10000 + 9002, buildPhotoIntent(context, ContactStore.getSirketPhotoFile(context)), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            views.removeAllViews(R.id.contactsContainer)

            ContactStore.getContacts(context).forEachIndexed { index, contact ->
                val row = RemoteViews(context.packageName, R.layout.widget_row)
                val st = WidgetStyle.load(context); val d = context.resources.displayMetrics.density
                row.setTextViewText(R.id.tvName, contact.name)
                row.setTextViewTextSize(R.id.tvName, 2, st.nameSize); row.setTextColor(R.id.tvName, st.argb(st.nameColor, st.nameAlpha))
                row.setViewPadding(R.id.tvName, (st.namePadStart*d).toInt(), (st.namePadTop*d).toInt(), 0, 0)
                row.setTextViewTextSize(R.id.tvTargetInfo, 2, st.subSize); row.setTextColor(R.id.tvTargetInfo, st.argb(st.subColor, st.subAlpha))
                row.setViewPadding(R.id.tvTargetInfo, (st.subPadStart*d).toInt(), (st.subPadTop*d).toInt(), 0, 0)
                row.setTextViewTextSize(R.id.tvExtWatermark, 2, st.wmSize); row.setTextColor(R.id.tvExtWatermark, st.argb(st.wmColor, st.wmAlpha))
                row.setViewPadding(R.id.tvExtWatermark, 0, 0, (st.wmPadEnd*d).toInt(), 0)
                if (android.os.Build.VERSION.SDK_INT >= 31) row.setViewLayoutMargin(R.id.tvExtWatermark, RemoteViews.MARGIN_BOTTOM, st.wmMarginBottom.toFloat(), 1)
                row.setViewVisibility(R.id.ivCallIcon, if (st.callShow) View.VISIBLE else View.GONE)
                row.setInt(R.id.ivCallIcon, "setColorFilter", st.argb(st.callColor, st.callAlpha))
                if (android.os.Build.VERSION.SDK_INT >= 31) {
                    row.setViewLayoutWidth(R.id.ivCallIcon, st.callSize.toFloat(), 1)
                    row.setViewLayoutHeight(R.id.ivCallIcon, st.callSize.toFloat(), 1)
                }
                row.setViewVisibility(R.id.btnWhatsappAction, if (st.waShow) View.VISIBLE else View.GONE)
                row.setInt(R.id.btnWhatsappAction, "setColorFilter", st.argb(st.waColor, st.waAlpha))
                val wp = (((58 - st.waSize) / 2).coerceAtLeast(4) * d).toInt()
                row.setViewPadding(R.id.btnWhatsappAction, wp, wp, wp, wp)
                val extCode = contact.extCode.trim()
                if (extCode.isNotEmpty()) {
                    row.setViewVisibility(R.id.tvExtWatermark, View.VISIBLE)
                    row.setTextViewText(R.id.tvExtWatermark, extCode)
                } else {
                    row.setViewVisibility(R.id.tvExtWatermark, View.GONE)
                }
                val subtitle = contact.widgetSubtitle()
                if (subtitle.isNotBlank()) {
                    row.setViewVisibility(R.id.tvTargetInfo, View.VISIBLE)
                    row.setTextViewText(R.id.tvTargetInfo, subtitle)
                } else row.setViewVisibility(R.id.tvTargetInfo, View.GONE)

                val bmp = contact.photoPath?.takeIf { it.isNotBlank() }?.let { BitmapFactory.decodeFile(it) }
                if (bmp != null) {
                    row.setViewVisibility(R.id.ivAvatar, View.VISIBLE)
                    row.setImageViewBitmap(R.id.ivAvatar, bmp)
                } else row.setViewVisibility(R.id.ivAvatar, View.GONE)

                val targetNumber = contact.dialNumber()
                val hasCallPerm = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CALL_PHONE) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val callAction = if (hasCallPerm) Intent.ACTION_CALL else Intent.ACTION_DIAL
                val callIntent = if (targetNumber.isNotEmpty()) Intent(callAction, Uri.parse("tel:${Uri.encode(targetNumber)}")) else Intent(context, MainActivity::class.java)
                row.setOnClickPendingIntent(R.id.callCard, PendingIntent.getActivity(context, appWidgetId * 10000 + index * 10 + 1, callIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))

                val waPromptIntent = Intent(context, WhatsappSimPromptActivity::class.java).apply {
                    putExtra(WhatsappSimPromptActivity.EXTRA_CONTACT_NAME, contact.name)
                    putExtra(WhatsappSimPromptActivity.EXTRA_WHATSAPP_PHONE, contact.whatsappPhoneDigits())
                    putExtra(WhatsappSimPromptActivity.EXTRA_PREFERRED_SIM, contact.whatsappSimSlot)
                    data = Uri.parse("hizliarama://wa/${contact.id}/${contact.whatsappSimSlot}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                }
                row.setOnClickPendingIntent(R.id.btnWhatsappAction, PendingIntent.getActivity(context, appWidgetId * 10000 + index * 10 + contact.whatsappSimSlot + 2, waPromptIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                views.addView(R.id.contactsContainer, row)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
