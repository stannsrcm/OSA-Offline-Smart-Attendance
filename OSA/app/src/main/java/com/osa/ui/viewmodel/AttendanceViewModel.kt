package com.osa.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osa.data.entity.Attendance
import com.osa.data.entity.Employee
import com.osa.data.repository.AttendanceRepository
import com.osa.data.repository.EmployeeRepository
import com.osa.data.repository.FaceRecognitionRepository
import com.osa.data.repository.WorkScheduleRepository
import com.osa.face.FaceRecognitionManager
import com.osa.notification.NotificationManager
import com.osa.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val employeeRepository: EmployeeRepository,
    private val faceRecognitionRepository: FaceRecognitionRepository,
    private val faceRecognitionManager: FaceRecognitionManager,
    private val workScheduleRepository: WorkScheduleRepository,
    private val notificationManager: NotificationManager
) : ViewModel() {

    private val _recognitionState = MutableStateFlow<RecognitionState>(RecognitionState.Idle)
    val recognitionState: StateFlow<RecognitionState> = _recognitionState

    private val _todayAttendance = MutableStateFlow<List<Pair<Employee, Attendance>>>(emptyList())
    val todayAttendance: StateFlow<List<Pair<Employee, Attendance>>> = _todayAttendance

    private val _history = MutableStateFlow<List<Pair<Employee, Attendance>>>(emptyList())
    val history: StateFlow<List<Pair<Employee, Attendance>>> = _history

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadTodayAttendance() }

    fun loadTodayAttendance() {
        viewModelScope.launch {
            val today = DateUtils.getTodayStart()
            val employees = mutableListOf<Employee>()
            employeeRepository.getAllActive().collect { employees.addAll(it) }
            val attendance = mutableListOf<Attendance>()
            attendanceRepository.getByDate(today).collect { attendance.addAll(it) }
            val empMap = employees.associateBy { it.id }
            _todayAttendance.value = attendance.mapNotNull { att ->
                empMap[att.employeeId]?.let { emp -> Pair(emp, att) }
            }
        }
    }

    fun recognizeFace(bitmap: Bitmap) {
        viewModelScope.launch {
            _recognitionState.value = RecognitionState.Processing
            val detection = faceRecognitionManager.detectFace(bitmap)
            detection.onSuccess { result ->
                val embedding = faceRecognitionManager.extractEmbedding(result.face, result.bitmap)
                when (val matchResult = faceRecognitionRepository.recognizeFace(embedding)) {
                    is FaceRecognitionRepository.RecognitionResult.Match -> {
                        val employee = employeeRepository.getById(matchResult.employeeId)
                        if (employee != null) {
                            processAttendance(employee)
                        } else {
                            _recognitionState.value = RecognitionState.Error("Employee not found")
                        }
                    }
                    is FaceRecognitionRepository.RecognitionResult.NoMatch -> {
                        _recognitionState.value = RecognitionState.NotRecognized
                    }
                }
            }.onFailure {
                _recognitionState.value = RecognitionState.Error(it.message ?: "Detection failed")
            }
        }
    }

    private suspend fun processAttendance(employee: Employee) {
        val schedule = workScheduleRepository.getScheduleSync()
        val timestamp = System.currentTimeMillis()
        val existing = attendanceRepository.getTodayAttendance(employee.id)

        if (existing == null || existing.checkIn == null) {
            val isLate = schedule?.let {
                DateUtils.isLate(timestamp, it.startTimeHour, it.startTimeMinute, it.gracePeriodMinutes)
            } ?: false
            val status = if (isLate) Attendance.STATUS_LATE else Attendance.STATUS_PRESENT
            val result = attendanceRepository.checkIn(employee.id, timestamp)
            result.onSuccess { attendance ->
                attendanceRepository.updateAttendanceStatus(attendance.id, status)
                notificationManager.showCheckInNotification(employee.fullName, DateUtils.formatDisplayTime(timestamp))
                if (isLate) notificationManager.showLateNotification(employee.fullName, DateUtils.formatDisplayTime(timestamp))
                _recognitionState.value = RecognitionState.CheckedIn(employee.fullName, DateUtils.formatDisplayTime(timestamp))
                loadTodayAttendance()
            }.onFailure {
                _recognitionState.value = RecognitionState.Error(it.message ?: "Check-in failed")
            }
        } else if (existing.checkOut == null) {
            val result = attendanceRepository.checkOut(employee.id, timestamp)
            result.onSuccess {
                notificationManager.showCheckOutNotification(employee.fullName, DateUtils.formatDisplayTime(timestamp))
                _recognitionState.value = RecognitionState.CheckedOut(employee.fullName, DateUtils.formatDisplayTime(timestamp))
                loadTodayAttendance()
            }.onFailure {
                _recognitionState.value = RecognitionState.Error(it.message ?: "Check-out failed")
            }
        } else {
            _recognitionState.value = RecognitionState.Error("Already completed attendance for today")
        }
    }

    fun addManualAttendance(employeeId: Long, date: Long, time: Long, isCheckIn: Boolean, reason: String) {
        viewModelScope.launch {
            _isLoading.value = true
            attendanceRepository.addManualAttendance(employeeId, date, time, isCheckIn, reason)
            loadTodayAttendance()
            _isLoading.value = false
        }
    }

    fun loadHistory(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            val employees = mutableListOf<Employee>()
            employeeRepository.getAll().collect { employees.addAll(it) }
            val attendance = mutableListOf<Attendance>()
            attendanceRepository.getByDateRange(startDate, endDate).collect { attendance.addAll(it) }
            val empMap = employees.associateBy { it.id }
            _history.value = attendance.mapNotNull { att ->
                empMap[att.employeeId]?.let { emp -> Pair(emp, att) }
            }
        }
    }

    fun resetRecognition() { _recognitionState.value = RecognitionState.Idle }

    sealed class RecognitionState {
        object Idle : RecognitionState()
        object Processing : RecognitionState()
        data class CheckedIn(val name: String, val time: String) : RecognitionState()
        data class CheckedOut(val name: String, val time: String) : RecognitionState()
        object NotRecognized : RecognitionState()
        data class Error(val message: String) : RecognitionState()
    }
}
