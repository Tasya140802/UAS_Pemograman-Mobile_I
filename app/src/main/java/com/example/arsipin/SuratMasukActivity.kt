package com.example.arsipin

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.arsipin.adapter.SuratMasukAdapter
import com.example.arsipin.viewmodel.SuratMasukViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class SuratMasukActivity : AppCompatActivity() {

    private lateinit var viewModel: SuratMasukViewModel
    private lateinit var adapter: SuratMasukAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_surat_masuk)
        setStatusBarColor()

        val rvSuratMasuk = findViewById<RecyclerView>(R.id.rvSuratMasuk)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val fab = findViewById<FloatingActionButton>(R.id.fabTambah)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val tvBack = findViewById<TextView>(R.id.tvBack)

        tvBack.setOnClickListener { finish() }

        adapter = SuratMasukAdapter { surat ->
            val intent = Intent(this, DetailSuratMasukActivity::class.java)
            intent.putExtra("id_surat_masuk", surat.idSuratMasuk)
            startActivity(intent)
        }
        rvSuratMasuk.layoutManager = LinearLayoutManager(this)
        rvSuratMasuk.adapter = adapter

        viewModel = ViewModelProvider(this)[SuratMasukViewModel::class.java]
        viewModel.allSuratMasuk.observe(this) { list ->
            val query = etSearch.text.toString()
            val filtered = filterList(list, query)
            adapter.submitList(filtered)
            tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val list = viewModel.allSuratMasuk.value ?: emptyList()
                val filtered = filterList(list, s?.toString() ?: "")
                adapter.submitList(filtered)
                tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        fab.setOnClickListener {
            val intent = Intent(this, FormSuratMasukActivity::class.java)
            intent.putExtra("mode", "INPUT")
            startActivity(intent)
        }
    }

    private fun filterList(list: List<com.example.arsipin.data.entity.SuratMasuk>, query: String) =
        if (query.isEmpty()) list
        else list.filter {
            it.nomorSurat.contains(query, true) ||
            it.pengirim.contains(query, true) ||
            it.perihal.contains(query, true) ||
            it.kodeSurat.contains(query, true)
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
