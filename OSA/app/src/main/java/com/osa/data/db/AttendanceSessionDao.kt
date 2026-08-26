package com.osa.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.AttendanceSession
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceSessionDao {
    @Insert
    suspend fun insert(session: AttendanceSession): Long

    @Update
    suspend fun update(session: AttendanceSession)

    @Query("SELECT * FROM attendance_sessions WHERE attendanceId = :attendanceId ORDER BY checkIn DESC")
    fun getByAttendanceId(attendanceId: Long): Flow<List<AttendanceSession>>

    @Query("SELECT * FROM attendance_sessions WHERE attendanceId = :attendanceId AND checkOut IS NULL ORDER BY checkIn DESC LIMIT 1")
    suspend fun getOpenSession(attendanceId: Long): AttendanceSession?

    @Query("SELECT SUM(sessionHours) FROM attendance_sessions WHERE attendanceId = :attendanceId")
    suspend fun getTotalSessionHours(attendanceId: Long): Long?
}
