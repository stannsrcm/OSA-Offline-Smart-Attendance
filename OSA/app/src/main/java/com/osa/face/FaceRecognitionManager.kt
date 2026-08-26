package com.osa.face

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class FaceRecognitionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val faceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
        FaceDetection.getClient(options)
    }

    suspend fun detectFace(bitmap: Bitmap): Result<FaceDetectionResult> = withContext(Dispatchers.IO) {
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val faces = faceDetector.process(image).await()

            when {
                faces.isEmpty() -> Result.failure(Exception("No face detected. Please look directly at the camera and ensure good lighting."))
                faces.size > 1 -> Result.failure(Exception("Multiple faces detected. Please ensure only one person is visible."))
                else -> Result.success(FaceDetectionResult(faces[0], bitmap))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Face detection failed: ${e.message}"))
        }
    }

    fun extractEmbedding(face: Face, bitmap: Bitmap): FloatArray {
        val landmarks = face.allLandmarks
        val boundingBox = face.boundingBox

        val features = mutableListOf<Float>()

        val faceWidth = boundingBox.width().toFloat()
        val faceHeight = boundingBox.height().toFloat()
        val faceCenterX = boundingBox.centerX().toFloat()
        val faceCenterY = boundingBox.centerY().toFloat()

        features.add(faceWidth / bitmap.width)
        features.add(faceHeight / bitmap.height)
        features.add((faceWidth / faceHeight))

        val landmarkPositions = mutableMapOf<Int, Pair<Float, Float>>()
        for (landmark in landmarks) {
            landmarkPositions[landmark.landmarkType] = Pair(
                (landmark.position.x - faceCenterX) / faceWidth,
                (landmark.position.y - faceCenterY) / faceHeight
            )
        }

        val leftEye = landmarkPositions[FaceLandmark.LEFT_EYE]
        val rightEye = landmarkPositions[FaceLandmark.RIGHT_EYE]
        val noseBase = landmarkPositions[FaceLandmark.NOSE_BASE]
        val leftMouth = landmarkPositions[FaceLandmark.MOUTH_LEFT]
        val rightMouth = landmarkPositions[FaceLandmark.MOUTH_RIGHT]
        val leftEar = landmarkPositions[FaceLandmark.LEFT_EAR]
        val rightEar = landmarkPositions[FaceLandmark.RIGHT_EAR]
        val leftCheek = landmarkPositions[FaceLandmark.LEFT_CHEEK]
        val rightCheek = landmarkPositions[FaceLandmark.RIGHT_CHEEK]

        fun addDistance(p1: Pair<Float, Float>?, p2: Pair<Float, Float>?) {
            if (p1 != null && p2 != null) {
                val dx = p1.first - p2.first
                val dy = p1.second - p2.second
                features.add(sqrt(dx * dx + dy * dy))
            } else {
                features.add(0f)
            }
        }

        addDistance(leftEye, rightEye)
        addDistance(leftEye, noseBase)
        addDistance(rightEye, noseBase)
        addDistance(leftEye, leftMouth)
        addDistance(rightEye, rightMouth)
        addDistance(noseBase, leftMouth)
        addDistance(noseBase, rightMouth)
        addDistance(leftMouth, rightMouth)
        addDistance(leftEar, rightEar)
        addDistance(leftCheek, rightCheek)
        addDistance(leftEye, leftEar)
        addDistance(rightEye, rightEar)

        features.add(face.headEulerAngleX / 90f)
        features.add(face.headEulerAngleY / 90f)
        features.add(face.headEulerAngleZ / 90f)

        features.add(face.leftEyeOpenProbability?.let { if (it < 0) 0.5f else it } ?: 0.5f)
        features.add(face.rightEyeOpenProbability?.let { if (it < 0) 0.5f else it } ?: 0.5f)
        features.add(face.smilingProbability?.let { if (it < 0) 0.5f else it } ?: 0.5f)

        return normalize(features.toFloatArray())
    }

    private fun normalize(vector: FloatArray): FloatArray {
        val mean = vector.average().toFloat()
        val std = sqrt(vector.map { (it - mean) * (it - mean) }.average().toFloat())
        return if (std > 0) vector.map { (it - mean) / std }.toFloatArray() else vector
    }

    fun compareTemplates(template1: FloatArray, template2: FloatArray): Float {
        if (template1.size != template2.size) return Float.MAX_VALUE
        var sum = 0f
        for (i in template1.indices) {
            val diff = template1[i] - template2[i]
            sum += diff * diff
        }
        return sqrt(sum)
    }

    fun serializeTemplate(template: FloatArray): ByteArray {
        val buffer = ByteBuffer.allocate(template.size * 4)
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        for (value in template) {
            buffer.putFloat(value)
        }
        return buffer.array()
    }

    fun deserializeTemplate(bytes: ByteArray): FloatArray {
        val buffer = ByteBuffer.wrap(bytes)
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        val floats = mutableListOf<Float>()
        while (buffer.hasRemaining()) {
            floats.add(buffer.float)
        }
        return floats.toFloatArray()
    }

    data class FaceDetectionResult(
        val face: Face,
        val bitmap: Bitmap
    )
}
