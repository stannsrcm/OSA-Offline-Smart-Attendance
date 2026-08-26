package com.osa.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.osa.data.entity.Attendance
import com.osa.data.entity.Employee
import java.io.File
import java.io.FileWriter

object ExportUtils {

    fun exportAttendanceToCsv(
        context: Context,
        attendances: List<Attendance>,
        employees: Map<Long, Employee>,
        fileName: String = "attendance_export.csv"
    ): Result<Uri> {
        return try {
            val exportsDir = File(context.getExternalFilesDir(null), "exports").apply { mkdirs() }
            val file = File(exportsDir, fileName)

            FileWriter(file).use { writer ->
                writer.append("Employee ID,Name,Date,Check In,Check Out,Working Hours,Status,Method,Reason\n")
                attendances.forEach { attendance ->
                    val emp = employees[attendance.employeeId]
                    writer.append("${emp?.employeeId ?: ""},")
                    writer.append("${emp?.fullName ?: ""},")
                    writer.append("${DateUtils.formatDate(attendance.date)},")
                    writer.append("${attendance.checkIn?.let { DateUtils.formatDisplayTime(it) } ?: ""},")
                    writer.append("${attendance.checkOut?.let { DateUtils.formatDisplayTime(it) } ?: ""},")
                    writer.append("${DateUtils.formatDuration(attendance.workingHours)},")
                    writer.append("${attendance.status},")
                    writer.append("${attendance.method},")
                    writer.append("${attendance.reason}\n")
                }
            }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareFile(context: Context, uri: Uri, mimeType: String = "text/csv") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share Attendance Report")
        context.startActivity(chooser)
    }
}
