package com.osa.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.FaceData
import kotlinx.coroutines.flow.Flow

@Dao
interface FaceDataDao {
    @Insert
    suspend fun insert(faceData: FaceData): Long

    @Update
    suspend fun update(faceData: FaceData)

    @Query("SELECT * FROM face_data WHERE employeeId = :employeeId")
    suspend fun getByEmployeeId(employeeId: Long): FaceData?

    @Query("SELECT * FROM face_data WHERE employeeId = :employeeId")
    fun getByEmployeeIdFlow(employeeId: Long): Flow<FaceData?>

    @Query("SELECT * FROM face_data")
    suspend fun getAll(): List<FaceData>

    @Query("DELETE FROM face_data WHERE employeeId = :employeeId")
    suspend fun deleteByEmployeeId(employeeId: Long)
}
