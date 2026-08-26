package com.osa.data.repository

import com.osa.data.db.AdminDao
import com.osa.data.entity.Admin
import com.osa.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepository @Inject constructor(
    private val adminDao: AdminDao,
    private val passwordHasher: PasswordHasher
) {
    fun getAdmin(): Flow<Admin?> = adminDao.getAdmin()

    suspend fun getAdminCount(): Int = adminDao.getAdminCount()

    suspend fun createAdmin(username: String, password: String): Result<Long> {
        return try {
            if (username.isBlank() || password.length < 6) {
                return Result.failure(Exception("Username required, password must be at least 6 characters"))
            }
            val salt = passwordHasher.generateSalt()
            val hash = passwordHasher.hash(password, salt)
            val admin = Admin(username = username, passwordHash = hash, salt = salt)
            val id = adminDao.insert(admin)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyPassword(password: String): Boolean {
        val admin = adminDao.getAdminSync() ?: return false
        return passwordHasher.verify(password, admin.passwordHash, admin.salt)
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        val admin = adminDao.getAdminSync() ?: return Result.failure(Exception("Admin not found"))
        if (!passwordHasher.verify(currentPassword, admin.passwordHash, admin.salt)) {
            return Result.failure(Exception("Current password is incorrect"))
        }
        if (newPassword.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters"))
        }
        val newSalt = passwordHasher.generateSalt()
        val newHash = passwordHasher.hash(newPassword, newSalt)
        val updated = admin.copy(passwordHash = newHash, salt = newSalt, updatedAt = System.currentTimeMillis())
        adminDao.update(updated)
        return Result.success(Unit)
    }

    suspend fun resetPassword(newPassword: String, recoveryKey: String, storedRecoveryKey: String): Result<Unit> {
        if (recoveryKey != storedRecoveryKey) {
            return Result.failure(Exception("Invalid recovery key"))
        }
        val admin = adminDao.getAdminSync() ?: return Result.failure(Exception("Admin not found"))
        val newSalt = passwordHasher.generateSalt()
        val newHash = passwordHasher.hash(newPassword, newSalt)
        val updated = admin.copy(passwordHash = newHash, salt = newSalt, updatedAt = System.currentTimeMillis())
        adminDao.update(updated)
        return Result.success(Unit)
    }
}
