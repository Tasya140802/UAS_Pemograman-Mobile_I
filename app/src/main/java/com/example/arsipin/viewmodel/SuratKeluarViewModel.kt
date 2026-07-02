package com.example.arsipin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.arsipin.data.database.AppDatabase
import com.example.arsipin.data.entity.SuratKeluar
import com.example.arsipin.data.repository.SuratKeluarRepository
import kotlinx.coroutines.launch

class SuratKeluarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SuratKeluarRepository
    val allSuratKeluar: LiveData<List<SuratKeluar>>

    init {
        val dao = AppDatabase.getInstance(application).suratKeluarDao()
        repository = SuratKeluarRepository(dao)
        allSuratKeluar = repository.allSuratKeluar
    }

    fun insert(suratKeluar: SuratKeluar) = viewModelScope.launch { repository.insert(suratKeluar) }
    fun update(suratKeluar: SuratKeluar) = viewModelScope.launch { repository.update(suratKeluar) }
    fun delete(suratKeluar: SuratKeluar) = viewModelScope.launch { repository.delete(suratKeluar) }
}
