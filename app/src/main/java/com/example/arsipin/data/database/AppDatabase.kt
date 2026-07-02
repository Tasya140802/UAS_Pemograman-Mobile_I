package com.example.arsipin.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.arsipin.data.dao.SuratKeluarDao
import com.example.arsipin.data.dao.SuratMasukDao
import com.example.arsipin.data.dao.UserDao
import com.example.arsipin.data.entity.SuratKeluar
import com.example.arsipin.data.entity.SuratMasuk
import com.example.arsipin.data.entity.User

@Database(
    entities = [User::class, SuratMasuk::class, SuratKeluar::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun suratMasukDao(): SuratMasukDao
    abstract fun suratKeluarDao(): SuratKeluarDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arsipin_db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL(
                            "INSERT INTO tbl_user (nama_akun, kata_sandi, nama_lengkap, role, created_at) " +
                            "VALUES ('Tasya Nur Agustina', '12345', 'Tasya Nur Agustina', 'petugas', ${System.currentTimeMillis()})"
                        )
                    }
                }).build().also { INSTANCE = it }
            }
        }
    }
}
