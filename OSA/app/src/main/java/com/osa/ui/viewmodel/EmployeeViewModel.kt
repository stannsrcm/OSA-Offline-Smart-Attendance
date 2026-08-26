package com.osa.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osa.data.entity.Employee
import com.osa.data.repository.EmployeeRepository
import com.osa.data.repository.FaceRecognitionRepository
import com.osa.face.FaceRecognitionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class EmployeeViewModel @Inject constructor(
    private val employeeRepository: EmployeeRepository,
    private val faceRecognitionRepository: FaceRecognitionRepository,
    private val faceRecognitionManager: FaceRecognitionManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    val employees: StateFlow<List<Employee>> = _employees

    private val _departments = MutableStateFlow<List<String>>(emptyList())
    val departments: StateFlow<List<String>> = _departments

    private val _uiState = MutableStateFlow<EmployeeUiState>(EmployeeUiState.Idle)
    val uiState: StateFlow<EmployeeUiState> = _uiState

    init {
        viewModelScope.launch {
            employeeRepository.getAll().collect { _employees.value = it }
        }
        viewModelScope.launch {
            employeeRepository.getDepartments().collect { _departments.value = it }
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                employeeRepository.getAll().collect { _employees.value = it }
            } else {
                employeeRepository.search(query).collect { _employees.value = it }
            }
        }
    }

    fun addEmployee(employee: Employee, photoBitmap: Bitmap?, faceBitmap: Bitmap?) {
        viewModelScope.launch {
            _uiState.value = EmployeeUiState.Loading
            val photoPath = photoBitmap?.let { savePhoto(it) } ?: ""
            val empWithPhoto = employee.copy(photoPath = photoPath)
            val result = employeeRepository.addEmployee(empWithPhoto)
            result.onSuccess { id ->
                faceBitmap?.let { bitmap ->
                    val detection = faceRecognitionManager.detectFace(bitmap)
                    detection.onSuccess { result ->
                        val embedding = faceRecognitionManager.extractEmbedding(result.face, result.bitmap)
                        faceRecognitionRepository.registerFace(id, embedding)
                    }
                }
                _uiState.value = EmployeeUiState.Success
            }.onFailure {
                _uiState.value = EmployeeUiState.Error(it.message ?: "Failed to add employee")
            }
        }
    }

    fun updateEmployee(employee: Employee) {
        viewModelScope.launch { employeeRepository.updateEmployee(employee) }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            employeeRepository.deleteEmployee(employee)
            faceRecognitionRepository.deleteByEmployeeId(employee.id)
        }
    }

    fun toggleActive(id: Long, isActive: Boolean) {
        viewModelScope.launch { employeeRepository.toggleActive(id, isActive) }
    }

    private fun savePhoto(bitmap: Bitmap): String {
        val file = File(context.filesDir, "photos/employee_${System.currentTimeMillis()}.jpg")
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return file.absolutePath
    }

    fun resetState() { _uiState.value = EmployeeUiState.Idle }

    sealed class EmployeeUiState {
        object Idle : EmployeeUiState()
        object Loading : EmployeeUiState()
        object Success : EmployeeUiState()
        data class Error(val message: String) : EmployeeUiState()
    }
}
