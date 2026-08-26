package com.osa.data.repository

import com.osa.data.db.NotificationDao
import com.osa.data.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    fun getAll(): Flow<List<NotificationEntity>> = notificationDao.getAll()
    fun getUnread(): Flow<List<NotificationEntity>> = notificationDao.getUnread()
    fun getUnreadCount(): Flow<Int> = notificationDao.getUnreadCount()

    suspend fun saveNotification(title: String, message: String, type: String): Result<Long> {
        return try {
            val notification = NotificationEntity(title = title, message = message, type = type)
            val id = notificationDao.insert(notification)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAsRead(id: Long) = notificationDao.markAsRead(id)
    suspend fun markAllAsRead() = notificationDao.markAllAsRead()
    suspend fun deleteAll() = notificationDao.deleteAll()
    suspend fun deleteById(id: Long) = notificationDao.deleteById(id)
}
