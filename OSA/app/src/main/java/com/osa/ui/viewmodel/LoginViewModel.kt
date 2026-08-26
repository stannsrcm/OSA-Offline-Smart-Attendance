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
class LoginViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val securityManager: SecurityManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    private val _adminExists = MutableStateFlow(false)
    val adminExists: StateFlow<Boolean> = _adminExists

    init {
        viewModelScope.launch {
            _adminExists.value = adminRepository.getAdminCount() > 0
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            val admin = adminRepository.getAdminSync()
            if (admin == null) {
                _uiState.value = LoginUiState.Error("No admin account found")
                return@launch
            }
            if (admin.username != username) {
                _uiState.value = LoginUiState.Error("Invalid username or password")
                return@launch
            }
            val valid = adminRepository.verifyPassword(password)
            if (valid) {
                securityManager.updateLastActiveTime()
                _uiState.value = LoginUiState.Success
            } else {
                _uiState.value = LoginUiState.Error("Invalid username or password")
            }
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }

    sealed class LoginUiState {
        object Idle : LoginUiState()
        object Loading : LoginUiState()
        object Success : LoginUiState()
        data class Error(val message: String) : LoginUiState()
    }
}
