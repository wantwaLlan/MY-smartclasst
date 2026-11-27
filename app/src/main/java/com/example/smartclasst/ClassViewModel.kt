package com.example.smartclasst

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClassViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.classDao()

    val allClasses: StateFlow<List<ClassEntry>> = dao.getAllClasses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addClass(classEntry: ClassEntry) {
        viewModelScope.launch {
            dao.insertClass(classEntry)
        }
    }

    fun deleteClass(classEntry: ClassEntry) {
        viewModelScope.launch {
            dao.deleteClass(classEntry)
        }
    }
}
