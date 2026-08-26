package com.osa.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.AppSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {
    @Insert
    suspend fun insert(settings: AppSettings): Long

    @Update
    suspend fun update(settings: AppSettings)

    @Query("SELECT * FROM app_settings LIMIT 1")
    fun getSettings(): Flow<AppSettings?>

    @Query("SELECT * FROM app_settings LIMIT 1")
    suspend fun getSettingsSync(): AppSettings?
}
