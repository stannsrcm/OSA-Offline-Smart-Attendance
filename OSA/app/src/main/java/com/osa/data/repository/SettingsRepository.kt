package com.osa.data.repository

import com.osa.data.db.AppSettingsDao
import com.osa.data.entity.AppSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val appSettingsDao: AppSettingsDao
) {
    fun getSettings(): Flow<AppSettings?> = appSettingsDao.getSettings()
    suspend fun getSettingsSync(): AppSettings? = appSettingsDao.getSettingsSync()

    suspend fun saveSettings(settings: AppSettings): Result<Long> {
        return try {
            val existing = appSettingsDao.getSettingsSync()
            if (existing != null) {
                appSettingsDao.update(settings.copy(id = existing.id))
                Result.success(existing.id)
            } else {
                val id = appSettingsDao.insert(settings)
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
