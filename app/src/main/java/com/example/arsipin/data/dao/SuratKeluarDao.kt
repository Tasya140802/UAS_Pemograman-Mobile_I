package com.example.arsipin.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.arsipin.data.entity.SuratKeluar

@Dao
interface SuratKeluarDao {
    @Insert
    suspend fun insert(suratKeluar: SuratKeluar)

    @Update
    suspend fun update(suratKeluar: SuratKeluar)

    @Delete
    suspend fun delete(suratKeluar: SuratKeluar)

    @Query("SELECT * FROM tbl_surat_keluar ORDER BY created_at DESC")
    fun getAll(): LiveData<List<SuratKeluar>>

    @Query("SELECT COUNT(*) FROM tbl_surat_keluar")
    fun getCount(): LiveData<Int>

    @Query("SELECT * FROM tbl_surat_keluar WHERE id_surat_keluar = :id LIMIT 1")
    suspend fun getById(id: Int): SuratKeluar?

    @Query("SELECT COALESCE(MAX(nomor_urut), 0) + 1 FROM tbl_surat_keluar")
    suspend fun getNextNomorUrut(): Int
}
