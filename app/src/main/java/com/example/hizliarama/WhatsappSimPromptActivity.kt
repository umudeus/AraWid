package com.example.hizliarama

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class WhatsappSimPromptActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val phoneDigits = intent.getStringExtra(EXTRA_WHATSAPP_PHONE).orEmpty().trim()
        val preferredSim = intent.getIntExtra(EXTRA_PREFERRED_SIM, 1)

        if (phoneDigits.isEmpty()) {
            Toast.makeText(this, "WhatsApp için cep numarası girilmemiş", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        openWhatsappForSim(phoneDigits, preferredSim)
        finish()
    }

    private fun openWhatsappForSim(phoneDigits: String, simSlot: Int) {
        val waUri = Uri.parse("https://wa.me/$phoneDigits")
        val pkgs = if (simSlot == 2) {
            listOf("com.whatsapp.w4b", "com.whatsapp")
        } else {
            listOf("com.whatsapp", "com.whatsapp.w4b")
        }
        val targetPkg = pkgs.firstOrNull { isPackageInstalled(it) }

        val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (targetPkg != null) setPackage(targetPkg)
        }

        try {
            startActivity(waIntent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, waUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (_: Exception) {
                Toast.makeText(this, "WhatsApp açılamadı", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isPackageInstalled(pkgName: String): Boolean {
        return try {
            packageManager.getPackageInfo(pkgName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    companion object {
        const val EXTRA_CONTACT_NAME = "extra_contact_name"
        const val EXTRA_WHATSAPP_PHONE = "extra_whatsapp_phone"
        const val EXTRA_PREFERRED_SIM = "extra_preferred_sim"
    }
}
