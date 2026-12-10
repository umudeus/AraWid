package com.example.hizliarama

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MainActivity : AppCompatActivity() {
    private lateinit var tvListStatus: TextView
    private lateinit var etName: EditText
    private lateinit var etExtCode: EditText
    private lateinit var etMobile: EditText
    private lateinit var rbSim1: RadioButton
    private lateinit var rbSim2: RadioButton
    private lateinit var rvContacts: RecyclerView
    private var editingContactId: String? = null
    private var editingExistingPhotoPath: String? = null
    private var selectedAvatarUri: Uri? = null
    private val contacts = mutableListOf<ContactItem>()
    private lateinit var adapter: ContactAdminAdapter

    private val pickDahiliPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && ContactStore.saveDahiliPhotoFromUri(this, uri)) {
            refreshListStatus(); HizliAramaWidget.refreshAllWidgets(this)
            Toast.makeText(this, "Dahili liste fotoğrafı kaydedildi", Toast.LENGTH_SHORT).show()
        }
    }
    private val pickSirketPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && ContactStore.saveSirketPhotoFromUri(this, uri)) {
            refreshListStatus(); HizliAramaWidget.refreshAllWidgets(this)
            Toast.makeText(this, "Şirket hatları fotoğrafı kaydedildi", Toast.LENGTH_SHORT).show()
        }
    }
    private val pickContactPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        selectedAvatarUri = uri
        if (uri != null) Toast.makeText(this, "Özel foto seçildi (kaydedince uygulanır)", Toast.LENGTH_SHORT).show()
    }
    private val pickFromPhoneContacts = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) result.data?.data?.let { readContactFromUri(it) }
    }

    override fun onResume() { super.onResume(); HizliAramaWidget.refreshAllWidgets(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applyProDarkUx()
        val edBtn = android.widget.Button(this).apply {
            text = "🎨 Editör"; isAllCaps = false; setTextColor(android.graphics.Color.WHITE)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#2563EB")); cornerRadius = 24f * resources.displayMetrics.density }
            val p = (12 * resources.displayMetrics.density).toInt(); setPadding(p+8, p/2, p+8, p/2)
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, StyleEditorActivity::class.java)) }
        }
        val lp = android.widget.FrameLayout.LayoutParams(-2, -2, android.view.Gravity.BOTTOM or android.view.Gravity.START).apply {
            val m = (16 * resources.displayMetrics.density).toInt(); setMargins(m, m, m, m + (24 * resources.displayMetrics.density).toInt())
        }
        findViewById<android.view.ViewGroup>(android.R.id.content).addView(edBtn, lp)
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.CALL_PHONE), 101)
        }
        tvListStatus = findViewById(R.id.tvListStatus); etName = findViewById(R.id.etName)
        etExtCode = findViewById(R.id.etExtCode); etMobile = findViewById(R.id.etMobile)
        rbSim1 = findViewById(R.id.rbSim1); rbSim2 = findViewById(R.id.rbSim2); rvContacts = findViewById(R.id.rvContacts)

        contacts.addAll(ContactStore.getContacts(this))
        adapter = ContactAdminAdapter(contacts, { startEditing(it) }, { pos ->
            val removed = contacts.removeAt(pos)
            if (editingContactId == removed.id) clearForm()
            ContactStore.saveContacts(this, contacts); adapter.notifyItemRemoved(pos); HizliAramaWidget.refreshAllWidgets(this)
        })
        rvContacts.layoutManager = LinearLayoutManager(this); rvContacts.adapter = adapter

        findViewById<Button>(R.id.btnUpdateDahiliPhoto).setOnClickListener { pickDahiliPhoto.launch("image/*") }
        findViewById<Button>(R.id.btnUpdateSirketPhoto).setOnClickListener { pickSirketPhoto.launch("image/*") }
        findViewById<Button>(R.id.btnPickFromContacts).setOnClickListener { pickFromPhoneContacts.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }
        findViewById<Button>(R.id.btnPickContactPhoto).setOnClickListener { pickContactPhoto.launch("image/*") }
        findViewById<Button>(R.id.btnClearForm).setOnClickListener { clearForm() }
        findViewById<Button>(R.id.btnSaveContact).setOnClickListener {
            val name = etName.text.toString().trim(); val ext = etExtCode.text.toString().trim()
            val mobile = etMobile.text.toString().trim(); val simSlot = if (rbSim2.isChecked) 2 else 1
            if (name.isEmpty() || (ext.isEmpty() && mobile.isEmpty())) {
                Toast.makeText(this, "İsim ve 4 haneli kod veya cep gir", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            val id = editingContactId ?: UUID.randomUUID().toString()
            val avatarPath = selectedAvatarUri?.let { ContactStore.saveContactAvatarFromUri(this, it, id) } ?: editingExistingPhotoPath
            val newItem = ContactItem(id, name, ext, mobile, avatarPath, simSlot)
            val idx = contacts.indexOfFirst { it.id == id }
            if (idx >= 0) { contacts[idx] = newItem; adapter.notifyItemChanged(idx); Toast.makeText(this, "Girdi güncellendi", Toast.LENGTH_SHORT).show() }
            else { contacts.add(newItem); adapter.notifyItemInserted(contacts.size - 1); Toast.makeText(this, "Kişi eklendi", Toast.LENGTH_SHORT).show() }
            ContactStore.saveContacts(this, contacts); HizliAramaWidget.refreshAllWidgets(this); clearForm()
        }
        refreshListStatus(); HizliAramaWidget.refreshAllWidgets(this)
    }

    private fun readContactFromUri(uri: Uri) {
        try {
            contentResolver.query(uri, arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.PHOTO_URI), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val n = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME).takeIf { it >= 0 }?.let { c.getString(it) }.orEmpty()
                    val p = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER).takeIf { it >= 0 }?.let { c.getString(it) }.orEmpty()
                    val ph = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI).takeIf { it >= 0 }?.let { c.getString(it) }
                    if (n.isNotBlank()) etName.setText(n)
                    if (p.isNotBlank()) etMobile.setText(p)
                    if (!ph.isNullOrBlank()) saveAvatarFromStringUri(Uri.parse(ph), editingContactId ?: "temp_${UUID.randomUUID()}")?.let { editingExistingPhotoPath = it; selectedAvatarUri = null }
                    Toast.makeText(this, "Rehberden çekildi; dilediğin gibi düzenleyebilirsin", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (_: Exception) { Toast.makeText(this, "Rehber kaydı okunamadı", Toast.LENGTH_SHORT).show() }
    }

    private fun saveAvatarFromStringUri(uri: Uri, contactId: String): String? {
        return try {
            val bmp = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
            val scaled = Bitmap.createScaledBitmap(bmp, 160, 160, true)
            val out = File(File(filesDir, "avatars").apply { if (!exists()) mkdirs() }, "$contactId.jpg")
            FileOutputStream(out, false).use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            if (scaled !== bmp) scaled.recycle(); bmp.recycle(); out.absolutePath
        } catch (_: Exception) { null }
    }

    private fun startEditing(position: Int) {
        val item = contacts[position]; editingContactId = item.id; editingExistingPhotoPath = item.photoPath; selectedAvatarUri = null
        etName.setText(item.name); etExtCode.setText(item.extCode); etMobile.setText(item.mobile)
        if (item.whatsappSimSlot == 2) rbSim2.isChecked = true else rbSim1.isChecked = true
        Toast.makeText(this, "${item.name} düzenleme modunda", Toast.LENGTH_SHORT).show()
    }

    private fun clearForm() {
        editingContactId = null; editingExistingPhotoPath = null; selectedAvatarUri = null
        etName.text.clear(); etExtCode.text.clear(); etMobile.text.clear(); rbSim1.isChecked = true
    }

    private fun refreshListStatus() {
        val d = if (ContactStore.hasDahiliPhoto(this)) "Hazır" else "Yok"
        val s = if (ContactStore.hasSirketPhoto(this)) "Hazır" else "Yok"
        tvListStatus.text = "Dahili: $d · Şirket hatları: $s"
    }

    private class ContactAdminAdapter(private val items: List<ContactItem>, private val onEdit: (Int) -> Unit, private val onDelete: (Int) -> Unit) : RecyclerView.Adapter<ContactAdminAdapter.VH>() {
        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val ivAvatar: ImageView = v.findViewById(R.id.ivItemAvatar); val tvName: TextView = v.findViewById(R.id.tvItemName)
            val tvDetail: TextView = v.findViewById(R.id.tvItemDetail); val btnEdit: Button = v.findViewById(R.id.btnEdit); val btnDelete: Button = v.findViewById(R.id.btnDelete)
        }
        override fun onCreateViewHolder(p: ViewGroup, t: Int): VH = VH(LayoutInflater.from(p.context).inflate(R.layout.item_contact_admin, p, false))
        override fun onBindViewHolder(h: VH, pos: Int) {
            val item = items[pos]; h.tvName.text = item.name; h.tvDetail.text = item.dialModeLabel()
            val bmp = item.photoPath?.let { BitmapFactory.decodeFile(it) }
            if (bmp != null) h.ivAvatar.setImageBitmap(bmp) else h.ivAvatar.setImageResource(R.drawable.ic_launcher_foreground)
            h.btnEdit.setOnClickListener { onEdit(pos) }; h.btnDelete.setOnClickListener { onDelete(pos) }
        }
        override fun getItemCount(): Int = items.size
    }

    private fun applyProDarkUx() {
        window.statusBarColor = android.graphics.Color.parseColor("#0B1120")
        val d = resources.displayMetrics.density
        fun bg(hex: String, r: Int, st: String? = null) = android.graphics.drawable.GradientDrawable().apply {
            setColor(android.graphics.Color.parseColor(hex)); cornerRadius = r * d
            if (st != null) setStroke((1 * d).toInt(), android.graphics.Color.parseColor(st))
        }
        fun styleTree(v: android.view.View) {
            when (v) {
                is android.widget.EditText -> {
                    v.setTextColor(android.graphics.Color.WHITE)
                    v.setHintTextColor(android.graphics.Color.parseColor("#64748B"))
                    v.background = bg("#111827", 12, "#1E293B")
                    val p = (12 * d).toInt(); v.setPadding(p, p, p, p)
                }
                is android.widget.Button -> {
                    v.isAllCaps = false
                    v.setTextColor(android.graphics.Color.WHITE)
                    if (v.text.toString().contains("Sil", true)) v.background = bg("#7F1D1D", 12)
                    else if (v.text.toString().contains("Editör", true)) v.background = bg("#2563EB", 24)
                    else v.background = bg("#1E293B", 12, "#334155")
                }
                is android.widget.TextView -> {
                    if (v.currentTextColor == android.graphics.Color.BLACK || v.currentTextColor == -1979711488) {
                        v.setTextColor(android.graphics.Color.parseColor("#E2E8F0"))
                    }
                }
                is android.view.ViewGroup -> {
                    for (i in 0 until v.childCount) styleTree(v.getChildAt(i))
                }
            }
        }
        val root = findViewById<android.view.ViewGroup>(android.R.id.content).getChildAt(0)
        root?.setBackgroundColor(android.graphics.Color.parseColor("#0B1120"))
        if (root != null) styleTree(root)
    }

}
