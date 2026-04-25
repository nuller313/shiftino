package com.nuller.shiftino.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuller.shiftino.data.attendance.Settings
import com.nuller.shiftino.data.attendance.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
)

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            settingsRepository.ensureDefaultSettings()
            _uiState.value = SettingsUiState(
                isLoading = false
            )
        }
    }

    fun saveSettings(workDays: List<Int>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val existingSettings = settingsRepository.getSettings()
            if (existingSettings != null) {
                settingsRepository.update(existingSettings.copy(workDays = settingsRepository.formatWorkDays(workDays)))
            } else {
                val settings = Settings(
                    id = 1,
                    dailyWorkingHours = 8,
                    workDays = settingsRepository.formatWorkDays(workDays)
                )
                settingsRepository.insert(settings)
            }
            _uiState.value = _uiState.value.copy(
                isLoading = false, 
                isSaved = true
            )
        }
    }

    fun resetSaveState() {
        _uiState.value = _uiState.value.copy(isSaved = false)
    }
}
