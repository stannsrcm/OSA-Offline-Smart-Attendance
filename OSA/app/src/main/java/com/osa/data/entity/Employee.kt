package com.osa.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "employees",
    indices = [Index(value = ["employeeId"], unique = true)]
)
data class Employee(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: String,
    val fullName: String,
    val phoneNumber: String = "",
    val department: String = "",
    val designation: String = "",
    val joiningDate: Long = System.currentTimeMillis(),
    val status: String = "Active",
    val photoPath: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_ACTIVE = "Active"
        const val STATUS_INACTIVE = "Inactive"
    }
}
