package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.repository.PhoneUnlockRepository
import com.example.model.PairedPc
import com.example.model.UnlockLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = PhoneUnlockRepository(
        application,
        database.pairedPcDao(),
        database.unlockLogDao()
    )

    val pairedPcs: StateFlow<List<PairedPc>> = repository.pairedPcs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<UnlockLog>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startUnlockServer(onUnlockRequested: (pcName: String, username: String, onAuthResult: (Boolean) -> Unit) -> Unit) {
        repository.startServer(onUnlockRequested)
    }

    fun stopUnlockServer() {
        repository.stopServer()
    }

    fun deletePc(pc: PairedPc) {
        viewModelScope.launch {
            database.pairedPcDao().deletePc(pc)
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            database.unlockLogDao().clearLogs()
        }
    }

    fun pairDevice(qrString: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.pairWithPc(qrString)
            result.fold(
                onSuccess = { onSuccess(it) },
                onFailure = { onError(it.message ?: "Unknown error occurred") }
            )
        }
    }
}
