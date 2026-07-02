package com.example.arsipin.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.arsipin.data.entity.User

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User)

    @Query("SELECT * FROM tbl_user WHERE nama_akun = :namaAkun AND kata_sandi = :kataSandi LIMIT 1")
    suspend fun login(namaAkun: String, kataSandi: String): User?

    @Query("SELECT COUNT(*) FROM tbl_user")
    suspend fun getCount(): Int
}
