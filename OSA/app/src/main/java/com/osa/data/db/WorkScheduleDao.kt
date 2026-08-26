package com.osa.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.WorkSchedule
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkScheduleDao {
    @Insert
    suspend fun insert(schedule: WorkSchedule): Long

    @Update
    suspend fun update(schedule: WorkSchedule)

    @Query("SELECT * FROM work_schedule LIMIT 1")
    fun getSchedule(): Flow<WorkSchedule?>

    @Query("SELECT * FROM work_schedule LIMIT 1")
    suspend fun getScheduleSync(): WorkSchedule?
}
