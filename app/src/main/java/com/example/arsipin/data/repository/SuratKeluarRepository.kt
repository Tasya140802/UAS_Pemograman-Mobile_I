package com.example.arsipin.data.repository

import androidx.lifecycle.LiveData
import com.example.arsipin.data.dao.SuratKeluarDao
import com.example.arsipin.data.entity.SuratKeluar

class SuratKeluarRepository(private val dao: SuratKeluarDao) {
    val allSuratKeluar: LiveData<List<SuratKeluar>> = dao.getAll()
    val count: LiveData<Int> = dao.getCount()

    suspend fun insert(suratKeluar: SuratKeluar) = dao.insert(suratKeluar)
    suspend fun update(suratKeluar: SuratKeluar) = dao.update(suratKeluar)
    suspend fun delete(suratKeluar: SuratKeluar) = dao.delete(suratKeluar)
    suspend fun getById(id: Int): SuratKeluar? = dao.getById(id)
    suspend fun getNextNomorUrut(): Int = dao.getNextNomorUrut()
}
