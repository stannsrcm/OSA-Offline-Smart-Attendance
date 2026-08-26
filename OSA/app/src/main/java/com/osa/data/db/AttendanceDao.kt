package com.osa.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.Attendance
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert
    suspend fun insert(attendance: Attendance): Long

    @Update
    suspend fun update(attendance: Attendance)

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date = :date LIMIT 1")
    suspend fun getByEmployeeAndDate(employeeId: Long, date: Long): Attendance?

    @Query("SELECT * FROM attendance WHERE date = :date ORDER BY checkIn DESC")
    fun getByDate(date: Long): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getByEmployeeAndDateRange(employeeId: Long, startDate: Long, endDate: Long): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, checkIn DESC")
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId ORDER BY date DESC")
    fun getByEmployee(employeeId: Long): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance ORDER BY date DESC, checkIn DESC")
    fun getAll(): Flow<List<Attendance>>

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date AND status IN ('Present', 'Late')")
    suspend fun getPresentCount(date: Long): Int

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date AND status = 'Absent'")
    suspend fun getAbsentCount(date: Long): Int

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date AND status = 'Late'")
    suspend fun getLateCount(date: Long): Int

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date AND checkOut IS NULL AND checkIn IS NOT NULL")
    suspend fun getMissingCheckoutCount(date: Long): Int

    @Query("SELECT * FROM attendance WHERE date = :date AND employeeId = :employeeId LIMIT 1")
    suspend fun getTodayAttendance(employeeId: Long, date: Long): Attendance?

    @Query("SELECT * FROM attendance WHERE isManual = 1 ORDER BY date DESC")
    fun getManualAttendance(): Flow<List<Attendance>>

    @Query("DELETE FROM attendance WHERE employeeId = :employeeId")
    suspend fun deleteByEmployeeId(employeeId: Long)
}
