package com.vkr.diary
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vkr.diary.data.AppDatabase
import com.vkr.diary.data.HealthRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).healthRecordDao()
    val allRecords: Flow<List<HealthRecord>> = dao.getAllRecords()
    fun addRecord(record: HealthRecord) {
        viewModelScope.launch {
            dao.insert(record)
        }
    }
    fun deleteRecord(record: HealthRecord) {
        viewModelScope.launch {
            dao.delete(record)
        }
    }
    fun updateRecord(record: HealthRecord) {
        viewModelScope.launch {
            dao.update(record)
        }
    }
}