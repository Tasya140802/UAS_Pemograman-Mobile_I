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

class DetailSuratKeluarActivity : AppCompatActivity() {

    private var suratKeluarId = 0
    private var pathFile: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_surat_keluar)
        setStatusBarColor()

        suratKeluarId = intent.getIntExtra("id_surat_keluar", 0)
        if (suratKeluarId == 0) { finish(); return }

        val tvBack = findViewById<TextView>(R.id.tvBack)
        val tvNomorUrut = findViewById<TextView>(R.id.tvNomorUrut)
        val tvTanggalSurat = findViewById<TextView>(R.id.tvTanggalSurat)
        val tvAsalSurat = findViewById<TextView>(R.id.tvAsalSurat)
        val tvIsiSurat = findViewById<TextView>(R.id.tvIsiSurat)
        val tvNomorSurat = findViewById<TextView>(R.id.tvNomorSurat)
        val tvTujuanSurat = findViewById<TextView>(R.id.tvTujuanSurat)
        val tvNamaFile = findViewById<TextView>(R.id.tvNamaFile)
        val btnBukaFile = findViewById<Button>(R.id.btnBukaFile)
        val btnUbah = findViewById<Button>(R.id.btnUbah)

        tvBack.setOnClickListener { finish() }

        val db = AppDatabase.getInstance(this)
        lifecycleScope.launch {
            val surat = db.suratKeluarDao().getById(suratKeluarId)
            if (surat == null) {
                Toast.makeText(this@DetailSuratKeluarActivity, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            tvNomorUrut.text = surat.nomorUrut.toString()
            tvTanggalSurat.text = surat.tanggalSurat
            tvAsalSurat.text = surat.asalSurat
            tvIsiSurat.text = surat.isiSurat
            tvNomorSurat.text = surat.nomorSurat
            tvTujuanSurat.text = surat.tujuanSurat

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
            val intent = Intent(this, FormSuratKeluarActivity::class.java)
            intent.putExtra("mode", "EDIT")
            intent.putExtra("id_surat_keluar", suratKeluarId)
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
