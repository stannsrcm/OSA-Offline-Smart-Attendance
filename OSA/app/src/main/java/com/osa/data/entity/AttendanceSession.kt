package com.osa.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Attendance::class,
            parentColumns = ["id"],
            childColumns = ["attendanceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["attendanceId"])]
)
data class AttendanceSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val attendanceId: Long,
    val checkIn: Long,
    val checkOut: Long? = null,
    val sessionHours: Long = 0
)
