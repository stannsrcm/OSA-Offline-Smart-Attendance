package com.osa.backup

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.osa.data.db.OSADatabase
import com.osa.data.entity.Admin
import com.osa.data.entity.AppSettings
import com.osa.data.entity.Attendance
import com.osa.data.entity.AttendanceSession
import com.osa.data.entity.Employee
import com.osa.data.entity.FaceData
import com.osa.data.entity.NotificationEntity
import com.osa.data.entity.WorkSchedule
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: OSADatabase
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val backupDir by lazy { File(context.getExternalFilesDir(null), "backups").apply { mkdirs() } }

    suspend fun createBackup(password: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val timestamp = System.currentTimeMillis()
            val tempDir = File(context.cacheDir, "backup_$timestamp").apply { mkdirs() }

            val employees = database.employeeDao().getAll().let { flow ->
                var list: List<Employee> = emptyList()
                flow.collect { list = it }
                list
            }
            val faceData = database.faceDataDao().getAll()
            val attendance = database.attendanceDao().getAll().let { flow ->
                var list: List<Attendance> = emptyList()
                flow.collect { list = it }
                list
            }
            val sessions = database.attendanceSessionDao().getByAttendanceId(0).let { flow ->
                var list: List<AttendanceSession> = emptyList()
                flow.collect { list = it }
                list
            }
            val notifications = database.notificationDao().getAll().let { flow ->
                var list: List<NotificationEntity> = emptyList()
                flow.collect { list = it }
                list
            }
            val schedule = database.workScheduleDao().getSchedule().let { flow ->
                var item: WorkSchedule? = null
                flow.collect { item = it }
                item
            }
            val settings = database.appSettingsDao().getSettings().let { flow ->
                var item: AppSettings? = null
                flow.collect { item = it }
                item
            }

            File(tempDir, "employees.json").writeText(gson.toJson(employees))
            File(tempDir, "face_data.json").writeText(gson.toJson(faceData))
            File(tempDir, "attendance.json").writeText(gson.toJson(attendance))
            File(tempDir, "sessions.json").writeText(gson.toJson(sessions))
            File(tempDir, "notifications.json").writeText(gson.toJson(notifications))
            File(tempDir, "schedule.json").writeText(gson.toJson(schedule))
            File(tempDir, "settings.json").writeText(gson.toJson(settings))

            val photosDir = File(tempDir, "photos").apply { mkdirs() }
            employees.forEach { emp ->
                if (emp.photoPath.isNotBlank()) {
                    val src = File(emp.photoPath)
                    if (src.exists()) {
                        src.copyTo(File(photosDir, "${emp.id}.jpg"), overwrite = true)
                    }
                }
            }

            val zipFile = File(backupDir, "osa_backup_$timestamp.zip")
            zipDirectory(tempDir, zipFile)
            tempDir.deleteRecursively()

            val encryptedFile = File(backupDir, "osa_backup_$timestamp.osabackup")
            encryptFile(zipFile, encryptedFile, password)
            zipFile.delete()

            Result.success(encryptedFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreBackup(file: File, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val timestamp = System.currentTimeMillis()
            val tempZip = File(context.cacheDir, "restore_$timestamp.zip")
            decryptFile(file, tempZip, password)

            val tempDir = File(context.cacheDir, "restore_$timestamp").apply { mkdirs() }
            unzipFile(tempZip, tempDir)

            // Clear existing data
            database.clearAllTables()

            // Restore employees
            val employeesFile = File(tempDir, "employees.json")
            if (employeesFile.exists()) {
                val employees = gson.fromJson(employeesFile.readText(), Array<Employee>::class.java).toList()
                employees.forEach { database.employeeDao().insert(it.copy(id = 0)) }
            }

            // Restore face data
            val faceFile = File(tempDir, "face_data.json")
            if (faceFile.exists()) {
                val faces = gson.fromJson(faceFile.readText(), Array<FaceData>::class.java).toList()
                faces.forEach { database.faceDataDao().insert(it.copy(id = 0)) }
            }

            // Restore attendance
            val attendanceFile = File(tempDir, "attendance.json")
            if (attendanceFile.exists()) {
                val records = gson.fromJson(attendanceFile.readText(), Array<Attendance>::class.java).toList()
                records.forEach { database.attendanceDao().insert(it.copy(id = 0)) }
            }

            // Restore sessions
            val sessionsFile = File(tempDir, "sessions.json")
            if (sessionsFile.exists()) {
                val sessions = gson.fromJson(sessionsFile.readText(), Array<AttendanceSession>::class.java).toList()
                sessions.forEach { database.attendanceSessionDao().insert(it.copy(id = 0)) }
            }

            // Restore schedule
            val scheduleFile = File(tempDir, "schedule.json")
            if (scheduleFile.exists()) {
                val schedule = gson.fromJson(scheduleFile.readText(), WorkSchedule::class.java)
                schedule?.let { database.workScheduleDao().insert(it.copy(id = 0)) }
            }

            // Restore settings
            val settingsFile = File(tempDir, "settings.json")
            if (settingsFile.exists()) {
                val settings = gson.fromJson(settingsFile.readText(), AppSettings::class.java)
                settings?.let { database.appSettingsDao().insert(it.copy(id = 0)) }
            }

            tempDir.deleteRecursively()
            tempZip.delete()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun zipDirectory(sourceDir: File, outputZip: File) {
        ZipOutputStream(FileOutputStream(outputZip)).use { zos ->
            sourceDir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val entryName = file.relativeTo(sourceDir).path
                    zos.putNextEntry(ZipEntry(entryName))
                    FileInputStream(file).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
    }

    private fun unzipFile(zipFile: File, destDir: File) {
        ZipInputStream(FileInputStream(zipFile)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                outFile.parentFile?.mkdirs()
                FileOutputStream(outFile).use { fos ->
                    zis.copyTo(fos)
                }
                entry = zis.nextEntry
            }
        }
    }

    private fun encryptFile(input: File, output: File, password: String) {
        val key = deriveKey(password)
        val iv = ByteArray(12).apply { SecureRandom().nextBytes(this) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(input.readBytes())
        output.writeBytes(iv + encrypted)
    }

    private fun decryptFile(input: File, output: File, password: String) {
        val data = input.readBytes()
        val iv = data.copyOfRange(0, 12)
        val encrypted = data.copyOfRange(12, data.size)
        val key = deriveKey(password)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val decrypted = cipher.doFinal(encrypted)
        output.writeBytes(decrypted)
    }

    private fun deriveKey(password: String): SecretKeySpec {
        val keyBytes = password.padEnd(16, '0').take(16).toByteArray(Charsets.UTF_8)
        return SecretKeySpec(keyBytes, "AES")
    }

    fun getBackupFiles(): List<File> {
        return backupDir.listFiles { file -> file.extension == "osabackup" }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
}
