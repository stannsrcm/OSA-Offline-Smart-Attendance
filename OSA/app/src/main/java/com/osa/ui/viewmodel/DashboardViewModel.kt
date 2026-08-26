package com.osa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osa.data.entity.Attendance
import com.osa.data.entity.Employee
import com.osa.data.repository.AttendanceRepository
import com.osa.data.repository.EmployeeRepository
import com.osa.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val employeeRepository: EmployeeRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    data class DashboardStats(
        val totalEmployees: Int = 0,
        val present: Int = 0,
        val absent: Int = 0,
        val late: Int = 0,
        val missingCheckout: Int = 0,
        val totalWorkingHours: String = "0h 00m",
        val todayAttendance: List<Pair<Employee, Attendance>> = emptyList()
    )

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _isLoading.value = true
            val today = DateUtils.getTodayStart()

            val employees = mutableListOf<Employee>()
            employeeRepository.getAllActive().collect { employees.addAll(it) }

            val attendance = mutableListOf<Attendance>()
            attendanceRepository.getByDate(today).collect { attendance.addAll(it) }

            val empMap = employees.associateBy { it.id }
            val presentCount = attendance.count { it.status in listOf(Attendance.STATUS_PRESENT, Attendance.STATUS_LATE) }
            val absentCount = attendance.count { it.status == Attendance.STATUS_ABSENT }
            val lateCount = attendance.count { it.status == Attendance.STATUS_LATE }
            val missingCheckout = attendance.count { it.checkOut == null && it.checkIn != null }
            val totalHours = attendance.sumOf { it.workingHours }

            val todayPairs = attendance.mapNotNull { att ->
                empMap[att.employeeId]?.let { emp -> Pair(emp, att) }
            }

            _stats.value = DashboardStats(
                totalEmployees = employees.size,
                present = presentCount,
                absent = absentCount,
                late = lateCount,
                missingCheckout = missingCheckout,
                totalWorkingHours = DateUtils.formatDuration(totalHours),
                todayAttendance = todayPairs
            )
            _isLoading.value = false
        }
    }
}
