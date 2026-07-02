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
import com.example.arsipin.adapter.SuratKeluarAdapter
import com.example.arsipin.viewmodel.SuratKeluarViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class SuratKeluarActivity : AppCompatActivity() {

    private lateinit var viewModel: SuratKeluarViewModel
    private lateinit var adapter: SuratKeluarAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_surat_keluar)
        setStatusBarColor()

        val rvSuratKeluar = findViewById<RecyclerView>(R.id.rvSuratKeluar)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val fab = findViewById<FloatingActionButton>(R.id.fabTambah)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val tvBack = findViewById<TextView>(R.id.tvBack)

        tvBack.setOnClickListener { finish() }

        adapter = SuratKeluarAdapter { surat ->
            val intent = Intent(this, DetailSuratKeluarActivity::class.java)
            intent.putExtra("id_surat_keluar", surat.idSuratKeluar)
            startActivity(intent)
        }
        rvSuratKeluar.layoutManager = LinearLayoutManager(this)
        rvSuratKeluar.adapter = adapter

        viewModel = ViewModelProvider(this)[SuratKeluarViewModel::class.java]
        viewModel.allSuratKeluar.observe(this) { list ->
            val query = etSearch.text.toString()
            val filtered = filterList(list, query)
            adapter.submitList(filtered)
            tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val list = viewModel.allSuratKeluar.value ?: emptyList()
                val filtered = filterList(list, s?.toString() ?: "")
                adapter.submitList(filtered)
                tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        fab.setOnClickListener {
            val intent = Intent(this, FormSuratKeluarActivity::class.java)
            intent.putExtra("mode", "INPUT")
            startActivity(intent)
        }
    }

    private fun filterList(list: List<com.example.arsipin.data.entity.SuratKeluar>, query: String) =
        if (query.isEmpty()) list
        else list.filter {
            it.nomorSurat.contains(query, true) ||
            it.tujuanSurat.contains(query, true) ||
            it.isiSurat.contains(query, true) ||
            it.asalSurat.contains(query, true)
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
