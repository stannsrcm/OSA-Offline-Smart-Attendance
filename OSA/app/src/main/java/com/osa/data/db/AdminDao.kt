package com.osa.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.Admin
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminDao {
    @Insert
    suspend fun insert(admin: Admin): Long

    @Update
    suspend fun update(admin: Admin)

    @Query("SELECT * FROM admins LIMIT 1")
    fun getAdmin(): Flow<Admin?>

    @Query("SELECT * FROM admins LIMIT 1")
    suspend fun getAdminSync(): Admin?

    @Query("SELECT COUNT(*) FROM admins")
    suspend fun getAdminCount(): Int

    @Query("DELETE FROM admins")
    suspend fun deleteAll()
}
