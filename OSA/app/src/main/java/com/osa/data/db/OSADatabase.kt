package com.osa.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.osa.data.entity.Admin
import com.osa.data.entity.AppSettings
import com.osa.data.entity.Attendance
import com.osa.data.entity.AttendanceSession
import com.osa.data.entity.Employee
import com.osa.data.entity.FaceData
import com.osa.data.entity.NotificationEntity
import com.osa.data.entity.WorkSchedule

@Database(
    entities = [
        Admin::class,
        Employee::class,
        FaceData::class,
        Attendance::class,
        AttendanceSession::class,
        NotificationEntity::class,
        WorkSchedule::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = true
)
abstract class OSADatabase : RoomDatabase() {
    abstract fun adminDao(): AdminDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun faceDataDao(): FaceDataDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun attendanceSessionDao(): AttendanceSessionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun workScheduleDao(): WorkScheduleDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: OSADatabase? = null

        fun getDatabase(context: Context): OSADatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OSADatabase::class.java,
                    "osa_database"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
