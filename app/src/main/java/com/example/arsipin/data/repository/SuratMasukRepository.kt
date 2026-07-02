package com.example.arsipin.data.repository

import androidx.lifecycle.LiveData
import com.example.arsipin.data.dao.SuratMasukDao
import com.example.arsipin.data.entity.SuratMasuk

class SuratMasukRepository(private val dao: SuratMasukDao) {
    val allSuratMasuk: LiveData<List<SuratMasuk>> = dao.getAll()
    val count: LiveData<Int> = dao.getCount()

    suspend fun insert(suratMasuk: SuratMasuk) = dao.insert(suratMasuk)
    suspend fun update(suratMasuk: SuratMasuk) = dao.update(suratMasuk)
    suspend fun delete(suratMasuk: SuratMasuk) = dao.delete(suratMasuk)
    suspend fun getById(id: Int): SuratMasuk? = dao.getById(id)
}
