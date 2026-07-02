package com.example.arsipin

import android.app.DatePickerDialog
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import com.example.arsipin.data.database.AppDatabase
import com.example.arsipin.data.entity.SuratKeluar
import kotlinx.coroutines.launch
import java.util.Calendar

class FormSuratKeluarActivity : AppCompatActivity() {

    private lateinit var etNomorUrut: EditText
    private lateinit var etTanggalSurat: EditText
    private lateinit var etAsalSurat: EditText
    private lateinit var etIsiSurat: EditText
    private lateinit var etNomorSurat: EditText
    private lateinit var etTujuanSurat: EditText
    private lateinit var tvNamaFile: TextView
    private lateinit var btnSimpan: Button
    private lateinit var btnHapus: Button
    private lateinit var btnUbah: Button
    private lateinit var btnBersihkan: Button
    private lateinit var btnLampirkan: Button
    private lateinit var btnBukaFile: Button

    private lateinit var sessionPref: SharedPreferences
    private val db by lazy { AppDatabase.getInstance(this) }
    private var mode = "INPUT"
    private var suratKeluarId = 0
    private var selectedFileUri: Uri? = null

    private val filePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            selectedFileUri = uri
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            tvNamaFile.text = getFileName(uri)
            tvNamaFile.setTextColor(0xFF333333.toInt())
            if (mode == "EDIT") btnBukaFile.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_surat_keluar)
        setStatusBarColor()

        mode = intent.getStringExtra("mode") ?: "INPUT"
        suratKeluarId = intent.getIntExtra("id_surat_keluar", 0)
        sessionPref = getSharedPreferences("session_pref", MODE_PRIVATE)

        initViews()
        setupDatePicker()
        setupMode()

        if (mode == "EDIT" && suratKeluarId != 0) {
            loadData()
        } else {
            autoFillNomorUrut()
        }

        findViewById<TextView>(R.id.tvBack).setOnClickListener { finish() }
        btnSimpan.setOnClickListener { simpanData() }
        btnHapus.setOnClickListener { hapusData() }
        btnUbah.setOnClickListener { ubahData() }
        btnBersihkan.setOnClickListener { bersihkanForm() }
        btnLampirkan.setOnClickListener { filePicker.launch(arrayOf("*/*")) }
        btnBukaFile.setOnClickListener { bukaFileLampiran() }
    }

    private fun initViews() {
        etNomorUrut = findViewById(R.id.etNomorUrut)
        etTanggalSurat = findViewById(R.id.etTanggalSurat)
        etAsalSurat = findViewById(R.id.etAsalSurat)
        etIsiSurat = findViewById(R.id.etIsiSurat)
        etNomorSurat = findViewById(R.id.etNomorSurat)
        etTujuanSurat = findViewById(R.id.etTujuanSurat)
        tvNamaFile = findViewById(R.id.tvNamaFile)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnHapus = findViewById(R.id.btnHapus)
        btnUbah = findViewById(R.id.btnUbah)
        btnBersihkan = findViewById(R.id.btnBersihkan)
        btnLampirkan = findViewById(R.id.btnLampirkan)
        btnBukaFile = findViewById(R.id.btnBukaFile)
    }

    private fun setupDatePicker() {
        etTanggalSurat.isFocusable = false
        etTanggalSurat.isClickable = true
        etTanggalSurat.setOnClickListener { showDatePicker(etTanggalSurat) }
    }

    private fun showDatePicker(target: EditText) {
        val cal = Calendar.getInstance()
        val current = target.text.toString()
        if (current.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) {
            val parts = current.split("/")
            cal.set(parts[2].toInt(), parts[1].toInt() - 1, parts[0].toInt())
        }
        DatePickerDialog(this, { _, year, month, day ->
            target.setText(String.format("%02d/%02d/%04d", day, month + 1, year))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun getFileName(uri: Uri): String {
        var name = "File terpilih"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && col >= 0) name = cursor.getString(col)
        }
        return name
    }

    private fun setupMode() {
        if (mode == "INPUT") {
            btnSimpan.visibility = View.VISIBLE
            btnHapus.visibility = View.GONE
            btnUbah.visibility = View.GONE
            btnBukaFile.visibility = View.GONE
        } else {
            btnSimpan.visibility = View.GONE
            btnHapus.visibility = View.VISIBLE
            btnUbah.visibility = View.VISIBLE
            // btnBukaFile akan VISIBLE setelah loadData() jika ada pathFile
        }
    }

    private fun autoFillNomorUrut() {
        lifecycleScope.launch {
            val next = db.suratKeluarDao().getNextNomorUrut()
            etNomorUrut.setText(next.toString())
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val surat = db.suratKeluarDao().getById(suratKeluarId) ?: return@launch
            etNomorUrut.setText(surat.nomorUrut.toString())
            etTanggalSurat.setText(surat.tanggalSurat)
            etAsalSurat.setText(surat.asalSurat)
            etIsiSurat.setText(surat.isiSurat)
            etNomorSurat.setText(surat.nomorSurat)
            etTujuanSurat.setText(surat.tujuanSurat)
            if (!surat.pathFile.isNullOrEmpty()) {
                selectedFileUri = Uri.parse(surat.pathFile)
                tvNamaFile.text = getFileName(selectedFileUri!!)
                tvNamaFile.setTextColor(0xFF333333.toInt())
                btnBukaFile.visibility = View.VISIBLE
            }
        }
    }

    private fun simpanData() {
        val nomorUrut = etNomorUrut.text.toString().trim()
        val tujuanSurat = etTujuanSurat.text.toString().trim()
        if (nomorUrut.isEmpty() || tujuanSurat.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_kosong_keluar), Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val surat = SuratKeluar(
                nomorUrut = nomorUrut.toIntOrNull() ?: 1,
                tanggalSurat = etTanggalSurat.text.toString().trim(),
                asalSurat = etAsalSurat.text.toString().trim(),
                isiSurat = etIsiSurat.text.toString().trim(),
                nomorSurat = etNomorSurat.text.toString().trim(),
                tujuanSurat = tujuanSurat,
                pathFile = selectedFileUri?.toString(),
                idUser = sessionPref.getInt("session_id_user", 1)
            )
            db.suratKeluarDao().insert(surat)
            Toast.makeText(this@FormSuratKeluarActivity, getString(R.string.toast_simpan_keluar), Toast.LENGTH_SHORT).show()
            navigateToList()
        }
    }

    private fun ubahData() {
        val nomorUrut = etNomorUrut.text.toString().trim()
        if (nomorUrut.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_kode_kosong), Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val existing = db.suratKeluarDao().getById(suratKeluarId) ?: return@launch
            val updated = existing.copy(
                nomorUrut = nomorUrut.toIntOrNull() ?: existing.nomorUrut,
                tanggalSurat = etTanggalSurat.text.toString().trim(),
                asalSurat = etAsalSurat.text.toString().trim(),
                isiSurat = etIsiSurat.text.toString().trim(),
                nomorSurat = etNomorSurat.text.toString().trim(),
                tujuanSurat = etTujuanSurat.text.toString().trim(),
                pathFile = selectedFileUri?.toString() ?: existing.pathFile,
                updatedAt = System.currentTimeMillis()
            )
            db.suratKeluarDao().update(updated)
            Toast.makeText(this@FormSuratKeluarActivity, getString(R.string.toast_ubah), Toast.LENGTH_SHORT).show()
            navigateToList()
        }
    }

    private fun hapusData() {
        lifecycleScope.launch {
            val surat = db.suratKeluarDao().getById(suratKeluarId)
            if (surat != null) {
                db.suratKeluarDao().delete(surat)
                Toast.makeText(this@FormSuratKeluarActivity, getString(R.string.toast_hapus), Toast.LENGTH_SHORT).show()
            }
            navigateToList()
        }
    }

    private fun bukaFileLampiran() {
        val uri = selectedFileUri
        if (uri == null) {
            Toast.makeText(this, "Tidak ada file lampiran", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, contentResolver.getType(uri) ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Buka dengan..."))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bersihkanForm() {
        etNomorUrut.text.clear()
        etTanggalSurat.text.clear()
        etAsalSurat.text.clear()
        etIsiSurat.text.clear()
        etNomorSurat.text.clear()
        etTujuanSurat.text.clear()
        selectedFileUri = null
        tvNamaFile.text = "Belum ada file dipilih"
        tvNamaFile.setTextColor(0xFF9E9E9E.toInt())
        if (mode == "EDIT") btnBukaFile.visibility = View.GONE
        Toast.makeText(this, getString(R.string.toast_bersihkan), Toast.LENGTH_SHORT).show()
    }

    private fun navigateToList() {
        val intent = Intent(this, SuratKeluarActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    @Suppress("DEPRECATION")
    private fun setStatusBarColor() {
        try {
            window.statusBarColor = "#BE185D".toColorInt()
        } catch (e: Exception) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.pink_dark)
        }
    }
}
