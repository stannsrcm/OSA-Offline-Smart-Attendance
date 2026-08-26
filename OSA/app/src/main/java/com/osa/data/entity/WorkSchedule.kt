package com.osa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "work_schedule")
data class WorkSchedule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTimeHour: Int = 9,
    val startTimeMinute: Int = 0,
    val endTimeHour: Int = 18,
    val endTimeMinute: Int = 0,
    val gracePeriodMinutes: Int = 15,
    val breakDurationMinutes: Int = 60,
    val minWorkingHours: Int = 8,
    val overtimeThresholdMinutes: Int = 480,
    val workingDays: String = "1,2,3,4,5",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getWorkingDaysList(): List<Int> {
        return workingDays.split(",").map { it.toInt() }
    }

    fun isWorkingDay(dayOfWeek: Int): Boolean {
        return dayOfWeek in getWorkingDaysList()
    }
}
