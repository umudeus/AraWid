package com.example.hizliarama

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream

object ContactStore {
    private const val PREFS_NAME = "hizli_arama_prefs"
    private const val KEY_CONTACTS = "contacts_json"
    private const val DAHILI_IMAGE_NAME = "dahili_liste.jpg"
    private const val SIRKET_IMAGE_NAME = "sirket_hatlari.jpg"

    fun getContacts(context: Context): MutableList<ContactItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_CONTACTS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { i -> ContactItem.fromJson(arr.getJSONObject(i)) }
    }

    fun saveContacts(context: Context, list: List<ContactItem>) {
        val arr = JSONArray().apply { list.forEach { put(it.toJson()) } }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_CONTACTS, arr.toString()).apply()
    }

    private fun getImageFile(context: Context, fileName: String): File =
        File(File(context.filesDir, "images").apply { if (!exists()) mkdirs() }, fileName)

    fun getDahiliPhotoFile(context: Context): File = getImageFile(context, DAHILI_IMAGE_NAME)
    fun getSirketPhotoFile(context: Context): File = getImageFile(context, SIRKET_IMAGE_NAME)
    fun hasDahiliPhoto(context: Context): Boolean = getDahiliPhotoFile(context).let { it.exists() && it.length() > 0L }
    fun hasSirketPhoto(context: Context): Boolean = getSirketPhotoFile(context).let { it.exists() && it.length() > 0L }
    fun saveDahiliPhotoFromUri(context: Context, uri: Uri): Boolean = savePhotoToFile(context, uri, getDahiliPhotoFile(context))
    fun saveSirketPhotoFromUri(context: Context, uri: Uri): Boolean = savePhotoToFile(context, uri, getSirketPhotoFile(context))

    private fun savePhotoToFile(context: Context, uri: Uri, outFile: File): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile, false).use { output -> input.copyTo(output) }
            }
            outFile.exists() && outFile.length() > 0L
        } catch (_: Exception) { false }
    }

    fun saveContactAvatarFromUri(context: Context, uri: Uri, contactId: String): String? {
        return try {
            val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
            val scaled = Bitmap.createScaledBitmap(bmp, 160, 160, true)
            val dir = File(context.filesDir, "avatars").apply { if (!exists()) mkdirs() }
            val out = File(dir, "$contactId.jpg")
            FileOutputStream(out, false).use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            if (scaled !== bmp) scaled.recycle()
            bmp.recycle()
            out.absolutePath
        } catch (_: Exception) { null }
    }
}
