package com.example.arsipin.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tbl_surat_keluar",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id_user"],
            childColumns = ["id_user"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("id_user")]
)
data class SuratKeluar(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_surat_keluar") val idSuratKeluar: Int = 0,
    @ColumnInfo(name = "nomor_urut") val nomorUrut: Int,
    @ColumnInfo(name = "tanggal_surat") val tanggalSurat: String,
    @ColumnInfo(name = "asal_surat") val asalSurat: String,
    @ColumnInfo(name = "isi_surat") val isiSurat: String,
    @ColumnInfo(name = "nomor_surat") val nomorSurat: String,
    @ColumnInfo(name = "tujuan_surat") val tujuanSurat: String,
    @ColumnInfo(name = "id_user") val idUser: Int,
    @ColumnInfo(name = "path_file") val pathFile: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long? = null
)
