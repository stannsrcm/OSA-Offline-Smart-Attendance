package com.osa.data.repository

import com.osa.data.db.FaceDataDao
import com.osa.data.entity.FaceData
import com.osa.face.FaceRecognitionManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FaceRecognitionRepository @Inject constructor(
    private val faceDataDao: FaceDataDao,
    private val faceRecognitionManager: FaceRecognitionManager
) {
    suspend fun getByEmployeeId(employeeId: Long): FaceData? = faceDataDao.getByEmployeeId(employeeId)
    fun getByEmployeeIdFlow(employeeId: Long): Flow<FaceData?> = faceDataDao.getByEmployeeIdFlow(employeeId)

    suspend fun registerFace(employeeId: Long, faceTemplate: FloatArray): Result<Long> {
        return try {
            val existing = faceDataDao.getByEmployeeId(employeeId)
            val templateBytes = faceRecognitionManager.serializeTemplate(faceTemplate)

            if (existing != null) {
                val updated = existing.copy(
                    faceTemplate = templateBytes,
                    sampleCount = existing.sampleCount + 1
                )
                faceDataDao.update(updated)
                Result.success(existing.id)
            } else {
                val faceData = FaceData(
                    employeeId = employeeId,
                    faceTemplate = templateBytes
                )
                val id = faceDataDao.insert(faceData)
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recognizeFace(faceTemplate: FloatArray): RecognitionResult {
        val allFaces = faceDataDao.getAll()
        if (allFaces.isEmpty()) {
            return RecognitionResult.NoMatch
        }

        var bestMatch: Long? = null
        var bestDistance = Float.MAX_VALUE
        val threshold = 0.75f

        for (face in allFaces) {
            val storedTemplate = faceRecognitionManager.deserializeTemplate(face.faceTemplate)
            val distance = faceRecognitionManager.compareTemplates(faceTemplate, storedTemplate)
            if (distance < bestDistance) {
                bestDistance = distance
                bestMatch = face.employeeId
            }
        }

        return if (bestMatch != null && bestDistance < threshold) {
            RecognitionResult.Match(bestMatch, bestDistance)
        } else {
            RecognitionResult.NoMatch
        }
    }

    suspend fun deleteByEmployeeId(employeeId: Long) {
        faceDataDao.deleteByEmployeeId(employeeId)
    }

    sealed class RecognitionResult {
        data class Match(val employeeId: Long, val confidence: Float) : RecognitionResult()
        object NoMatch : RecognitionResult()
    }
}
