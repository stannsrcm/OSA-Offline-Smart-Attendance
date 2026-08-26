package com.osa.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(
            entity = Employee::class,
            parentColumns = ["id"],
            childColumns = ["employeeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["employeeId", "date"], unique = true)]
)
data class Attendance(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: Long,
    val date: Long,
    val checkIn: Long? = null,
    val checkOut: Long? = null,
    val status: String = STATUS_PRESENT,
    val method: String = METHOD_AUTO,
    val reason: String = "",
    val workingHours: Long = 0,
    val isManual: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PRESENT = "Present"
        const val STATUS_ABSENT = "Absent"
        const val STATUS_LATE = "Late"
        const val STATUS_NOT_CHECKED_IN = "Not Checked In"
        const val METHOD_AUTO = "Auto"
        const val METHOD_MANUAL = "Manual"
    }
}
