package com.osa.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.osa.data.entity.Employee
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    @Insert
    suspend fun insert(employee: Employee): Long

    @Update
    suspend fun update(employee: Employee)

    @Delete
    suspend fun delete(employee: Employee)

    @Query("SELECT * FROM employees WHERE isActive = 1 ORDER BY fullName ASC")
    fun getAllActive(): Flow<List<Employee>>

    @Query("SELECT * FROM employees ORDER BY fullName ASC")
    fun getAll(): Flow<List<Employee>>

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getById(id: Long): Employee?

    @Query("SELECT * FROM employees WHERE employeeId = :employeeId")
    suspend fun getByEmployeeId(employeeId: String): Employee?

    @Query("SELECT * FROM employees WHERE fullName LIKE '%' || :query || '%' OR employeeId LIKE '%' || :query || '%' ORDER BY fullName ASC")
    fun search(query: String): Flow<List<Employee>>

    @Query("SELECT * FROM employees WHERE department = :department AND isActive = 1 ORDER BY fullName ASC")
    fun getByDepartment(department: String): Flow<List<Employee>>

    @Query("SELECT COUNT(*) FROM employees WHERE isActive = 1")
    suspend fun getActiveCount(): Int

    @Query("SELECT COUNT(*) FROM employees")
    suspend fun getTotalCount(): Int

    @Query("UPDATE employees SET isActive = :isActive WHERE id = :id")
    suspend fun setActiveStatus(id: Long, isActive: Boolean)

    @Query("SELECT DISTINCT department FROM employees WHERE department != '' ORDER BY department ASC")
    fun getDepartments(): Flow<List<String>>
}
