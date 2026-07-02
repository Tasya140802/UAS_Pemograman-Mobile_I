package com.example.arsipin.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.arsipin.data.entity.SuratMasuk

@Dao
interface SuratMasukDao {
    @Insert
    suspend fun insert(suratMasuk: SuratMasuk)

    @Update
    suspend fun update(suratMasuk: SuratMasuk)

    @Delete
    suspend fun delete(suratMasuk: SuratMasuk)

    @Query("SELECT * FROM tbl_surat_masuk ORDER BY created_at DESC")
    fun getAll(): LiveData<List<SuratMasuk>>

    @Query("SELECT COUNT(*) FROM tbl_surat_masuk")
    fun getCount(): LiveData<Int>

    @Query("SELECT * FROM tbl_surat_masuk WHERE id_surat_masuk = :id LIMIT 1")
    suspend fun getById(id: Int): SuratMasuk?
}
