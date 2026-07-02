package com.example.arsipin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModelProvider
import com.example.arsipin.viewmodel.DashboardViewModel

class DashboardActivity : AppCompatActivity() {

    private lateinit var sessionPref: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)
        setStatusBarColor()

        sessionPref = getSharedPreferences("session_pref", MODE_PRIVATE)

        val tvJumlahSuratMasuk = findViewById<TextView>(R.id.tvJumlahSuratMasuk)
        val tvJumlahSuratKeluar = findViewById<TextView>(R.id.tvJumlahSuratKeluar)
        val btnSuratMasuk = findViewById<Button>(R.id.btnSuratMasuk)
        val btnSuratKeluar = findViewById<Button>(R.id.btnSuratKeluar)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
        viewModel.countSuratMasuk.observe(this) { tvJumlahSuratMasuk.text = (it ?: 0).toString() }
        viewModel.countSuratKeluar.observe(this) { tvJumlahSuratKeluar.text = (it ?: 0).toString() }

        btnSuratMasuk.setOnClickListener {
            startActivity(Intent(this, SuratMasukActivity::class.java))
        }
        btnSuratKeluar.setOnClickListener {
            startActivity(Intent(this, SuratKeluarActivity::class.java))
        }
        btnLogout.setOnClickListener {
            sessionPref.edit { clear() }
            Toast.makeText(this, "Logout berhasil", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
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
