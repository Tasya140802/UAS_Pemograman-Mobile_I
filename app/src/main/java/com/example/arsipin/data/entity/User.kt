package com.example.arsipin.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tbl_user",
    indices = [Index(value = ["nama_akun"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_user") val idUser: Int = 0,
    @ColumnInfo(name = "nama_akun") val namaAkun: String,
    @ColumnInfo(name = "kata_sandi") val kataSandi: String,
    @ColumnInfo(name = "nama_lengkap") val namaLengkap: String,
    @ColumnInfo(name = "role") val role: String = "petugas",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
