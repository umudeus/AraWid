package com.example.hizliarama

import android.Manifest
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

class HizliAramaWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateSingleWidget(context, appWidgetManager, it) }
        appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetIds, R.id.lvContacts)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ROW_CLICK) {
            val type = intent.getStringExtra("row_action") ?: return
            val value = intent.getStringExtra("row_value")?.trim().orEmpty()
            if (value.isEmpty()) return
            if (type == "CALL") {
                val hasCall = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
                val callIntent = Intent(if (hasCall) Intent.ACTION_CALL else Intent.ACTION_DIAL, Uri.parse("tel:$value")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(callIntent)
            } else if (type == "WA") {
                val waIntent = Intent(context, WhatsappSimPromptActivity::class.java).apply {
                    putExtra("extra_whatsapp_phone", value)
                    putExtra("phone", value)
                    putExtra("contact_name", intent.getStringExtra("row_name") ?: "")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(waIntent)
            }
        }
    }

    companion object {
        const val ACTION_ROW_CLICK = "com.example.hizliarama.ACTION_ROW_CLICK"

        fun refreshAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, HizliAramaWidget::class.java))
            if (ids.isEmpty()) return
            ids.forEach { updateSingleWidget(context, mgr, it) }
            mgr.notifyAppWidgetViewDataChanged(ids, R.id.lvContacts)
        }

        private fun buildPhotoIntent(context: Context, photoFile: File): Intent {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            return Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "image/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        fun updateSingleWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

            val settingsPi = PendingIntent.getActivity(
                context, appWidgetId * 10000 + 1,
                Intent(context, MainActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }, flags
            )
            views.setOnClickPendingIntent(R.id.btnSettings, settingsPi)

            if (ContactStore.hasDahiliPhoto(context)) {
                views.setViewVisibility(R.id.btnDahiliPhoto, View.VISIBLE)
                val pi = PendingIntent.getActivity(context, appWidgetId * 10000 + 2, buildPhotoIntent(context, ContactStore.getDahiliPhotoFile(context)), flags)
                views.setOnClickPendingIntent(R.id.btnDahiliPhoto, pi)
            } else {
                views.setViewVisibility(R.id.btnDahiliPhoto, View.GONE)
            }

            if (ContactStore.hasSirketPhoto(context)) {
                views.setViewVisibility(R.id.btnSirketPhoto, View.VISIBLE)
                val pi = PendingIntent.getActivity(context, appWidgetId * 10000 + 3, buildPhotoIntent(context, ContactStore.getSirketPhotoFile(context)), flags)
                views.setOnClickPendingIntent(R.id.btnSirketPhoto, pi)
            } else {
                views.setViewVisibility(R.id.btnSirketPhoto, View.GONE)
            }

            val svcIntent = Intent(context, WidgetListService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            views.setRemoteAdapter(R.id.lvContacts, svcIntent)

            val tmplFlags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            val clickIntent = Intent(context, HizliAramaWidget::class.java).apply {
                action = ACTION_ROW_CLICK
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val clickPi = PendingIntent.getBroadcast(context, appWidgetId * 10000 + 99, clickIntent, tmplFlags)
            views.setPendingIntentTemplate(R.id.lvContacts, clickPi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
