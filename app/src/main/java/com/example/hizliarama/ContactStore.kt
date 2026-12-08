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
    private const val LIST_IMAGE_NAME = "liste_guncel.jpg"

    fun getContacts(context: Context): MutableList<ContactItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CONTACTS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { i -> ContactItem.fromJson(arr.getJSONObject(i)) }
    }

    fun saveContacts(context: Context, list: List<ContactItem>) {
        val arr = JSONArray().apply { list.forEach { put(it.toJson()) } }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CONTACTS, arr.toString())
            .apply()
    }

    fun getDirectoryPhotoFile(context: Context): File =
        File(File(context.filesDir, "images").apply { if (!exists()) mkdirs() }, LIST_IMAGE_NAME)

    fun hasDirectoryPhoto(context: Context): Boolean =
        getDirectoryPhotoFile(context).let { it.exists() && it.length() > 0L }

    fun saveDirectoryPhotoFromUri(context: Context, uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(getDirectoryPhotoFile(context), false).use { output ->
                    input.copyTo(output)
                }
            }
            hasDirectoryPhoto(context)
        } catch (_: Exception) {
            false
        }
    }

    fun saveContactAvatarFromUri(context: Context, uri: Uri, contactId: String): String? {
        return try {
            val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                ?: return null
            val scaled = Bitmap.createScaledBitmap(bmp, 160, 160, true)
            val dir = File(context.filesDir, "avatars").apply { if (!exists()) mkdirs() }
            val out = File(dir, "$contactId.jpg")
            FileOutputStream(out, false).use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            if (scaled !== bmp) scaled.recycle()
            bmp.recycle()
            out.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
