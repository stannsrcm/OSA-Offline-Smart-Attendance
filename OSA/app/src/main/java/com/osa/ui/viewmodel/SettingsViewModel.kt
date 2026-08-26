package com.osa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osa.data.entity.AppSettings
import com.osa.data.entity.WorkSchedule
import com.osa.data.repository.AdminRepository
import com.osa.data.repository.SettingsRepository
import com.osa.data.repository.WorkScheduleRepository
import com.osa.security.SecurityManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val workScheduleRepository: WorkScheduleRepository,
    private val adminRepository: AdminRepository,
    private val securityManager: SecurityManager
) : ViewModel() {

    private val _settings = MutableStateFlow<AppSettings?>(null)
    val settings: StateFlow<AppSettings?> = _settings

    private val _schedule = MutableStateFlow<WorkSchedule?>(null)
    val schedule: StateFlow<WorkSchedule?> = _schedule

    private val _recoveryKey = MutableStateFlow<String?>(null)
    val recoveryKey: StateFlow<String?> = _recoveryKey

    private val _passwordResult = MutableStateFlow<String?>(null)
    val passwordResult: StateFlow<String?> = _passwordResult

    init {
        viewModelScope.launch {
            settingsRepository.getSettings().collect { _settings.value = it }
        }
        viewModelScope.launch {
            workScheduleRepository.getSchedule().collect { _schedule.value = it }
        }
        _recoveryKey.value = securityManager.getRecoveryKey()
    }

    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch { settingsRepository.saveSettings(settings) }
    }

    fun saveSchedule(schedule: WorkSchedule) {
        viewModelScope.launch { workScheduleRepository.saveSchedule(schedule) }
    }

    fun changePassword(current: String, new: String) {
        viewModelScope.launch {
            val result = adminRepository.changePassword(current, new)
            _passwordResult.value = result.fold(
                onSuccess = { "Password changed successfully" },
                onFailure = { it.message ?: "Failed to change password" }
            )
        }
    }

    fun generateRecoveryKey(): String {
        val key = securityManager.generateRecoveryKey()
        _recoveryKey.value = key
        return key
    }

    fun clearPasswordResult() { _passwordResult.value = null }
}
