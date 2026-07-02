package com.example.arsipin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.arsipin.data.database.AppDatabase

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    val countSuratMasuk: LiveData<Int>
    val countSuratKeluar: LiveData<Int>

    init {
        val db = AppDatabase.getInstance(application)
        countSuratMasuk = db.suratMasukDao().getCount()
        countSuratKeluar = db.suratKeluarDao().getCount()
    }
}
