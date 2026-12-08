package com.example.hizliarama
import android.app.PendingIntent, android.appwidget.AppWidgetManager, android.appwidget.AppWidgetProvider
import android.content.ComponentName, android.content.Context, android.content.Intent
import android.graphics.BitmapFactory, android.net.Uri, android.widget.RemoteViews
import androidx.core.content.FileProvider
class HizliAramaWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateSingleWidget(context, appWidgetManager, it) }
    }
    companion object {
        fun refreshAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            mgr.getAppWidgetIds(ComponentName(context, HizliAramaWidget::class.java))
                .forEach { updateSingleWidget(context, mgr, it) }
        }
        fun updateSingleWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            val photoFile = ContactStore.getDirectoryPhotoFile(context)
            val listIntent = if (photoFile.exists() && photoFile.length() > 0L) {
                val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri, "image/*"); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            } else Intent(context, MainActivity::class.java)
            views.setOnClickPendingIntent(
                R.id.btnOpenListPhoto,
                PendingIntent.getActivity(context, appWidgetId + 9000, listIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
            views.removeAllViews(R.id.contactsContainer)
            ContactStore.getContacts(context).forEachIndexed { index, contact ->
                val row = RemoteViews(context.packageName, R.layout.widget_row)
                row.setTextViewText(R.id.tvName, contact.name)
                row.setTextViewText(R.id.tvTargetInfo, contact.dialModeLabel())
                val bmp = contact.photoPath?.takeIf { it.isNotBlank() }?.let { BitmapFactory.decodeFile(it) }
                if (bmp != null) row.setImageViewBitmap(R.id.ivAvatar, bmp)
                else row.setImageViewResource(R.id.ivAvatar, R.drawable.ic_launcher_foreground)
                val callIntent = contact.dialNumber().takeIf { it.isNotEmpty() }
                    ?.let { Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(it)}")) }
                    ?: Intent(context, MainActivity::class.java)
                row.setOnClickPendingIntent(
                    R.id.btnCallAction,
                    PendingIntent.getActivity(context, appWidgetId * 1000 + index * 2 + 1, callIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                )
                val waPromptIntent = Intent(context, WhatsappSimPromptActivity::class.java).apply {
                    putExtra(WhatsappSimPromptActivity.EXTRA_CONTACT_NAME, contact.name)
                    putExtra(WhatsappSimPromptActivity.EXTRA_WHATSAPP_PHONE, contact.whatsappPhoneDigits())
                    putExtra(WhatsappSimPromptActivity.EXTRA_PREFERRED_SIM, contact.whatsappSimSlot)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                row.setOnClickPendingIntent(
                    R.id.btnWhatsappAction,
                    PendingIntent.getActivity(context, appWidgetId * 1000 + index * 2 + 2, waPromptIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                )
                views.addView(R.id.contactsContainer, row)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
