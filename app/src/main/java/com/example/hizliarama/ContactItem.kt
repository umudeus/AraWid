package com.example.hizliarama

import org.json.JSONObject

data class ContactItem(
    val id: String,
    val name: String,
    val extCode: String,
    val mobile: String,
    val photoPath: String?,
    val whatsappSimSlot: Int = 1
) {
    fun dialNumber(): String = extCode.trim().ifEmpty { mobile.trim() }

    fun whatsappPhoneDigits(): String {
        val raw = mobile.trim().filter { it.isDigit() }
        return when {
            raw.startsWith("90") && raw.length >= 12 -> raw
            raw.startsWith("0") && raw.length == 11 -> "9$raw"
            raw.length == 10 -> "90$raw"
            else -> raw
        }
    }

    fun widgetSubtitle(): String {
        val ext = extCode.trim()
        val mob = mobile.trim()
        return when {
            ext.isNotEmpty() && mob.isNotEmpty() -> "$ext · $mob"
            ext.isNotEmpty() -> ext
            else -> mob
        }
    }

    fun dialModeLabel(): String {
        val sub = widgetSubtitle()
        return if (sub.isNotEmpty()) "$sub · WA: SIM$whatsappSimSlot" else "WA: SIM$whatsappSimSlot"
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("extCode", extCode)
        put("mobile", mobile)
        put("photoPath", photoPath ?: "")
        put("whatsappSimSlot", whatsappSimSlot)
    }

    companion object {
        fun fromJson(obj: JSONObject): ContactItem = ContactItem(
            id = obj.optString("id"),
            name = obj.optString("name"),
            extCode = obj.optString("extCode"),
            mobile = obj.optString("mobile"),
            photoPath = obj.optString("photoPath").takeIf { it.isNotBlank() },
            whatsappSimSlot = obj.optInt("whatsappSimSlot", 1).let { if (it == 2) 2 else 1 }
        )
    }
}
