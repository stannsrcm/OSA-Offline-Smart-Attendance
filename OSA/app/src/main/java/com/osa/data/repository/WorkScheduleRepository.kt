package com.osa.data.repository

import com.osa.data.db.WorkScheduleDao
import com.osa.data.entity.WorkSchedule
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkScheduleRepository @Inject constructor(
    private val workScheduleDao: WorkScheduleDao
) {
    fun getSchedule(): Flow<WorkSchedule?> = workScheduleDao.getSchedule()
    suspend fun getScheduleSync(): WorkSchedule? = workScheduleDao.getScheduleSync()

    suspend fun saveSchedule(schedule: WorkSchedule): Result<Long> {
        return try {
            val existing = workScheduleDao.getScheduleSync()
            if (existing != null) {
                workScheduleDao.update(schedule.copy(id = existing.id))
                Result.success(existing.id)
            } else {
                val id = workScheduleDao.insert(schedule)
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
