package com.example.arsipin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import com.example.arsipin.data.database.AppDatabase
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var sharedPref: SharedPreferences
    private lateinit var sessionPref: SharedPreferences
    private lateinit var etNamaAkun: EditText
    private lateinit var etKataSandi: EditText
    private lateinit var cbIngatSandi: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        setStatusBarColor()

        sharedPref = getSharedPreferences("login_pref", MODE_PRIVATE)
        sessionPref = getSharedPreferences("session_pref", MODE_PRIVATE)

        val sessionUserId = sessionPref.getInt("session_id_user", -1)
        if (sessionUserId != -1) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        etNamaAkun = findViewById(R.id.etNamaAkun)
        etKataSandi = findViewById(R.id.etKataSandi)
        cbIngatSandi = findViewById(R.id.cbIngatSandi)
        val tvLupaSandi = findViewById<TextView>(R.id.tvLupaSandi)
        val btnMasuk = findViewById<Button>(R.id.btnMasuk)

        cekIngatSandi()

        val db = AppDatabase.getInstance(this)

        btnMasuk.setOnClickListener {
            val namaAkun = etNamaAkun.text.toString().trim()
            val kataSandi = etKataSandi.text.toString().trim()

            if (namaAkun.isEmpty() || kataSandi.isEmpty()) {
                Toast.makeText(this, "Nama akun dan kata sandi tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = db.userDao().login(namaAkun, kataSandi)
                if (user != null) {
                    sessionPref.edit {
                        putInt("session_id_user", user.idUser)
                        putString("session_nama", user.namaLengkap)
                    }
                    if (cbIngatSandi.isChecked) simpanIngatSandi(namaAkun, kataSandi)
                    else hapusIngatSandi()

                    Toast.makeText(this@LoginActivity, "Selamat datang, ${user.namaLengkap}!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Nama akun atau kata sandi salah!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvLupaSandi.setOnClickListener {
            Toast.makeText(this, "Hubungi admin: admin@arsipin.com", Toast.LENGTH_LONG).show()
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

    private fun cekIngatSandi() {
        val savedNama = sharedPref.getString("nama_akun", "")
        val savedSandi = sharedPref.getString("kata_sandi", "")
        if (!savedNama.isNullOrEmpty() && !savedSandi.isNullOrEmpty()) {
            etNamaAkun.setText(savedNama)
            etKataSandi.setText(savedSandi)
            cbIngatSandi.isChecked = true
        }
    }

    private fun simpanIngatSandi(nama: String, sandi: String) {
        sharedPref.edit { putString("nama_akun", nama); putString("kata_sandi", sandi) }
    }

    private fun hapusIngatSandi() {
        sharedPref.edit { remove("nama_akun"); remove("kata_sandi") }
    }
}
