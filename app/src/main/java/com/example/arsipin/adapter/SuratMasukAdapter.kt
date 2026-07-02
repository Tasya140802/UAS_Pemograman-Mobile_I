package com.example.arsipin.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.arsipin.R
import com.example.arsipin.data.entity.SuratMasuk

class SuratMasukAdapter(
    private val onClick: (SuratMasuk) -> Unit
) : RecyclerView.Adapter<SuratMasukAdapter.ViewHolder>() {

    private var list: List<SuratMasuk> = emptyList()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNomorSurat: TextView = view.findViewById(R.id.tvNomorSurat)
        val tvPengirim: TextView = view.findViewById(R.id.tvPengirim)
        val tvPerihal: TextView = view.findViewById(R.id.tvPerihal)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_surat_masuk, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.tvNomorSurat.text = item.nomorSurat
        holder.tvPengirim.text = item.pengirim
        holder.tvPerihal.text = item.perihal
        holder.tvTanggal.text = item.tanggalSurat
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = list.size

    fun submitList(newList: List<SuratMasuk>) {
        list = newList
        notifyDataSetChanged()
    }
}
