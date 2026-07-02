package com.example.arsipin.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tbl_surat_masuk",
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
data class SuratMasuk(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_surat_masuk") val idSuratMasuk: Int = 0,
    @ColumnInfo(name = "kode_surat") val kodeSurat: String,
    @ColumnInfo(name = "tanggal_input") val tanggalInput: String,
    @ColumnInfo(name = "tanggal_surat") val tanggalSurat: String,
    @ColumnInfo(name = "nomor_surat") val nomorSurat: String,
    @ColumnInfo(name = "pengirim") val pengirim: String,
    @ColumnInfo(name = "perihal") val perihal: String,
    @ColumnInfo(name = "ditujukan") val ditujukan: String,
    @ColumnInfo(name = "path_file") val pathFile: String? = null,
    @ColumnInfo(name = "id_user") val idUser: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long? = null
)
