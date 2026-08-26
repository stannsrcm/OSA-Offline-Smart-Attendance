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
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val employeeRepository: EmployeeRepository
) : ViewModel() {

    data class EmployeeReport(
        val employee: Employee,
        val totalDays: Int = 0,
        val presentDays: Int = 0,
        val absentDays: Int = 0,
        val lateDays: Int = 0,
        val totalHours: Long = 0,
        val averageHours: String = "0h 00m"
    )

    private val _reports = MutableStateFlow<List<EmployeeReport>>(emptyList())
    val reports: StateFlow<List<EmployeeReport>> = _reports

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun generateMonthlyReport(year: Int, month: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val calendar = Calendar.getInstance().apply { set(year, month - 1, 1) }
            val startDate = DateUtils.getStartOfMonth(calendar.timeInMillis)
            val endDate = DateUtils.getEndOfMonth(calendar.timeInMillis)

            val employees = mutableListOf<Employee>()
            employeeRepository.getAll().collect { employees.addAll(it) }

            val allAttendance = mutableListOf<Attendance>()
            attendanceRepository.getByDateRange(startDate, endDate).collect { allAttendance.addAll(it) }

            val attendanceByEmployee = allAttendance.groupBy { it.employeeId }

            _reports.value = employees.map { emp ->
                val empAttendance = attendanceByEmployee[emp.id] ?: emptyList()
                val present = empAttendance.count { it.status in listOf(Attendance.STATUS_PRESENT, Attendance.STATUS_LATE) }
                val absent = empAttendance.count { it.status == Attendance.STATUS_ABSENT }
                val late = empAttendance.count { it.status == Attendance.STATUS_LATE }
                val totalHours = empAttendance.sumOf { it.workingHours }
                val avgHours = if (present > 0) totalHours / present else 0

                EmployeeReport(
                    employee = emp,
                    totalDays = empAttendance.size,
                    presentDays = present,
                    absentDays = absent,
                    lateDays = late,
                    totalHours = totalHours,
                    averageHours = DateUtils.formatDuration(avgHours)
                )
            }
            _isLoading.value = false
        }
    }
}
