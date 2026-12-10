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
            finishAndRemoveTask()
            return
        }
        val waUri = Uri.parse("https://wa.me/$phoneDigits")
        val targetPkg = if (preferredSim == 2) "com.whatsapp.w4b" else "com.whatsapp"
        val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (isInstalled(targetPkg)) setPackage(targetPkg)
        }
        try {
            startActivity(waIntent)
        } catch (_: Exception) {
            startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW, waUri), "WhatsApp seç"))
        }
        finishAndRemoveTask()
    }

    private fun isInstalled(pkg: String): Boolean = try {
        packageManager.getPackageInfo(pkg, 0); true
    } catch (_: PackageManager.NameNotFoundException) { false }

    companion object {
        const val EXTRA_CONTACT_NAME = "extra_contact_name"
        const val EXTRA_WHATSAPP_PHONE = "extra_whatsapp_phone"
        const val EXTRA_PREFERRED_SIM = "extra_preferred_sim"
    }
}
