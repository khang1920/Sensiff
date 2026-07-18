package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SettingsDao
import com.example.data.SettingsEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val settingsDao: SettingsDao) : ViewModel() {

    val settings: StateFlow<SettingsEntity> = settingsDao.getSettings()
        .map { it ?: SettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    fun toggleSmoothness(enabled: Boolean) {
        viewModelScope.launch {
            settingsDao.updateSettings(settings.value.copy(isSmoothEnabled = enabled))
        }
    }

    fun updateSensitivity(sensitivity: Float) {
        viewModelScope.launch {
            settingsDao.updateSettings(settings.value.copy(sensitivity = sensitivity))
        }
    }
}

class MainViewModelFactory(private val settingsDao: SettingsDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(settingsDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
