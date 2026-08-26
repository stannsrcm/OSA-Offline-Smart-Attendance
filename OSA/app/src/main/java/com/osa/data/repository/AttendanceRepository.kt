package com.osa.data.repository

import com.osa.data.db.AttendanceDao
import com.osa.data.db.AttendanceSessionDao
import com.osa.data.entity.Attendance
import com.osa.data.entity.AttendanceSession
import com.osa.utils.DateUtils
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepository @Inject constructor(
    private val attendanceDao: AttendanceDao,
    private val attendanceSessionDao: AttendanceSessionDao
) {
    fun getByDate(date: Long): Flow<List<Attendance>> = attendanceDao.getByDate(date)
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<Attendance>> = attendanceDao.getByDateRange(startDate, endDate)
    fun getByEmployee(employeeId: Long): Flow<List<Attendance>> = attendanceDao.getByEmployee(employeeId)
    fun getByEmployeeAndDateRange(employeeId: Long, startDate: Long, endDate: Long): Flow<List<Attendance>> =
        attendanceDao.getByEmployeeAndDateRange(employeeId, startDate, endDate)
    fun getAll(): Flow<List<Attendance>> = attendanceDao.getAll()
    fun getManualAttendance(): Flow<List<Attendance>> = attendanceDao.getManualAttendance()

    suspend fun getTodayAttendance(employeeId: Long): Attendance? {
        val today = DateUtils.getStartOfDay(System.currentTimeMillis())
        return attendanceDao.getTodayAttendance(employeeId, today)
    }

    suspend fun getPresentCount(date: Long): Int = attendanceDao.getPresentCount(date)
    suspend fun getAbsentCount(date: Long): Int = attendanceDao.getAbsentCount(date)
    suspend fun getLateCount(date: Long): Int = attendanceDao.getLateCount(date)
    suspend fun getMissingCheckoutCount(date: Long): Int = attendanceDao.getMissingCheckoutCount(date)

    suspend fun checkIn(employeeId: Long, timestamp: Long, isManual: Boolean = false, reason: String = ""): Result<Attendance> {
        return try {
            val today = DateUtils.getStartOfDay(timestamp)
            val existing = attendanceDao.getTodayAttendance(employeeId, today)

            if (existing != null && existing.checkIn != null) {
                return Result.failure(Exception("Already checked in today"))
            }

            val attendance = if (existing != null) {
                existing.copy(
                    checkIn = timestamp,
                    isManual = isManual || existing.isManual,
                    reason = if (reason.isNotBlank()) reason else existing.reason
                )
            } else {
                Attendance(
                    employeeId = employeeId,
                    date = today,
                    checkIn = timestamp,
                    isManual = isManual,
                    reason = reason
                )
            }

            val attendanceId = if (existing != null) {
                attendanceDao.update(attendance)
                existing.id
            } else {
                attendanceDao.insert(attendance)
            }

            val session = AttendanceSession(
                attendanceId = attendanceId,
                checkIn = timestamp
            )
            attendanceSessionDao.insert(session)

            Result.success(attendance.copy(id = attendanceId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkOut(employeeId: Long, timestamp: Long): Result<Attendance> {
        return try {
            val today = DateUtils.getStartOfDay(timestamp)
            val attendance = attendanceDao.getTodayAttendance(employeeId, today)
                ?: return Result.failure(Exception("No check-in found for today"))

            if (attendance.checkOut != null) {
                return Result.failure(Exception("Already checked out today"))
            }

            val openSession = attendanceSessionDao.getOpenSession(attendance.id)
                ?: return Result.failure(Exception("No open session found"))

            val sessionHours = timestamp - openSession.checkIn
            val updatedSession = openSession.copy(
                checkOut = timestamp,
                sessionHours = sessionHours
            )
            attendanceSessionDao.update(updatedSession)

            val totalHours = attendanceSessionDao.getTotalSessionHours(attendance.id) ?: sessionHours

            val updatedAttendance = attendance.copy(
                checkOut = timestamp,
                workingHours = totalHours
            )
            attendanceDao.update(updatedAttendance)

            Result.success(updatedAttendance)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAttendanceStatus(attendanceId: Long, status: String) {
        val attendance = attendanceDao.getByDate(System.currentTimeMillis()).let { flow ->
            var result: Attendance? = null
            flow.collect { list ->
                result = list.find { it.id == attendanceId }
            }
            result
        }
        attendance?.let {
            attendanceDao.update(it.copy(status = status))
        }
    }

    suspend fun markAbsent(employeeId: Long, date: Long): Result<Unit> {
        return try {
            val existing = attendanceDao.getTodayAttendance(employeeId, date)
            if (existing == null) {
                val attendance = Attendance(
                    employeeId = employeeId,
                    date = date,
                    status = Attendance.STATUS_ABSENT
                )
                attendanceDao.insert(attendance)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addManualAttendance(
        employeeId: Long,
        date: Long,
        time: Long,
        isCheckIn: Boolean,
        reason: String
    ): Result<Attendance> {
        return try {
            if (isCheckIn) {
                checkIn(employeeId, time, isManual = true, reason = reason)
            } else {
                checkOut(employeeId, time)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteByEmployeeId(employeeId: Long) {
        attendanceDao.deleteByEmployeeId(employeeId)
    }
}
