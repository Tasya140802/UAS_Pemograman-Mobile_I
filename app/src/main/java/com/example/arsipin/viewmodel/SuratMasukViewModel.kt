package com.example.arsipin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.arsipin.data.database.AppDatabase
import com.example.arsipin.data.entity.SuratMasuk
import com.example.arsipin.data.repository.SuratMasukRepository
import kotlinx.coroutines.launch

class SuratMasukViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SuratMasukRepository
    val allSuratMasuk: LiveData<List<SuratMasuk>>

    init {
        val dao = AppDatabase.getInstance(application).suratMasukDao()
        repository = SuratMasukRepository(dao)
        allSuratMasuk = repository.allSuratMasuk
    }

    fun insert(suratMasuk: SuratMasuk) = viewModelScope.launch { repository.insert(suratMasuk) }
    fun update(suratMasuk: SuratMasuk) = viewModelScope.launch { repository.update(suratMasuk) }
    fun delete(suratMasuk: SuratMasuk) = viewModelScope.launch { repository.delete(suratMasuk) }
}
