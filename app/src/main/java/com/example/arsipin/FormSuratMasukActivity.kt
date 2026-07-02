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
import com.example.arsipin.data.entity.SuratMasuk
import kotlinx.coroutines.launch
import java.util.Calendar

class FormSuratMasukActivity : AppCompatActivity() {

    private lateinit var etKodeSurat: EditText
    private lateinit var etTanggalInput: EditText
    private lateinit var etTanggalSurat: EditText
    private lateinit var etNomorSurat: EditText
    private lateinit var etPengirim: EditText
    private lateinit var etPerihal: EditText
    private lateinit var etDitujukan: EditText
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
    private var suratMasukId = 0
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
        setContentView(R.layout.activity_form_surat_masuk)
        setStatusBarColor()

        mode = intent.getStringExtra("mode") ?: "INPUT"
        suratMasukId = intent.getIntExtra("id_surat_masuk", 0)
        sessionPref = getSharedPreferences("session_pref", MODE_PRIVATE)

        initViews()
        setupDatePickers()
        setupMode()

        if (mode == "EDIT" && suratMasukId != 0) loadData()

        findViewById<TextView>(R.id.tvBack).setOnClickListener { finish() }
        btnSimpan.setOnClickListener { simpanData() }
        btnHapus.setOnClickListener { hapusData() }
        btnUbah.setOnClickListener { ubahData() }
        btnBersihkan.setOnClickListener { bersihkanForm() }
        btnLampirkan.setOnClickListener { filePicker.launch(arrayOf("*/*")) }
        btnBukaFile.setOnClickListener { bukaFileLampiran() }
    }

    private fun initViews() {
        etKodeSurat = findViewById(R.id.etKodeSurat)
        etTanggalInput = findViewById(R.id.etTanggalInput)
        etTanggalSurat = findViewById(R.id.etTanggalSurat)
        etNomorSurat = findViewById(R.id.etNomorSurat)
        etPengirim = findViewById(R.id.etPengirim)
        etPerihal = findViewById(R.id.etPerihal)
        etDitujukan = findViewById(R.id.etDitujukan)
        tvNamaFile = findViewById(R.id.tvNamaFile)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnHapus = findViewById(R.id.btnHapus)
        btnUbah = findViewById(R.id.btnUbah)
        btnBersihkan = findViewById(R.id.btnBersihkan)
        btnLampirkan = findViewById(R.id.btnLampirkan)
        btnBukaFile = findViewById(R.id.btnBukaFile)
    }

    private fun setupDatePickers() {
        etTanggalInput.isFocusable = false
        etTanggalInput.isClickable = true
        etTanggalInput.setOnClickListener { showDatePicker(etTanggalInput) }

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

    private fun loadData() {
        lifecycleScope.launch {
            val surat = db.suratMasukDao().getById(suratMasukId) ?: return@launch
            etKodeSurat.setText(surat.kodeSurat)
            etTanggalInput.setText(surat.tanggalInput)
            etTanggalSurat.setText(surat.tanggalSurat)
            etNomorSurat.setText(surat.nomorSurat)
            etPengirim.setText(surat.pengirim)
            etPerihal.setText(surat.perihal)
            etDitujukan.setText(surat.ditujukan)
            if (!surat.pathFile.isNullOrEmpty()) {
                selectedFileUri = Uri.parse(surat.pathFile)
                tvNamaFile.text = getFileName(selectedFileUri!!)
                tvNamaFile.setTextColor(0xFF333333.toInt())
                btnBukaFile.visibility = View.VISIBLE
            }
        }
    }

    private fun simpanData() {
        val kodeSurat = etKodeSurat.text.toString().trim()
        val pengirim = etPengirim.text.toString().trim()
        if (kodeSurat.isEmpty() || pengirim.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_kosong), Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val surat = SuratMasuk(
                kodeSurat = kodeSurat,
                tanggalInput = etTanggalInput.text.toString().trim(),
                tanggalSurat = etTanggalSurat.text.toString().trim(),
                nomorSurat = etNomorSurat.text.toString().trim(),
                pengirim = pengirim,
                perihal = etPerihal.text.toString().trim(),
                ditujukan = etDitujukan.text.toString().trim(),
                pathFile = selectedFileUri?.toString(),
                idUser = sessionPref.getInt("session_id_user", 1)
            )
            db.suratMasukDao().insert(surat)
            Toast.makeText(this@FormSuratMasukActivity, getString(R.string.toast_simpan), Toast.LENGTH_SHORT).show()
            navigateToList()
        }
    }

    private fun ubahData() {
        val kodeSurat = etKodeSurat.text.toString().trim()
        if (kodeSurat.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_kode_kosong), Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val existing = db.suratMasukDao().getById(suratMasukId) ?: return@launch
            val updated = existing.copy(
                kodeSurat = kodeSurat,
                tanggalInput = etTanggalInput.text.toString().trim(),
                tanggalSurat = etTanggalSurat.text.toString().trim(),
                nomorSurat = etNomorSurat.text.toString().trim(),
                pengirim = etPengirim.text.toString().trim(),
                perihal = etPerihal.text.toString().trim(),
                ditujukan = etDitujukan.text.toString().trim(),
                pathFile = selectedFileUri?.toString() ?: existing.pathFile,
                updatedAt = System.currentTimeMillis()
            )
            db.suratMasukDao().update(updated)
            Toast.makeText(this@FormSuratMasukActivity, getString(R.string.toast_ubah), Toast.LENGTH_SHORT).show()
            navigateToList()
        }
    }

    private fun hapusData() {
        lifecycleScope.launch {
            val surat = db.suratMasukDao().getById(suratMasukId)
            if (surat != null) {
                db.suratMasukDao().delete(surat)
                Toast.makeText(this@FormSuratMasukActivity, getString(R.string.toast_hapus), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@FormSuratMasukActivity, getString(R.string.toast_tidak_ada_data), Toast.LENGTH_SHORT).show()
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
        etKodeSurat.text.clear()
        etTanggalInput.text.clear()
        etTanggalSurat.text.clear()
        etNomorSurat.text.clear()
        etPengirim.text.clear()
        etPerihal.text.clear()
        etDitujukan.text.clear()
        selectedFileUri = null
        tvNamaFile.text = "Belum ada file dipilih"
        tvNamaFile.setTextColor(0xFF9E9E9E.toInt())
        if (mode == "EDIT") btnBukaFile.visibility = View.GONE
        Toast.makeText(this, getString(R.string.toast_bersihkan), Toast.LENGTH_SHORT).show()
    }

    private fun navigateToList() {
        val intent = Intent(this, SuratMasukActivity::class.java)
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
