package com.osa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyName: String = "My Company",
    val companyAddress: String = "",
    val autoLockMinutes: Int = 10,
    val cooldownMinutes: Int = 5,
    val dailySummaryTimeHour: Int = 18,
    val dailySummaryTimeMinute: Int = 0,
    val missingCheckoutTimeHour: Int = 20,
    val missingCheckoutTimeMinute: Int = 0,
    val notifyCheckIn: Boolean = true,
    val notifyCheckOut: Boolean = true,
    val notifyLate: Boolean = true,
    val notifyMissing: Boolean = true,
    val notifyDailySummary: Boolean = true,
    val notifyMonthly: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)
