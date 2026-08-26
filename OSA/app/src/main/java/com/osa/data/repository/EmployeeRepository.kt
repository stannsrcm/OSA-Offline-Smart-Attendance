package com.osa.data.repository

import com.osa.data.db.EmployeeDao
import com.osa.data.entity.Employee
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmployeeRepository @Inject constructor(
    private val employeeDao: EmployeeDao
) {
    fun getAllActive(): Flow<List<Employee>> = employeeDao.getAllActive()
    fun getAll(): Flow<List<Employee>> = employeeDao.getAll()
    fun search(query: String): Flow<List<Employee>> = employeeDao.search(query)
    fun getByDepartment(department: String): Flow<List<Employee>> = employeeDao.getByDepartment(department)
    fun getDepartments(): Flow<List<String>> = employeeDao.getDepartments()

    suspend fun getById(id: Long): Employee? = employeeDao.getById(id)
    suspend fun getByEmployeeId(employeeId: String): Employee? = employeeDao.getByEmployeeId(employeeId)
    suspend fun getActiveCount(): Int = employeeDao.getActiveCount()
    suspend fun getTotalCount(): Int = employeeDao.getTotalCount()

    suspend fun addEmployee(employee: Employee): Result<Long> {
        return try {
            if (employee.employeeId.isBlank() || employee.fullName.isBlank()) {
                return Result.failure(Exception("Employee ID and Name are required"))
            }
            val existing = employeeDao.getByEmployeeId(employee.employeeId)
            if (existing != null) {
                return Result.failure(Exception("Employee ID already exists"))
            }
            val id = employeeDao.insert(employee)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEmployee(employee: Employee): Result<Unit> {
        return try {
            employeeDao.update(employee.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEmployee(employee: Employee): Result<Unit> {
        return try {
            employeeDao.delete(employee)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleActive(id: Long, isActive: Boolean) {
        employeeDao.setActiveStatus(id, isActive)
    }
}
