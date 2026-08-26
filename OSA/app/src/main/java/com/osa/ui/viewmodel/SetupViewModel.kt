package com.osa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osa.data.repository.AdminRepository
import com.osa.security.SecurityManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val securityManager: SecurityManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<SetupState>(SetupState.Idle)
    val uiState: StateFlow<SetupState> = _uiState

    val recoveryKey = MutableStateFlow("")

    fun setupAdmin(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = SetupState.Loading
            val result = adminRepository.createAdmin(username, password)
            result.onSuccess {
                val key = securityManager.generateRecoveryKey()
                recoveryKey.value = key
                _uiState.value = SetupState.Success(key)
            }.onFailure {
                _uiState.value = SetupState.Error(it.message ?: "Setup failed")
            }
        }
    }

    sealed class SetupState {
        object Idle : SetupState()
        object Loading : SetupState()
        data class Success(val recoveryKey: String) : SetupState()
        data class Error(val message: String) : SetupState()
    }
}
