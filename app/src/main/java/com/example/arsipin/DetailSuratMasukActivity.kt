package com.example.arsipin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import com.example.arsipin.data.database.AppDatabase
import kotlinx.coroutines.launch

class DetailSuratMasukActivity : AppCompatActivity() {

    private var suratMasukId = 0
    private var pathFile: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_surat_masuk)
        setStatusBarColor()

        suratMasukId = intent.getIntExtra("id_surat_masuk", 0)
        if (suratMasukId == 0) { finish(); return }

        val tvBack = findViewById<TextView>(R.id.tvBack)
        val tvKodeSurat = findViewById<TextView>(R.id.tvKodeSurat)
        val tvTanggalInput = findViewById<TextView>(R.id.tvTanggalInput)
        val tvTanggalSurat = findViewById<TextView>(R.id.tvTanggalSurat)
        val tvNomorSurat = findViewById<TextView>(R.id.tvNomorSurat)
        val tvPengirim = findViewById<TextView>(R.id.tvPengirim)
        val tvPerihal = findViewById<TextView>(R.id.tvPerihal)
        val tvDitujukan = findViewById<TextView>(R.id.tvDitujukan)
        val tvNamaFile = findViewById<TextView>(R.id.tvNamaFile)
        val btnBukaFile = findViewById<Button>(R.id.btnBukaFile)
        val btnUbah = findViewById<Button>(R.id.btnUbah)

        tvBack.setOnClickListener { finish() }

        val db = AppDatabase.getInstance(this)
        lifecycleScope.launch {
            val surat = db.suratMasukDao().getById(suratMasukId)
            if (surat == null) {
                Toast.makeText(this@DetailSuratMasukActivity, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            tvKodeSurat.text = surat.kodeSurat
            tvTanggalInput.text = surat.tanggalInput
            tvTanggalSurat.text = surat.tanggalSurat
            tvNomorSurat.text = surat.nomorSurat
            tvPengirim.text = surat.pengirim
            tvPerihal.text = surat.perihal
            tvDitujukan.text = surat.ditujukan

            if (!surat.pathFile.isNullOrEmpty()) {
                pathFile = surat.pathFile
                val uri = Uri.parse(surat.pathFile)
                tvNamaFile.text = getFileName(uri)
                tvNamaFile.setTextColor(0xFF111111.toInt())
                btnBukaFile.visibility = View.VISIBLE
            }
        }

        btnBukaFile.setOnClickListener { bukaFile() }

        btnUbah.setOnClickListener {
            val intent = Intent(this, FormSuratMasukActivity::class.java)
            intent.putExtra("mode", "EDIT")
            intent.putExtra("id_surat_masuk", suratMasukId)
            startActivity(intent)
            finish()
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "File lampiran"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && col >= 0) name = cursor.getString(col)
        }
        return name
    }

    private fun bukaFile() {
        val path = pathFile ?: return
        try {
            val uri = Uri.parse(path)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, contentResolver.getType(uri) ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Buka dengan..."))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show()
        }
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
